package fr.univlille.iut.s302.dysparus.network;

import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Player;
import fr.univlille.iut.s302.dysparus.ui.javafx.AlertPopup;
import fr.univlille.iut.s302.dysparus.utils.Request;

import java.io.*;
import java.net.*;

public class Guest implements Network {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean running = false;
    private Coop coop;

    public Guest(Coop coop) {
        this.coop = coop;
    }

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

    // Fonction appelée quand un message est reçu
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
            this.coop.notifyAbobserver();
        });
    }

    // Fonction d’envoi
    public void envoyer(String msg) {
        if (this.out != null) this.out.println(msg);
    }

    // Fonction d’arrêt propre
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

