package io.github.manojmadd.framework.driver.options;

import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Per-run download folder under target/, created on first use; browsers are pointed at it. */
public final class DownloadDir {

  private static final Path PATH = Paths.get("target", "downloads").toAbsolutePath();

  private DownloadDir() {}

  public static Path path() {
    try {
      Files.createDirectories(PATH);
    } catch (IOException e) {
      throw new FrameworkException("Cannot create download directory " + PATH, e);
    }
    return PATH;
  }
}
