package club.someoneice.howlout;

import club.someoneice.json.JSON;
import club.someoneice.json.node.JsonNode;
import club.someoneice.json.node.MapNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executors;

/**
 * @author Amaruq Illaujaq
 */
public final class HandlerServer {
  final HttpServer server;

  public HandlerServer() throws RuntimeException {
    final int port = ProjectConfig.INSTANCE.SERVER_PORT;

    ProjectMain.LOGGER.info("Http Server starting...");
    ProjectMain.LOGGER.info("Http Server port: {}", port);

    try {
      this.server = HttpServer.create(new InetSocketAddress(port), 0);
      server.createContext("/subscribe", this::handleSubscribe);
      server.createContext("/unsubscribe", this::handleUnsubscribe);
      server.setExecutor(Executors.newFixedThreadPool(5));
    } catch (final IOException e) {
      ProjectMain.LOGGER.error("Port can't use!", e);
      throw new RuntimeException(e);
    }
  }

  void start() {
    this.server.start();
  }

  public void handleSubscribe(HttpExchange exchange) throws IOException {
    final String dat = getData(exchange);
    if (dat.isEmpty()) {
      return;
    }

    final MapNode node = JSON.json.parse(dat).asMapNodeOrEmpty();
    final JsonNode<?> emailNode = node.getAsTypeOrNull("email", JsonNode.NodeType.String);
    if (emailNode.isNull()) {
      ProjectMain.LOGGER.error("A empty subscribe request!");
      handleResponse(exchange);
      return;
    }

    final String email = emailNode.toString();
    final Object nameObj = node.getAsTypeOrNull("name", JsonNode.NodeType.String).getObj();
    final String name = Optional.ofNullable(nameObj).orElse(email).toString();

    ManagerUsers.addUser(email, name);
    handleResponse(exchange);
  }

  public void handleUnsubscribe(HttpExchange exchange) throws IOException {
    final String dat = getData(exchange);
    if (dat.isEmpty()) {
      return;
    }

    final MapNode node = JSON.json.parse(dat).asMapNodeOrEmpty();
    final JsonNode<?> emailNode = node.getAsTypeOrNull("email", JsonNode.NodeType.String);
    if (emailNode.isNull()) {
      ProjectMain.LOGGER.error("A empty unsubscribe request!");
      handleResponse(exchange);
      return;
    }
    final String email = emailNode.toString();
    ManagerUsers.removeUser(email);
    handleResponse(exchange);
  }

  private String getData(final HttpExchange exc) {
    if (!Objects.equals(exc.getRequestMethod(), "POST")) {
      return "";
    }

    try (final InputStreamReader reader = new InputStreamReader(exc.getRequestBody())) {
      final StringBuilder builder = new StringBuilder();
      final char[] cbuf = new char[1024];
      while (reader.ready()) {
        reader.read(cbuf);
        builder.append(new String(cbuf));
      }
      return builder.toString();
    } catch (final IOException e) {
      ProjectMain.LOGGER.error(e);
      return "";
    }
  }

  private void handleResponse(final HttpExchange exc) throws IOException {
    final byte[] bytes = "{}".getBytes();
    exc.getResponseHeaders().add("Content-Type:", "text/json;charset=utf-8");
    exc.sendResponseHeaders(200, Integer.toUnsignedLong(bytes.length));

    try (final OutputStream ops = exc.getResponseBody()) {
      ops.write(bytes);
      ops.flush();
    } catch (final IOException e) {
      ProjectMain.LOGGER.error(e);
    }
  }
}
