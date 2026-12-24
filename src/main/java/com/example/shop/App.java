package com.example.shop;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Tiny internet-facing service. Every endpoint passes user input to the class under test. */
public final class App {
    private static final Logger LOG = LogManager.getLogger(App.class);

    private App() {}

    public static void main(String[] args) throws Exception {
        AppConfig config;
        try (InputStream in = App.class.getResourceAsStream("/app.yml")) {
            config = ConfigLoader.load(in);
        }
        Connection db = DriverManager.getConnection("jdbc:h2:mem:shop;DB_CLOSE_DELAY=-1");
        CustomerRepository customers = new CustomerRepository(db);
        customers.createSchema();
        OrderStatus.createSchema(db);

        HttpServer server = HttpServer.create(new InetSocketAddress(config.getPort()), 0);
        route(server, "/customers", "name", customers::findByName);
        route(server, "/customers-by-city", "city", customers::findByCity);
        route(server, "/greet", "name", GreetingService::greet);
        route(server, "/ping", "host", NetworkTools::ping);
        route(server, "/token", "value", Tokens::fingerprint);
        route(server, "/session", "value", Tokens::decodeSession);
        route(server, "/invoice", "xml", InvoiceParser::total);
        route(server, "/image", "url", ImageProxy::fetch);
        route(server, "/download", "file", FileDownloads::read);
        route(server, "/reset", "user", PasswordReset::newToken);
        route(server, "/profile", "data", ProfileBinder::bind);
        route(server, "/directory", "user", DirectoryLookup::find);
        route(server, "/card", "number", CardVault::seal);
        route(server, "/plugin", "class", PluginLoader::load);
        route(server, "/sign", "text", DocumentSigner::sign);
        route(server, "/order", "customer", OrderSearch::find);
        route(server, "/note", "text", NoteCipher::seal);
        route(server, "/order-status", "id", id -> OrderStatus.find(db, id));
        server.start();
        LOG.info("{} listening on port {}", config.getName(), config.getPort());
    }

    interface Action {
        Object run(String input) throws Exception;
    }

    private static void route(HttpServer server, String path, String parameter, Action action) {
        server.createContext(path, exchange -> {
            String input = queryParameter(exchange, parameter);
            LOG.info("{} {}", path, input);
            try {
                respond(exchange, 200, String.valueOf(action.run(input)));
            } catch (IllegalArgumentException e) {
                respond(exchange, 400, "Bad request");
            } catch (Exception e) {
                LOG.error("Request failed", e);
                respond(exchange, 500, "Error");
            }
        });
    }

    static String queryParameter(HttpExchange exchange, String name) {
        String query = exchange.getRequestURI().getQuery();
        if (query != null) {
            for (String pair : query.split("&")) {
                if (pair.startsWith(name + "=")) {
                    return pair.substring(name.length() + 1);
                }
            }
        }
        return "";
    }

    private static void respond(HttpExchange exchange, int status, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        try (exchange) {
            exchange.getResponseBody().write(body);
        }
    }
}
