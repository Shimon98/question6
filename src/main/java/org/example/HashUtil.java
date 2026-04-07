package org.example;

public class HashUtil {

    /*
     * מחלקת עזר סטטית.
     * אין צורך ליצור ממנה אובייקטים, לכן הבנאי פרטי.
     */
    private HashUtil() {
    }

    /*
     * פונקציית המרה מ-8 ספרות ל-4 ספרות.
     * בפתרון זה נלקחות 4 הספרות הימניות של המפתח.
     *
     * דוגמה:
     * 11111000 -> 1000
     * 22221100 -> 1100
     *
     * המתודה גם בודקת שהמפתח אכן מורכב מ-8 ספרות בדיוק.
     */
    public static int hashTo4Digits(String key) {
        if (key == null || !key.matches("\\d{8}")) {
            throw new IllegalArgumentException("Key must contain exactly 8 digits: " + key);
        }
        return Integer.parseInt(key.substring(4, 8));
    }

    /*
     * מתודת עזר להצגת כתובת בפורמט של 4 ספרות עם אפסים מובילים.
     *
     * דוגמה:
     * 7    -> 0007
     * 85   -> 0085
     * 1000 -> 1000
     */
    public static String format4Digits(int value) {
        return String.format("%04d", value);
    }
}