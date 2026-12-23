package io.github.manojmadd.framework.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Read an HTML table as header->cell maps so assertions talk about columns, not indexes. */
public final class TableUtils {

  private TableUtils() {}

  public static List<String> headers(WebElement table) {
    return table.findElements(By.cssSelector("thead th, tr th")).stream()
        .map(h -> h.getText().strip())
        .toList();
  }

  public static List<Map<String, String>> rows(WebElement table) {
    List<String> headers = headers(table);
    List<Map<String, String>> rows = new ArrayList<>();
    for (WebElement tr : table.findElements(By.cssSelector("tbody tr"))) {
      List<WebElement> cells = tr.findElements(By.tagName("td"));
      if (cells.isEmpty()) {
        continue;
      }
      Map<String, String> row = new LinkedHashMap<>();
      for (int i = 0; i < cells.size(); i++) {
        String key = i < headers.size() && !headers.get(i).isEmpty() ? headers.get(i) : "col" + i;
        row.put(key, cells.get(i).getText().strip());
      }
      rows.add(row);
    }
    return rows;
  }

  public static List<String> column(WebElement table, String header) {
    return rows(table).stream().map(r -> r.getOrDefault(header, "")).toList();
  }

  public static int rowCount(WebElement table) {
    return table.findElements(By.cssSelector("tbody tr")).size();
  }
}
