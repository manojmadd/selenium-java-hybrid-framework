package io.github.manojmadd.framework.db;

import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A small SQLite ledger (target/ledger/test-ledger.sqlite) that records every run, every test
 * result and every order the suite places. Two jobs: JDBC reconciliation (the invoice the UI shows
 * must match the order the test placed) and run history that CI can query without parsing HTML.
 * Plain JDBC on purpose; the framework needs no ORM.
 */
public final class TestLedger {

  private static final Path DB_FILE = Paths.get("target", "ledger", "test-ledger.sqlite");
  private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);
  private static volatile boolean initialised;

  private TestLedger() {}

  public static String runId() {
    return RUN_ID;
  }

  public static Path file() {
    return DB_FILE;
  }

  private static Connection connect() throws SQLException {
    try {
      Files.createDirectories(DB_FILE.getParent());
    } catch (java.io.IOException e) {
      throw new FrameworkException("Cannot create " + DB_FILE.getParent(), e);
    }
    Connection c = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE.toAbsolutePath());
    try (Statement s = c.createStatement()) {
      s.execute("PRAGMA busy_timeout = 5000");
    }
    return c;
  }

  private static synchronized void init() {
    if (initialised) {
      return;
    }
    try (Connection c = connect();
        Statement s = c.createStatement()) {
      s.execute(
          "CREATE TABLE IF NOT EXISTS runs (run_id TEXT PRIMARY KEY, started_at TEXT, env TEXT, target TEXT,"
              + " browser TEXT, suite TEXT, finished_at TEXT, passed INTEGER, failed INTEGER, skipped INTEGER)");
      s.execute(
          "CREATE TABLE IF NOT EXISTS results (id INTEGER PRIMARY KEY AUTOINCREMENT, run_id TEXT, test_class TEXT,"
              + " test_name TEXT, status TEXT, duration_ms INTEGER, message TEXT, recorded_at TEXT)");
      s.execute(
          "CREATE TABLE IF NOT EXISTS orders (id INTEGER PRIMARY KEY AUTOINCREMENT, run_id TEXT, invoice TEXT,"
              + " total TEXT, payment_method TEXT, customer_email TEXT, placed_at TEXT)");
      initialised = true;
    } catch (SQLException e) {
      throw new FrameworkException("Cannot initialise the test ledger", e);
    }
  }

  public static void startRun(String env, String target, String browser, String suite) {
    init();
    String sql =
        "INSERT OR REPLACE INTO runs (run_id, started_at, env, target, browser, suite) VALUES (?,?,?,?,?,?)";
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, RUN_ID);
      p.setString(2, Instant.now().toString());
      p.setString(3, env);
      p.setString(4, target);
      p.setString(5, browser);
      p.setString(6, suite);
      p.executeUpdate();
    } catch (SQLException e) {
      throw new FrameworkException("Cannot record run start", e);
    }
  }

  public static void finishRun(int passed, int failed, int skipped) {
    init();
    String sql =
        "UPDATE runs SET finished_at = ?, passed = ?, failed = ?, skipped = ? WHERE run_id = ?";
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, Instant.now().toString());
      p.setInt(2, passed);
      p.setInt(3, failed);
      p.setInt(4, skipped);
      p.setString(5, RUN_ID);
      p.executeUpdate();
    } catch (SQLException e) {
      throw new FrameworkException("Cannot record run end", e);
    }
  }

  public static void recordResult(
      String testClass, String testName, String status, long durationMs, String message) {
    init();
    String sql =
        "INSERT INTO results (run_id, test_class, test_name, status, duration_ms, message, recorded_at)"
            + " VALUES (?,?,?,?,?,?,?)";
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, RUN_ID);
      p.setString(2, testClass);
      p.setString(3, testName);
      p.setString(4, status);
      p.setLong(5, durationMs);
      p.setString(
          6, message == null ? null : message.length() > 500 ? message.substring(0, 500) : message);
      p.setString(7, Instant.now().toString());
      p.executeUpdate();
    } catch (SQLException e) {
      throw new FrameworkException("Cannot record result for " + testName, e);
    }
  }

  public static void recordOrder(
      String invoice, BigDecimal total, String paymentMethod, String customerEmail) {
    init();
    String sql =
        "INSERT INTO orders (run_id, invoice, total, payment_method, customer_email, placed_at)"
            + " VALUES (?,?,?,?,?,?)";
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, RUN_ID);
      p.setString(2, invoice);
      p.setString(3, total.toPlainString());
      p.setString(4, paymentMethod);
      p.setString(5, customerEmail);
      p.setString(6, Instant.now().toString());
      p.executeUpdate();
    } catch (SQLException e) {
      throw new FrameworkException("Cannot record order " + invoice, e);
    }
  }

  /** The order as the test placed it, for reconciliation against what the UI shows afterwards. */
  public static Optional<LedgerOrder> findOrder(String invoice) {
    init();
    String sql =
        "SELECT invoice, total, payment_method, customer_email FROM orders WHERE invoice = ?"
            + " ORDER BY id DESC LIMIT 1";
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, invoice);
      try (ResultSet rs = p.executeQuery()) {
        if (rs.next()) {
          return Optional.of(
              new LedgerOrder(
                  rs.getString(1),
                  new BigDecimal(rs.getString(2)),
                  rs.getString(3),
                  rs.getString(4)));
        }
        return Optional.empty();
      }
    } catch (SQLException e) {
      throw new FrameworkException("Cannot read order " + invoice, e);
    }
  }

  public static List<LedgerOrder> ordersOfThisRun() {
    init();
    String sql =
        "SELECT invoice, total, payment_method, customer_email FROM orders WHERE run_id = ? ORDER BY id";
    List<LedgerOrder> orders = new ArrayList<>();
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, RUN_ID);
      try (ResultSet rs = p.executeQuery()) {
        while (rs.next()) {
          orders.add(
              new LedgerOrder(
                  rs.getString(1),
                  new BigDecimal(rs.getString(2)),
                  rs.getString(3),
                  rs.getString(4)));
        }
      }
    } catch (SQLException e) {
      throw new FrameworkException("Cannot list orders", e);
    }
    return orders;
  }

  public static int countResults(String status) {
    init();
    String sql = "SELECT COUNT(*) FROM results WHERE run_id = ? AND status = ?";
    try (Connection c = connect();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, RUN_ID);
      p.setString(2, status);
      try (ResultSet rs = p.executeQuery()) {
        return rs.next() ? rs.getInt(1) : 0;
      }
    } catch (SQLException e) {
      throw new FrameworkException("Cannot count results", e);
    }
  }

  public record LedgerOrder(
      String invoice, BigDecimal total, String paymentMethod, String customerEmail) {}
}
