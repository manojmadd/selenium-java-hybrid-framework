import java.io.FileOutputStream;
import java.nio.file.Path;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Regenerates src/test/resources/testdata/payment_matrix.xlsx. Run from the repo root:
 * java -cp "$(cat target/cp.txt)" tools/GeneratePaymentMatrix.java
 * The sheet is the single source of truth for the data-driven payment tests; edit here, not in
 * Excel, so the matrix stays reviewable in git.
 */
public class GeneratePaymentMatrix {
  public static void main(String[] args) throws Exception {
    String[] header = {
      "case_id", "method", "field_1", "value_1", "field_2", "value_2", "field_3", "value_3",
      "field_4", "value_4", "expect", "expected_message", "healthcare_mapping"
    };
    String[][] rows = {
      // happy paths: one per method
      {"PAY-01", "bank-transfer", "bank_name", "Demo Bank", "account_name", "Test Customer", "account_number", "123456789012", "", "", "success", "Payment was successful", "Hospital bank transfer"},
      {"PAY-02", "cash-on-delivery", "", "", "", "", "", "", "", "", "success", "Payment was successful", "Pay at pharmacy counter"},
      {"PAY-03", "credit-card", "credit_card_number", "4111-1111-1111-1111", "expiration_date", "12/2030", "cvv", "123", "card_holder_name", "Test Customer", "success", "Payment was successful", "Patient card payment"},
      {"PAY-04", "buy-now-pay-later", "monthly_installments", "6", "", "", "", "", "", "", "success", "Payment was successful", "Equipment EMI plan"},
      {"PAY-05", "gift-card", "gift_card_number", "ABCD1234EFGH5678", "validation_code", "1234", "", "", "", "", "success", "Payment was successful", "Health wallet voucher"},
      // negatives: client-side validation must block the Check payment button
      {"PAY-06", "credit-card", "credit_card_number", "1234", "expiration_date", "12/2030", "cvv", "123", "card_holder_name", "Test Customer", "validation", "Invalid card number format.", "Card typo"},
      {"PAY-07", "credit-card", "credit_card_number", "4111-1111-1111-1111", "expiration_date", "01/2020", "cvv", "123", "card_holder_name", "Test Customer", "validation", "Expiration date must be in the future.", "Expired card"},
      {"PAY-08", "credit-card", "credit_card_number", "4111-1111-1111-1111", "expiration_date", "12/2030", "cvv", "12", "card_holder_name", "Test Customer", "validation", "CVV must be 3 or 4 digits.", "Bad CVV"},
      {"PAY-09", "bank-transfer", "bank_name", "B@nk!", "account_name", "Test Customer", "account_number", "123456789012", "", "", "validation", "Bank name can only contain letters and spaces.", "Bad bank name"},
      {"PAY-10", "bank-transfer", "bank_name", "Demo Bank", "account_name", "Test Customer", "account_number", "abc", "", "", "validation", "Account number must be numeric.", "Bad account number"},
      {"PAY-11", "gift-card", "gift_card_number", "ab-12", "validation_code", "1234", "", "", "", "", "validation", "Please enter a valid gift card number: exactly 16 letters and/or digits.", "Bad voucher number"},
      {"PAY-12", "gift-card", "gift_card_number", "ABCD1234EFGH5678", "validation_code", "1", "", "", "", "", "validation", "Please enter a valid validation code: exactly 4 letters and/or digits.", "Bad voucher code"},
    };
    try (XSSFWorkbook wb = new XSSFWorkbook()) {
      Sheet sheet = wb.createSheet("payments");
      Font bold = wb.createFont();
      bold.setBold(true);
      CellStyle headStyle = wb.createCellStyle();
      headStyle.setFont(bold);
      Row h = sheet.createRow(0);
      for (int i = 0; i < header.length; i++) {
        Cell c = h.createCell(i);
        c.setCellValue(header[i]);
        c.setCellStyle(headStyle);
      }
      for (int r = 0; r < rows.length; r++) {
        Row row = sheet.createRow(r + 1);
        for (int c = 0; c < rows[r].length; c++) {
          row.createCell(c).setCellValue(rows[r][c]);
        }
      }
      for (int i = 0; i < header.length; i++) {
        sheet.autoSizeColumn(i);
      }
      Path out = Path.of("src/test/resources/testdata/payment_matrix.xlsx");
      try (FileOutputStream fos = new FileOutputStream(out.toFile())) {
        wb.write(fos);
      }
      System.out.println("wrote " + out + " with " + rows.length + " rows");
    }
  }
}
