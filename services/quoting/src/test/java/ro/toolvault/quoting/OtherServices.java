package ro.toolvault.quoting;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import org.springframework.core.io.ClassPathResource;

/** Stands in for the catalogue, the interventions and the inventory service. */
final class OtherServices {

  enum Problem {
    /** Ends the connection without an answer. */
    DOWN,
    /** Answers later than quoting waits. */
    SLOW,
    ERROR
  }

  static final String CLIENT = "11111111-1111-4111-8111-111111111111";

  private final HttpServer server;
  private final Map<String, String> answers = new ConcurrentHashMap<>();
  private final Map<String, Problem> problems = new ConcurrentHashMap<>();

  /** The Authorization headers that were received. */
  final Set<String> tokens = ConcurrentHashMap.newKeySet();

  OtherServices() {
    try {
      server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
    server.setExecutor(
        Executors.newCachedThreadPool(
            task -> {
              Thread thread = new Thread(task);
              thread.setDaemon(true);
              return thread;
            }));
    server.createContext("/", this::answer);
    server.start();
    reset();
  }

  String address() {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  void reset() {
    answers.clear();
    problems.clear();
    tokens.clear();
    try (var cabling = new ClassPathResource("cabling.json").getInputStream()) {
      answers.put(
          "/api/catalogue/job-types/cabling",
          new String(cabling.readAllBytes(), StandardCharsets.UTF_8));
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
    answers.put(
        "/api/interventions/clients/" + CLIENT,
        """
        {"id": "%s", "name": "Ștefan Pop", "phone": "0700 000 000", "email": null,
         "address": "Str. Exemplu 1", "documentLanguage": "en"}
        """
            .formatted(CLIENT));
    answers.put(
        "/api/inventory/tools",
        """
        [{"name": "A", "toolType": "hammerDrill", "maintenance": {"status": "available"}},
         {"name": "B", "toolType": "hammerDrill", "maintenance": {"status": "inMaintenance"}},
         {"name": "C", "toolType": "rotaryHammer", "maintenance": {"status": "inMaintenance"}}]
        """);
  }

  /** Changes what a path answers. */
  void replace(String path, String old, String changed) {
    answers.computeIfPresent(
        path,
        (key, answer) -> {
          if (!answer.contains(old)) {
            throw new IllegalArgumentException(old + " isn't in the answer of " + path);
          }
          return answer.replace(old, changed);
        });
  }

  /**
   * @param service the part of the path after /api, such as {@code inventory}
   */
  void breakDown(String service, Problem problem) {
    problems.put(service, problem);
  }

  private void answer(HttpExchange exchange) throws IOException {
    try (exchange) {
      String path = exchange.getRequestURI().getPath();
      tokens.add(String.valueOf(exchange.getRequestHeaders().getFirst("Authorization")));
      Problem problem = problems.get(path.split("/")[2]);
      if (problem == Problem.DOWN) {
        return;
      }
      if (problem == Problem.SLOW) {
        try {
          Thread.sleep(4000);
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
        }
      }
      String answer = answers.get(path);
      int status = problem == Problem.ERROR ? 500 : answer == null ? 404 : 200;
      byte[] body = (status == 200 ? answer : "{}").getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(status, body.length);
      exchange.getResponseBody().write(body);
    }
  }
}
