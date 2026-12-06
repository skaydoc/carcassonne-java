import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Client Java pour se connecter au Reflector (serveur WebSocket)
 * Permet l'echange de messages entre differents clients en temps reel
 * 
 * Usage: java ReflectorClient <host> <port> [identifiant]
 * Exemple: java ReflectorClient localhost 8080 joueur1
 */
public class ReflectorClient {
    
    private final String host;
    private final int port;
    private String clientId;
    private WebSocket webSocket;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);
    private final AtomicBoolean isActive = new AtomicBoolean(false);
    private final CountDownLatch connectionLatch = new CountDownLatch(1);
    private final StringBuilder messageBuffer = new StringBuilder();
    
    // Couleurs ANSI pour l'affichage
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String BLUE = "\u001B[34m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";
    
    public ReflectorClient(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    /**
     * Connecte le client au reflector via WebSocket
     */
    public void connect() throws Exception {
        String wsUri = "ws://" + host + ":" + port;
        System.out.println(CYAN + "[INFO] Connexion au reflector: " + wsUri + RESET);
        
        HttpClient httpClient = HttpClient.newHttpClient();
        
        CompletableFuture<WebSocket> wsFuture = httpClient.newWebSocketBuilder()
            .buildAsync(URI.create(wsUri), new WebSocketListener());
        
        webSocket = wsFuture.join();
        connectionLatch.await();
        
        if (isConnected.get()) {
            System.out.println(GREEN + "[OK] Connexion etablie!" + RESET);
        }
    }
    
    /**
     * Active le client avec un identifiant (envoie ENTERS)
     */
    public void activate(String identifier) {
        if (!isConnected.get()) {
            System.out.println(RED + "[ERREUR] Non connecte au reflector" + RESET);
            return;
        }
        
        this.clientId = identifier;
        String message = identifier + " ENTERS";
        sendRaw(message);
        isActive.set(true);
        System.out.println(GREEN + "[OK] Activation avec identifiant: " + identifier + RESET);
    }
    
    /**
     * Envoie un message brut au reflector
     */
    public void sendRaw(String message) {
        if (webSocket != null && isConnected.get()) {
            webSocket.sendText(message, true);
        }
    }
    
    /**
     * Envoie un message avec l'identifiant du client
     */
    public void send(String keyword, String... params) {
        if (!isActive.get()) {
            System.out.println(RED + "[ERREUR] Client non active. Utilisez 'enter <id>' d'abord." + RESET);
            return;
        }
        
        StringBuilder msg = new StringBuilder(clientId + " " + keyword);
        for (String param : params) {
            msg.append(" ").append(param);
        }
        sendRaw(msg.toString());
    }
    
    /**
     * Desactive l'identifiant (envoie LEAVES)
     */
    public void leave() {
        if (isActive.get() && clientId != null) {
            sendRaw(clientId + " LEAVES");
            isActive.set(false);
            System.out.println(YELLOW + "[INFO] Desactivation de: " + clientId + RESET);
        }
    }
    
    /**
     * Ferme la connexion
     */
    public void disconnect() {
        leave();
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Deconnexion");
        }
        isConnected.set(false);
        System.out.println(YELLOW + "[INFO] Deconnexion du reflector" + RESET);
    }
    
    /**
     * Listener WebSocket pour gerer les messages entrants
     */
    private class WebSocketListener implements WebSocket.Listener {
        
        @Override
        public void onOpen(WebSocket webSocket) {
            isConnected.set(true);
            connectionLatch.countDown();
            webSocket.request(1);
        }
        
        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            messageBuffer.append(data);
            
            if (last) {
                String message = messageBuffer.toString();
                messageBuffer.setLength(0);
                handleMessage(message);
            }
            
            webSocket.request(1);
            return null;
        }
        
        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            isConnected.set(false);
            isActive.set(false);
            System.out.println(YELLOW + "[INFO] Connexion fermee: " + reason + RESET);
            return null;
        }
        
        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            isConnected.set(false);
            System.out.println(RED + "[ERREUR] " + error.getMessage() + RESET);
        }
    }
    
    /**
     * Traite un message recu du reflector
     */
    private void handleMessage(String message) {
        if (message == null || message.trim().isEmpty()) return;
        
        // Parse le message
        String[] parts = message.trim().split("\\s+");
        if (parts.length < 2) return;
        
        String senderId = parts[0];
        String keyword = parts[1];
        
        // Coloration selon le type de message
        String color = BLUE;
        String prefix = "[MSG]";
        
        // Messages de controle
        switch (keyword) {
            case "ENTERS":
                color = GREEN;
                prefix = "[+JOIN]";
                break;
            case "LEAVES":
                color = YELLOW;
                prefix = "[-LEFT]";
                break;
            case "GRANTS":
                color = CYAN;
                prefix = "[GRANT]";
                break;
            case "EXPELS":
                color = RED;
                prefix = "[EXPEL]";
                break;
            case "CLOSES":
                color = RED;
                prefix = "[CLOSE]";
                break;
            // Messages de jeu Carcassonne
            case "OFFERS":
                color = CYAN;
                prefix = "[OFFER]";
                break;
            case "PLACES":
                color = GREEN;
                prefix = "[PLACE]";
                break;
            case "ELECTS":
                color = CYAN;
                prefix = "[ELECT]";
                break;
            case "AGREES":
                color = GREEN;
                prefix = "[AGREE]";
                break;
            case "BLAMES":
                color = YELLOW;
                prefix = "[BLAME]";
                break;
            case "SCORES":
                color = GREEN;
                prefix = "[SCORE]";
                break;
        }
        
        // Marqueur si c'est notre propre message
        String marker = senderId.equals(clientId) ? " (vous)" : "";
        
        System.out.println(color + prefix + " " + message + marker + RESET);
    }
    
    /**
     * Affiche l'aide des commandes
     */
    private static void printHelp() {
        System.out.println("\n" + CYAN + "=== Commandes disponibles ===" + RESET);
        System.out.println("  enter <id>        - Active le client avec l'identifiant <id>");
        System.out.println("  say <message>     - Envoie un message (mot-cle + params)");
        System.out.println("  raw <message>     - Envoie un message brut complet");
        System.out.println("  leave             - Desactive l'identifiant actuel");
        System.out.println("  quit              - Quitte le programme");
        System.out.println("  help              - Affiche cette aide");
        System.out.println("\n" + CYAN + "=== Messages de jeu Carcassonne ===" + RESET);
        System.out.println("  say OFFERS <tuile> <joueur>  - Propose une tuile");
        System.out.println("  say PLACES <tuile> <x:y> <meeple> - Place une tuile");
        System.out.println("  say ELECTS <role> <ids...>   - Nomme des participants");
        System.out.println("  say AGREES <variante>        - Accepte une variante");
        System.out.println("  say BLAMES <rang> <raison>   - Conteste un message");
        System.out.println("  say SCORES <rang> <points>   - Attribue des points\n");
    }
    
    /**
     * Boucle principale d'interaction
     */
    public void runInteractive() {
        Scanner scanner = new Scanner(System.in);
        printHelp();
        
        System.out.println(GREEN + "\nPret a recevoir/envoyer des messages." + RESET);
        System.out.println("Tapez 'help' pour voir les commandes.\n");
        
        while (isConnected.get()) {
            System.out.print("> ");
            
            if (!scanner.hasNextLine()) break;
            String line = scanner.nextLine().trim();
            
            if (line.isEmpty()) continue;
            
            String[] cmdParts = line.split("\\s+", 2);
            String cmd = cmdParts[0].toLowerCase();
            String args = cmdParts.length > 1 ? cmdParts[1] : "";
            
            switch (cmd) {
                case "enter":
                    if (args.isEmpty()) {
                        System.out.println(RED + "Usage: enter <identifiant>" + RESET);
                    } else {
                        activate(args);
                    }
                    break;
                    
                case "say":
                    if (args.isEmpty()) {
                        System.out.println(RED + "Usage: say <mot-cle> [params...]" + RESET);
                    } else {
                        String[] msgParts = args.split("\\s+");
                        String keyword = msgParts[0];
                        String[] params = new String[msgParts.length - 1];
                        System.arraycopy(msgParts, 1, params, 0, params.length);
                        send(keyword, params);
                    }
                    break;
                    
                case "raw":
                    if (args.isEmpty()) {
                        System.out.println(RED + "Usage: raw <message complet>" + RESET);
                    } else {
                        sendRaw(args);
                    }
                    break;
                    
                case "leave":
                    leave();
                    break;
                    
                case "quit":
                case "exit":
                    disconnect();
                    return;
                    
                case "help":
                    printHelp();
                    break;
                    
                default:
                    System.out.println(RED + "Commande inconnue: " + cmd + ". Tapez 'help'." + RESET);
            }
        }
        
        scanner.close();
    }
    
    /**
     * Point d'entree principal
     */
    public static void main(String[] args) {
        System.out.println(CYAN + "ÔòöÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòù" + RESET);
        System.out.println(CYAN + "Ôòæ     Client Reflector - Carcassonne       Ôòæ" + RESET);
        System.out.println(CYAN + "ÔòÜÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòÉÔòØ" + RESET);
        
        // Parametres par defaut
        String host = "localhost";
        int port = 8080;
        String identifier = null;
        
        // Parse des arguments
        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println(RED + "Port invalide, utilisation de 8080" + RESET);
            }
        }
        if (args.length >= 3) identifier = args[2];
        
        System.out.println("Host: " + host + ", Port: " + port);
        
        ReflectorClient client = new ReflectorClient(host, port);
        
        try {
            client.connect();
            
            // Si un identifiant est fourni, s'activer automatiquement
            if (identifier != null) {
                client.activate(identifier);
            }
            
            // Lancer le mode interactif
            client.runInteractive();
            
        } catch (Exception e) {
            System.out.println(RED + "[ERREUR] Impossible de se connecter: " + e.getMessage() + RESET);
            System.out.println("Verifiez que le reflector est lance sur " + host + ":" + port);
        }
    }
}
