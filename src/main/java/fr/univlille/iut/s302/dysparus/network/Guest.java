package fr.univlille.iut.s302.dysparus.network;

import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Player;
import fr.univlille.iut.s302.dysparus.ui.javafx.AlertPopup;
import fr.univlille.iut.s302.dysparus.utils.Request;

import java.io.*;
import java.net.*;

/**
 * Implémente le côté client (invité) de la communication réseau pour le mode coopératif.
 * Cette classe se connecte à un serveur (hôte) via une adresse IP,
 * puis gère l'échange de messages pour synchroniser l'état du jeu.
 */
public class Guest implements Network {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean running = false;
    private Coop coop;

    /**
     * Construit une instance de l'invité.
     * @param coop la logique du jeu coopératif à synchroniser.
     */
    public Guest(Coop coop) {
        this.coop = coop;
    }

    /**
     * Tente de se connecter au serveur à l'adresse IP spécifiée et initialise les flux de communication.
     * Lance un thread dédié à l'écoute des messages entrants du serveur.
     * @param ip L'adresse IP de l'hôte auquel se connecter.
     */
    public void start(String ip) {
        try {
            this.socket = new Socket(ip, 42519); // 4: D 25: Y 19: S
            this.running = true;
            System.out.println("[Client] Connecté au serveur.");

            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(this.socket.getOutputStream(), true);

            // Thread d’écoute
            new Thread(() -> {
                try {
                    String msg;
                    while (this.running && (msg = in.readLine()) != null) {
                        this.onMessageRecu(msg);
                    }
                } catch (IOException e) {
                    if (this.running) System.out.println("[Client] Erreur de réception : " + e.getMessage());
                }
            }).start();

        } catch (IOException e) {
            AlertPopup.show("Host invalide","Votre pseudo doit contenir entre 3 et 15 caractères et ne peut contenir que des lettres et des chiffres");
        }
    }

    /**
     * Gère la réception d'un message en provenance du serveur.
     * Le message est interprété en fonction de son en-tête pour mettre à jour l'état du jeu.
     * @param msg Le message reçu.
     */
    @Override
    public void onMessageRecu(String msg) {
        System.out.println("[Client] Reçu du serveur : " + msg);
        char header = msg.charAt(0);
        if (header== '2'){
            int[] player = Request.toRealPos(msg);
            Player p = this.coop.getPlayer(player[2]);
            p.setX(player[0]);
            p.setY(player[1]);
        }else if (header== '1'){
            this.coop.setCurrent(Request.toRealMaze(msg));
        } else if (header == '0') {
            this.coop.setLoad(Request.toRealBool(msg));
        } else if (header == '3') { // p1_finished
            this.coop.setPlayer1Finished(true);
        }
        javafx.application.Platform.runLater(() -> {
            this.coop.notifyUI();
        });
    }

    /**
     * Envoie un message au serveur.
     * @param msg Le message à envoyer.
     */
    @Override
    public void envoyer(String msg) {
        if (this.out != null) this.out.println(msg);
    }

    /**
     * Arrête proprement le client et ferme la connexion et les flux.
     */
    @Override
    public void stop() {
        try {
            this.running = false;
            if (this.in != null) this.in.close();
            if (this.out != null) this.out.close();
            if (this.socket != null) this.socket.close();
            System.out.println("[Client] Arrêté proprement.");
        } catch (IOException e) {
            System.out.println("[Client] Erreur lors de l’arrêt : " + e.getMessage());
        }
    }
}
