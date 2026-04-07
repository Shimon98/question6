package org.example;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ExcelFileUtil {

    /*
     * מחלקת עזר ליצירת קבצי אקסל.
     * אין צורך ליצור ממנה אובייקטים.
     */
    private ExcelFileUtil() {
    }

    /*
     * יוצרת קובץ אקסל של קלט.
     * כל שורת קלט נשמרת בשורה נפרדת,
     * כדי שניתן יהיה לצרף גם את קובץ הקלט באקסל להגשה.
     */
    public static void writeInputExcel(String filePath, List<String> inputLines) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("INPUT");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("FULL_LINE");

            for (int i = 0; i < inputLines.size(); i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(inputLines.get(i));
            }

            sheet.autoSizeColumn(0);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }

    /*
     * יוצרת קובץ אקסל של הפלט.
     *
     * Sheet ראשון:
     * לפי דרישת המרצה - מספר השורה באקסל זהה לכתובת.
     * עמודה A = המספר המקורי
     * עמודה B = כתובת הרשומה הבאה
     *
     * Sheet שני:
     * טבלה נוחה לקריאה ובדיקה.
     *
     * Sheet שלישי:
     * טבלת אורכי השרשראות.
     */
    public static void writeOutputExcel(String filePath,
                                        List<Integer> usedAddresses,
                                        Map<Integer, RandomRecord> recordMap,
                                        Map<Integer, Integer> chainLengthPerAddress) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet exactSheet = workbook.createSheet("OUTPUT_BY_ADDRESS");

            for (int address : usedAddresses) {
                RandomRecord record = recordMap.get(address);

                /*
                 * הרשומה נכתבת בשורה הזהה למספר הכתובת,
                 * בהתאם לדרישה בשאלה.
                 */
                Row row = exactSheet.createRow(address);
                row.createCell(0).setCellValue(record.getOriginalKey());
                row.createCell(1).setCellValue(record.getNextAddressAsText());
            }

            exactSheet.setColumnWidth(0, 5000);
            exactSheet.setColumnWidth(1, 5000);

            Sheet readableSheet = workbook.createSheet("OUTPUT_READABLE");

            Row readableHeader = readableSheet.createRow(0);
            readableHeader.createCell(0).setCellValue("ADDRESS");
            readableHeader.createCell(1).setCellValue("ORIGINAL_KEY");
            readableHeader.createCell(2).setCellValue("NEXT_ADDRESS");
            readableHeader.createCell(3).setCellValue("HOME_ADDRESS");
            readableHeader.createCell(4).setCellValue("CONTENT");
            readableHeader.createCell(5).setCellValue("CHAIN_LENGTH");

            int rowIndex = 1;
            for (int address : usedAddresses) {
                RandomRecord record = recordMap.get(address);

                Row row = readableSheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(HashUtil.format4Digits(record.getAddress()));
                row.createCell(1).setCellValue(record.getOriginalKey());
                row.createCell(2).setCellValue(record.getNextAddressAsText());
                row.createCell(3).setCellValue(HashUtil.format4Digits(record.getHomeAddress()));
                row.createCell(4).setCellValue(record.getContent());
                row.createCell(5).setCellValue(chainLengthPerAddress.get(address));
            }

            for (int i = 0; i <= 5; i++) {
                readableSheet.autoSizeColumn(i);
            }

            Sheet chainSheet = workbook.createSheet("CHAIN_LENGTHS");

            Row header = chainSheet.createRow(0);
            header.createCell(0).setCellValue("ADDRESS");
            header.createCell(1).setCellValue("CHAIN_LENGTH");

            int chainRowIndex = 1;
            for (int address : usedAddresses) {
                Row row = chainSheet.createRow(chainRowIndex++);
                row.createCell(0).setCellValue(HashUtil.format4Digits(address));
                row.createCell(1).setCellValue(chainLengthPerAddress.get(address));
            }

            chainSheet.autoSizeColumn(0);
            chainSheet.autoSizeColumn(1);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }
}