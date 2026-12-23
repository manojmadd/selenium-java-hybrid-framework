package io.github.manojmadd.framework.utils;

import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;
import org.openqa.selenium.support.ui.FluentWait;

/**
 * Files for uploads and downloads: classpath resources as real paths, generated fixtures, download
 * waits.
 */
public final class FileUtils {

  private FileUtils() {}

  /** A classpath resource as a filesystem path (Selenium's file input needs a real path). */
  public static Path resource(String classpathResource) {
    var url = FileUtils.class.getClassLoader().getResource(classpathResource);
    if (url == null) {
      throw new FrameworkException("Resource not found on classpath: " + classpathResource);
    }
    try {
      if ("file".equals(url.getProtocol())) {
        return Paths.get(url.toURI());
      }
      // inside a jar: copy out to target/
      Path copy =
          Files.createTempFile(
              ensureDir(Paths.get("target", "fixtures")),
              "res-",
              "-" + Paths.get(classpathResource).getFileName());
      try (InputStream in = url.openStream()) {
        Files.copy(in, copy, StandardCopyOption.REPLACE_EXISTING);
      }
      return copy;
    } catch (IOException | URISyntaxException e) {
      throw new FrameworkException("Cannot materialise " + classpathResource, e);
    }
  }

  /** A throwaway file of exactly {@code bytes} bytes, for size-limit tests. */
  public static Path ofSize(String fileName, long bytes) {
    try {
      Path dir = ensureDir(Paths.get("target", "fixtures"));
      Path file = dir.resolve(fileName);
      byte[] chunk = new byte[64 * 1024];
      Arrays.fill(chunk, (byte) 'x');
      try (var out = Files.newOutputStream(file)) {
        long remaining = bytes;
        while (remaining > 0) {
          int n = (int) Math.min(chunk.length, remaining);
          out.write(chunk, 0, n);
          remaining -= n;
        }
      }
      return file;
    } catch (IOException e) {
      throw new FrameworkException("Cannot create fixture " + fileName, e);
    }
  }

  public static Path emptyFile(String fileName) {
    return ofSize(fileName, 0);
  }

  public static Path ensureDir(Path dir) {
    try {
      return Files.createDirectories(dir);
    } catch (IOException e) {
      throw new FrameworkException("Cannot create " + dir, e);
    }
  }

  /** Waits for a finished download (no .crdownload/.part) whose name contains {@code namePart}. */
  public static Path waitForDownload(Path downloadDir, String namePart, Duration timeout) {
    return new FluentWait<>(downloadDir)
        .withTimeout(timeout)
        .pollingEvery(Duration.ofMillis(250))
        .withMessage(
            "No download containing '" + namePart + "' in " + downloadDir + " within " + timeout)
        .until(dir -> findDownload(dir, namePart).orElse(null));
  }

  private static Optional<Path> findDownload(Path dir, String namePart) {
    if (!Files.isDirectory(dir)) {
      return Optional.empty();
    }
    try (Stream<Path> files = Files.list(dir)) {
      return files
          .filter(p -> p.getFileName().toString().contains(namePart))
          .filter(p ->
              !p.toString().endsWith(".crdownload")
                  && !p.toString().endsWith(".part")
                  && !p.toString().endsWith(".tmp"))
          .findFirst();
    } catch (IOException e) {
      return Optional.empty();
    }
  }

  public static long size(Path file) {
    try {
      return Files.size(file);
    } catch (IOException e) {
      throw new FrameworkException("Cannot stat " + file, e);
    }
  }
}
