package org.example;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class InputFileReader {

    /*
     * מחלקת עזר לקריאת קובץ הקלט.
     * אין צורך ליצור אובייקט מהמחלקה, לכן הבנאי פרטי.
     */
    private InputFileReader() {
    }

    /*
     * קוראת את כל השורות מקובץ הקלט.
     *
     * הדרישות הנבדקות בכל שורה:
     * 1. אורך השורה חייב להיות בדיוק 30 תווים.
     * 2. 8 התווים הראשונים חייבים להיות ספרות בלבד.
     * 3. 22 התווים האחרונים הם התוכן של הרשומה.
     *
     * אם אחת השורות אינה תקינה, התוכנית תזרוק שגיאה ותעצור,
     * כדי לא להמשיך עם קלט שגוי.
     */
    public static List<String> readLines(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {

                /*
                 * מדלגים על שורות ריקות, אם יש.
                 */
                if (line.isBlank()) {
                    continue;
                }

                /*
                 * כל רשומה חייבת להיות בדיוק באורך 30 תווים.
                 */
                if (line.length() != 30) {
                    throw new IllegalArgumentException(
                            "Invalid line length. Expected 30, got " + line.length() + " | line=" + line
                    );
                }

                String key = line.substring(0, 8);
                String content = line.substring(8, 30);

                /*
                 * המפתח חייב להכיל בדיוק 8 ספרות.
                 */
                if (!key.matches("\\d{8}")) {
                    throw new IllegalArgumentException("Invalid key. Must contain exactly 8 digits: " + key);
                }

                /*
                 * בדיקה נוספת שהתוכן אכן באורך 22 תווים.
                 */
                if (content.length() != 22) {
                    throw new IllegalArgumentException("Invalid content length. Must be 22: " + content.length());
                }

                lines.add(line);
            }
        }

        return lines;
    }
}