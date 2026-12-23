package io.github.manojmadd.framework.server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.SimpleFileServer;
import com.sun.net.httpserver.SimpleFileServer.OutputLevel;
import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Serves demo-app/ on the configured local port with the JDK's own static file server (JDK 18+),
 * in-process, so the local pages need no Node, no Docker and no extra install. Started lazily by
 * the first local page object that needs it and stopped when the JVM exits.
 */
public final class LocalDemoServer {

  private static final Logger LOG = LogManager.getLogger(LocalDemoServer.class);
  private static volatile HttpServer server;

  private LocalDemoServer() {}

  public static synchronized void ensureStarted() {
    if (server != null) {
      return;
    }
    Path root = demoRoot();
    int port = ConfigManager.config().localPort();
    try {
      server =
          SimpleFileServer.createFileServer(
              new InetSocketAddress(InetAddress.getLoopbackAddress(), port),
              root,
              OutputLevel.NONE);
      server.start();
      LOG.info("Local demo server started on http://localhost:{} serving {}", port, root);
      Runtime.getRuntime().addShutdownHook(new Thread(LocalDemoServer::stop, "demo-server-stop"));
    } catch (RuntimeException e) {
      // another JVM (a parallel suite, a developer's browser) may already serve it
      if (isAlreadyServing(port)) {
        LOG.info("Local demo server already running on port {}", port);
        return;
      }
      throw new FrameworkException("Cannot start the local demo server on port " + port, e);
    }
  }

  public static synchronized void stop() {
    if (server != null) {
      server.stop(0);
      server = null;
      LOG.info("Local demo server stopped");
    }
  }

  /** demo-app/ next to the pom; -Ddemo.dir overrides it for CI layouts. */
  static Path demoRoot() {
    Path root = Paths.get(System.getProperty("demo.dir", "demo-app")).toAbsolutePath().normalize();
    if (!Files.isDirectory(root) || !Files.exists(root.resolve("captcha-login.html"))) {
      throw new FrameworkException("demo-app folder not found at " + root + " (set -Ddemo.dir)");
    }
    return root;
  }

  private static boolean isAlreadyServing(int port) {
    try (var socket = new java.net.Socket()) {
      socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 500);
      return true;
    } catch (IOException e) {
      return false;
    }
  }
}
