package uk.accente;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * A tiny web server that a test starts on this machine to play the part of Anthropic, Deepgram
 * or ElevenLabs. Not a test itself: a tool the provider tests share.
 *
 * It does two things. It remembers the last request it received, so a test can check exactly
 * what our code sent. And it answers with whatever the test told it to answer, so a test can
 * check what our code does with a good reply, a strange reply, or an error.
 *
 * Nothing leaves the machine and nothing costs money. HttpServer is part of Java itself.
 */
public class PretendServer implements AutoCloseable {

    private final HttpServer server;

    // What to answer with. Set by willAnswer(...).
    private int status = 200;
    private String contentType = "application/json";
    private byte[] answer = "{}".getBytes(StandardCharsets.UTF_8);

    // volatile, because the server writes these on its own thread and the test reads them
    // on another.
    private volatile int calls;
    private volatile String method;
    private volatile String path;
    private volatile String query;
    private volatile byte[] body = new byte[0];
    private volatile com.sun.net.httpserver.Headers headers;

    public PretendServer() throws IOException {
        // Port 0 means "any free port". 127.0.0.1 is this machine and nowhere else.
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            method = exchange.getRequestMethod();
            path = exchange.getRequestURI().getRawPath();
            query = exchange.getRequestURI().getRawQuery();
            headers = exchange.getRequestHeaders();
            body = exchange.getRequestBody().readAllBytes();
            calls++;

            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.sendResponseHeaders(status, answer.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(answer);
            }
        });
        server.start();
    }

    /** The address to give the class under test in place of the real provider's. */
    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    public void willAnswer(int status, String contentType, String answer) {
        willAnswer(status, contentType, answer.getBytes(StandardCharsets.UTF_8));
    }

    public void willAnswer(int status, String contentType, byte[] answer) {
        this.status = status;
        this.contentType = contentType;
        this.answer = answer;
    }

    public int calls() {
        return calls;
    }

    public String method() {
        return method;
    }

    public String path() {
        return path;
    }

    public String query() {
        return query;
    }

    /** One header of the last request. Capitals in the name do not matter. */
    public String header(String name) {
        return headers == null ? null : headers.getFirst(name);
    }

    public byte[] body() {
        return body;
    }

    public String bodyAsText() {
        return new String(body, StandardCharsets.UTF_8);
    }

    /** Stops the server. Tests call this when they finish, and to simulate a provider that is down. */
    @Override
    public void close() {
        server.stop(0);
    }
}
