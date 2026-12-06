package ui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

/**
 * Client WebSocket pour le Réflecteur officiel du tournoi.
 */
public class ReflectorClient implements WebSocket.Listener {

    private final String url;
    private final String identifier;
    private WebSocket webSocket;
    private Consumer<String> onMessageReceived;
    private Runnable onClosed;

    public ReflectorClient(String url, String identifier) {
        this.url = url;
        this.identifier = identifier;
    }

    public void setOnMessageReceived(Consumer<String> onMessageReceived) {
        this.onMessageReceived = onMessageReceived;
    }

    public void setOnClosed(Runnable onClosed) {
        this.onClosed = onClosed;
    }

    public void connect() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        webSocket = client.newWebSocketBuilder()
                .buildAsync(URI.create(url), this)
                .join();
        
        // S'enregistrer auprès du réflecteur
        send("ENTERS");
    }

    public void disconnect() {
        if (webSocket != null) {
            send("LEAVES");
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Goodbye").join();
        }
    }

    public void send(String message) {
        if (webSocket != null && !webSocket.isOutputClosed()) {
            try {
                // Le réflecteur attend le format : "ID MESSAGE"
                String fullMessage = identifier + " " + message;
                webSocket.sendText(fullMessage, true); // Retrait du .join() pour éviter de bloquer l'UI
            } catch (Exception e) {
                System.err.println("[ReflectorClient] Échec de l'envoi : " + message + " (" + e.getMessage() + ")");
            }
        }
    }

    /**
     * Surcharges de l'interface WebSocket.Listener
     */
    @Override
    public void onOpen(WebSocket webSocket) {
        WebSocket.Listener.super.onOpen(webSocket);
        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        if (onMessageReceived != null) {
            onMessageReceived.accept(data.toString());
        }
        webSocket.request(1);
        return null; // ou CompletableFuture.completedFuture(null)
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        if (onClosed != null) {
            onClosed.run();
        }
        return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        System.err.println("[ReflectorClient] Erreur WebSocket: " + error.getMessage());
        WebSocket.Listener.super.onError(webSocket, error);
    }
}
