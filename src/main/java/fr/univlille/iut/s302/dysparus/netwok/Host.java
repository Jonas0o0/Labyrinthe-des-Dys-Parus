package fr.univlille.iut.s302.dysparus.netwok;

import java.io.*;
import java.net.*;

public class Host {
    private static ServerSocket serverSocket;
    private static Socket socket;
    private static PrintWriter out;
    private static BufferedReader in;
    private static boolean running = false;

    public static void main(String[] args) {
        try {
            serverSocket = new ServerSocket(42519); // 4: D 25: Y 19: S
            running = true;
            System.out.println("[Serveur] En attente de connexion sur le port 5000...");
            socket = serverSocket.accept();
            System.out.println("[Serveur] Client connecté : " + socket.getInetAddress());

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
                    if (running) System.out.println("[Serveur] Erreur de réception : " + e.getMessage());
                }
            }).start();

        } catch (IOException e) {
            System.out.println("[Serveur] Erreur : " + e.getMessage());
        }
    }

    // Fonction appelée quand un message est reçu
    public static void onMessageRecu(String msg) {
        System.out.println("[Serveur] Reçu du client : " + msg);
        envoyer("Message reçu : " + msg);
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
            if (serverSocket != null) serverSocket.close();
            System.out.println("[Serveur] Arrêté proprement.");
        } catch (IOException e) {
            System.out.println("[Serveur] Erreur lors de l’arrêt : " + e.getMessage());
        }
    }
}
