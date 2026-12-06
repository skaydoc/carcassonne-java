import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Client TCP pour le chat Carcassonne.
 * Se connecte au ChatServer et envoie/reçoit des messages en temps réel.
 */
public class ChatClient {

    private static final String HOST = "localhost";
    private static final int PORT = 9090;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Consumer<String> onMessageReceived;
    private volatile boolean connected = false;

    private final String pseudo;
    private final String role; // "JOUEUR", "ARBITRE", "SPECTATEUR"

    public ChatClient(String pseudo, String role) {
        this.pseudo = pseudo;
        this.role = role;
    }

    /**
     * Se connecte au serveur chat.
     *
     * @param onMessage Callback appelé quand un message est reçu
     * @return true si la connexion réussit
     */
    public boolean connect(Consumer<String> onMessage) {
        this.onMessageReceived = onMessage;

        try {
            socket = new Socket(HOST, PORT);
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            connected = true;

            // Thread d'écoute des messages entrants
            Thread listener = new Thread(() -> {
                try {
                    String message;
                    while (connected && (message = in.readLine()) != null) {
                        if (onMessageReceived != null) {
                            onMessageReceived.accept(message);
                        }
                    }
                } catch (IOException e) {
                    if (connected) {
                        System.err.println("[ChatClient] Connexion perdue : " + e.getMessage());
                    }
                }
            });
            listener.setDaemon(true);
            listener.start();

            // Envoyer un message d'arrivée
            sendSystemMessage(pseudo + " a rejoint le chat");

            System.out.println("[ChatClient] Connecté au chat en tant que " + pseudo + " [" + role + "]");
            return true;

        } catch (IOException e) {
            System.err.println("[ChatClient] Impossible de se connecter au chat : " + e.getMessage());
            return false;
        }
    }

    /**
     * Envoie un message au chat.
     * Format envoyé : PSEUDO||ROLE||MESSAGE
     */
    public void sendMessage(String message) {
        if (connected && out != null && !message.trim().isEmpty()) {
            String formattedMsg = pseudo + "||" + role + "||" + message;
            out.println(formattedMsg);
        }
    }

    /**
     * Envoie un message système (rejoindre/quitter).
     * Format : SYSTEM||SYSTEM||MESSAGE
     */
    private void sendSystemMessage(String message) {
        if (connected && out != null) {
            out.println("SYSTEM||SYSTEM||" + message);
        }
    }

    /**
     * Se déconnecte du serveur chat.
     */
    public void disconnect() {
        if (!connected)
            return;

        sendSystemMessage(pseudo + " a quitté le chat");
        connected = false;

        try {
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            // Ignore
        }

        System.out.println("[ChatClient] Déconnecté du chat.");
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getRole() {
        return role;
    }

    public boolean isConnected() {
        return connected;
    }
}
