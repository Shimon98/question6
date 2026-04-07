package org.example;

import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        /*
         * נתיבי הקבצים:
         * inputTxtPath - קובץ הקלט המקורי.
         * inputExcelPath - קובץ אקסל של הקלט.
         * outputExcelPath - קובץ אקסל של הפלט.
         */
        String inputTxtPath = "src/main/resources/input.txt";
        String inputExcelPath = "C:\\Users\\lagzi\\Documents\\stady\\input_random_file.xlsx";
        String outputExcelPath = "C:\\Users\\lagzi\\Documents\\stady\\output_random_file.xlsx";

        try {
            /*
             * שלב 1 - קריאת קובץ הקלט.
             */
            List<String> inputLines = InputFileReader.readLines(inputTxtPath);

            /*
             * שלב 2 - הדפסת כל שורות הקלט למסך,
             * בהתאם לדרישת השאלה.
             */
            System.out.println("===== INPUT LINES =====");
            for (String line : inputLines) {
                System.out.println(line);
            }
            System.out.println();

            /*
             * שלב 3 - יצירת קובץ אקסל של הקלט.
             */
            ExcelFileUtil.writeInputExcel(inputExcelPath, inputLines);

            /*
             * שלב 4 - יצירת מנהל הקובץ האקראי.
             */
            RandomFileManager manager = new RandomFileManager();

            /*
             * שלב 5 - הכנסת כל הרשומות לקובץ האקראי.
             */
            for (String line : inputLines) {
                manager.insertLine(line);
            }

            /*
             * שלב 6 - הדפסת כל שורות הפלט למסך.
             */
            manager.printAllOutputLines();

            /*
             * שלב 7 - חיפוש כל הרשומות וחישוב אורך השרשרת של כל אחת.
             */
            manager.printSearchReportForAllRecords();

            /*
             * שלב 8 - חישוב אורכי השרשראות לכל הרשומות.
             */
            Map<Integer, Integer> chainLengthPerAddress = manager.calculateChainLengthPerAddress();

            /*
             * שלב 9 - יצירת קובץ אקסל של הפלט.
             */
            ExcelFileUtil.writeOutputExcel(
                    outputExcelPath,
                    manager.getSortedAddresses(),
                    manager.getRecordMap(),
                    chainLengthPerAddress
            );

            /*
             * שלב 10 - הדפסת הודעת סיום והצגת נתיבי הקבצים שנוצרו.
             */
            System.out.println("===== FILES CREATED SUCCESSFULLY =====");
            System.out.println("Input Excel : " + inputExcelPath);
            System.out.println("Output Excel: " + outputExcelPath);

        } catch (Exception e) {
            /*
             * במקרה של שגיאה, נדפיס את פירוט השגיאה למסך
             * כדי שיהיה אפשר לזהות את הבעיה.
             */
            e.printStackTrace();
        }
    }
}