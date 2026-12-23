package io.github.manojmadd.framework.utils;

import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads a sheet into a list of header->value maps, so a TestNG DataProvider can turn one Excel row
 * into one test execution. The first row is the header; empty rows are skipped; every value comes
 * back as the text Excel would display (no 1.0 for 1).
 */
public final class ExcelUtils {

  private static final DataFormatter FORMATTER = new DataFormatter();

  private ExcelUtils() {}

  public static List<Map<String, String>> readSheet(String classpathResource, String sheetName) {
    try (InputStream in =
        ExcelUtils.class.getClassLoader().getResourceAsStream(classpathResource)) {
      if (in == null) {
        throw new FrameworkException("Excel resource not found on classpath: " + classpathResource);
      }
      try (Workbook workbook = WorkbookFactory.create(in)) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
          throw new FrameworkException(
              "Sheet '" + sheetName + "' not found in " + classpathResource);
        }
        return rows(sheet);
      }
    } catch (IOException e) {
      throw new FrameworkException("Cannot read " + classpathResource, e);
    }
  }

  private static List<Map<String, String>> rows(Sheet sheet) {
    List<Map<String, String>> result = new ArrayList<>();
    Row header = sheet.getRow(sheet.getFirstRowNum());
    List<String> columns = new ArrayList<>();
    for (Cell cell : header) {
      columns.add(FORMATTER.formatCellValue(cell).trim());
    }
    for (int r = header.getRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
      Row row = sheet.getRow(r);
      if (row == null) {
        continue;
      }
      Map<String, String> values = new LinkedHashMap<>();
      boolean empty = true;
      for (int c = 0; c < columns.size(); c++) {
        Cell cell = row.getCell(c, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        String value = cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
        if (!value.isEmpty()) {
          empty = false;
        }
        values.put(columns.get(c), value);
      }
      if (!empty) {
        result.add(values);
      }
    }
    return result;
  }

  /** TestNG-friendly shape: one Object[] per row holding the row map. */
  public static Object[][] asDataProvider(List<Map<String, String>> rows) {
    Object[][] data = new Object[rows.size()][1];
    for (int i = 0; i < rows.size(); i++) {
      data[i][0] = rows.get(i);
    }
    return data;
  }
}
