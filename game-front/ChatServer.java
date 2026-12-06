import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Serveur de chat TCP pour Carcassonne.
 * Broadcast tous les messages à tous les clients connectés.
 * Se lance automatiquement en arrière-plan (thread daemon).
 */
public class ChatServer {

    private static final int PORT = 9090;
    private static ChatServer instance;
    private static boolean serverRunning = false;

    private ServerSocket serverSocket;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    /**
     * Démarre le serveur chat en arrière-plan.
     * Si le serveur est déjà lancé (par une autre instance), ne fait rien.
     */
    public static synchronized void startIfNeeded() {
        if (serverRunning)
            return;

        try {
            // Tester si le port est déjà occupé (serveur déjà lancé)
            Socket test = new Socket("localhost", PORT);
            test.close();
            System.out.println("[ChatServer] Serveur déjà actif sur le port " + PORT);
            serverRunning = true;
        } catch (IOException e) {
            // Le port est libre → lancer le serveur
            instance = new ChatServer();
            Thread serverThread = new Thread(() -> instance.start());
            serverThread.setDaemon(true); // Se ferme quand l'app se ferme
            serverThread.start();
            serverRunning = true;
        }
    }

    /**
     * Démarre le serveur et écoute les connexions.
     */
    private void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("[ChatServer] Serveur chat démarré sur le port " + PORT);

            while (!serverSocket.isClosed()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(clientSocket);
                    clients.add(handler);
                    new Thread(handler).start();
                } catch (IOException e) {
                    if (!serverSocket.isClosed()) {
                        System.err.println("[ChatServer] Erreur acceptation : " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[ChatServer] Erreur démarrage : " + e.getMessage());
        }
    }

    /**
     * Broadcast un message à tous les clients connectés.
     */
    private void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    /**
     * Retire un client de la liste.
     */
    private void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    /**
     * Gestionnaire de connexion pour un client.
     */
    private class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

                String message;
                while ((message = in.readLine()) != null) {
                    if (!message.trim().isEmpty()) {
                        System.out.println("[ChatServer] Reçu : " + message);
                        broadcast(message, this);
                    }
                }
            } catch (IOException e) {
                // Client déconnecté
            } finally {
                removeClient(this);
                try {
                    socket.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }

        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }
    }
}
