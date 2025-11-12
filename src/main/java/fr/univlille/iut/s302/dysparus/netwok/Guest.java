package fr.univlille.iut.s302.dysparus.netwok;

import java.io.*;
import java.net.*;

public class Guest implements Network {
    private static Socket socket;
    private static PrintWriter out;
    private static BufferedReader in;
    private static boolean running = false;

    public static void start(String ip) {
        try {
            socket = new Socket(ip, 42519); // 4: D 25: Y 19: S
            running = true;
            System.out.println("[Client] Connecté au serveur.");

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Thread d’écoute
            new Thread(() -> {
                try {
                    String msg;
                    while (running && (msg = in.readLine()) != null) {
                        onMessageRecu(msg);
                    }
                } catch (IOException e) {
                    if (running) System.out.println("[Client] Erreur de réception : " + e.getMessage());
                }
            }).start();

            // Exemple d’envoi automatique
            envoyer("Salut du client !");

        } catch (IOException e) {
            System.out.println("[Client] Erreur de connexion : " + e.getMessage());
        }
    }

    // Fonction appelée quand un message est reçu
    public static void onMessageRecu(String msg) {
        System.out.println("[Client] Reçu du serveur : " + msg);
    }

    // Fonction d’envoi
    public static void envoyer(String msg) {
        if (out != null) out.println(msg);
    }

    // Fonction d’arrêt propre
    public static void stop() {
        try {
            running = false;
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("[Client] Arrêté proprement.");
        } catch (IOException e) {
            System.out.println("[Client] Erreur lors de l’arrêt : " + e.getMessage());
        }
    }
}

