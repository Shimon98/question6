package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class RandomFileManager {

    /*
     * table - מייצג את הקובץ האקראי.
     * לכל כתובת אפשרית מ-0000 עד 9999 יש תא במערך.
     *
     * recordMap - מפה שמאפשרת גישה מהירה לרשומה לפי כתובת.
     *
     * usedAddresses - אוסף ממוין של כל הכתובות שבאמת נעשה בהן שימוש.
     * נוח להדפסה מסודרת ולכתיבה לאקסל.
     */
    private final RandomRecord[] table = new RandomRecord[10000];
    private final Map<Integer, RandomRecord> recordMap = new HashMap<>();
    private final TreeSet<Integer> usedAddresses = new TreeSet<>();

    /*
     * המתודה מקבלת שורת קלט אחת, מפרקת אותה למפתח ולתוכן,
     * מפעילה את פונקציית ההמרה, ומכניסה את הרשומה לקובץ האקראי.
     *
     * אם כתובת הבית פנויה:
     * הרשומה נשמרת ישירות בכתובת זו.
     *
     * אם כתובת הבית תפוסה:
     * מחפשים את הכתובת הפנויה הבאה ושומרים שם את הרשומה,
     * ולאחר מכן מעדכנים את השרשרת כך שהרשומה האחרונה תצביע עליה.
     */
    public void insertLine(String line) {
        String key = line.substring(0, 8);
        String content = line.substring(8, 30);

        int homeAddress = HashUtil.hashTo4Digits(key);

        if (table[homeAddress] == null) {
            RandomRecord record = new RandomRecord(key, content, homeAddress, homeAddress);
            saveRecord(record);
            return;
        }

        int freeAddress = findNextFreeAddress(homeAddress);
        RandomRecord newRecord = new RandomRecord(key, content, freeAddress, homeAddress);
        saveRecord(newRecord);

        /*
         * מעבר עד סוף השרשרת כדי לקשר את הרשומה החדשה כרשומה הבאה.
         */
        RandomRecord tail = table[homeAddress];
        while (tail.getNextAddress() != -1) {
            tail = recordMap.get(tail.getNextAddress());
        }
        tail.setNextAddress(freeAddress);
    }

    /*
     * שומר את הרשומה בכל מבני הנתונים הדרושים:
     * 1. במערך הקובץ האקראי.
     * 2. במפה לפי כתובת.
     * 3. בקבוצת הכתובות שבשימוש.
     */
    private void saveRecord(RandomRecord record) {
        table[record.getAddress()] = record;
        recordMap.put(record.getAddress(), record);
        usedAddresses.add(record.getAddress());
    }

    /*
     * מחפש את הכתובת הפנויה הבאה החל מכתובת מסוימת.
     * החיפוש הוא מחזורי:
     * אם הגענו ל-9999 ממשיכים חזרה ל-0000.
     *
     * אם אין מקום פנוי בכלל, נזרקת שגיאה.
     */
    private int findNextFreeAddress(int startAddress) {
        int current = startAddress;

        do {
            if (table[current] == null) {
                return current;
            }

            current++;
            if (current > 9999) {
                current = 0;
            }
        } while (current != startAddress);

        throw new IllegalStateException("No free address left in the random file.");
    }

    public List<Integer> getSortedAddresses() {
        return new ArrayList<>(usedAddresses);
    }

    public Map<Integer, RandomRecord> getRecordMap() {
        return recordMap;
    }

    /*
     * מדפיסה למסך את כל שורות הפלט של הקובץ האקראי.
     * זוהי אחת מדרישות השאלה: להדפיס כל שורת פלט.
     */
    public void printAllOutputLines() {
        System.out.println("===== OUTPUT LINES =====");
        for (int address : usedAddresses) {
            System.out.println(recordMap.get(address));
        }
        System.out.println();
    }

    /*
     * חיפוש רשומה לפי המפתח המקורי.
     *
     * החיפוש מתחיל בכתובת הבית שהתקבלה מפונקציית ההמרה,
     * ואם צריך ממשיך דרך השרשרת באמצעות nextAddress.
     *
     * בנוסף, המתודה סופרת כמה פעולות קריאה בוצעו,
     * ומחזירה גם את אורך השרשרת שאליה הרשומה שייכת.
     */
    public SearchResult searchByKey(String key) {
        int homeAddress = HashUtil.hashTo4Digits(key);
        RandomRecord current = table[homeAddress];
        int reads = 0;

        while (current != null) {
            reads++;

            if (current.getOriginalKey().equals(key)) {
                int chainLength = calculateChainLengthForAddress(current.getAddress());

                return new SearchResult(
                        true,
                        key,
                        current.getAddress(),
                        current.getNextAddress(),
                        reads,
                        chainLength
                );
            }

            if (current.getNextAddress() == -1) {
                break;
            }

            current = recordMap.get(current.getNextAddress());
        }

        return new SearchResult(false, key, -1, -1, reads, 0);
    }

    /*
     * מחשב את אורך השרשרת של רשומה מסוימת.
     * לכל רשומה יש כתובת בית, וממנה ניתן להגיע לראש השרשרת שלה.
     * לאחר מכן עוברים על כל השרשרת וסופרים את מספר הרשומות.
     */
    public int calculateChainLengthForAddress(int address) {
        RandomRecord record = recordMap.get(address);
        if (record == null) {
            return 0;
        }

        int headAddress = record.getHomeAddress();
        RandomRecord current = table[headAddress];
        int length = 0;

        while (current != null) {
            length++;

            if (current.getNextAddress() == -1) {
                break;
            }

            current = recordMap.get(current.getNextAddress());
        }

        return length;
    }

    /*
     * מחשב את אורך השרשרת עבור כל אחת מהרשומות שנשמרו.
     * התוצאה מוחזרת כמפה:
     * כתובת -> אורך השרשרת של הרשומה בכתובת זו
     */
    public Map<Integer, Integer> calculateChainLengthPerAddress() {
        Map<Integer, Integer> result = new HashMap<>();

        for (int address : usedAddresses) {
            result.put(address, calculateChainLengthForAddress(address));
        }

        return result;
    }

    /*
     * מדפיס דוח חיפוש עבור כל הרשומות.
     * בדוח מוצגים:
     * המפתח, הכתובת שנמצאה, הכתובת הבאה, מספר הקריאות,
     * ואורך השרשרת של הרשומה.
     *
     * חלק זה מממש את הדרישה לבצע חיפוש של כל הרשומות
     * ולחשב את אורך השרשרת של כל רשומה.
     */
    public void printSearchReportForAllRecords() {
        System.out.println("===== SEARCH REPORT FOR ALL RECORDS =====");

        for (int address : usedAddresses) {
            RandomRecord record = recordMap.get(address);
            SearchResult result = searchByKey(record.getOriginalKey());

            if (result.isFound()) {
                System.out.println(
                        "KEY=" + result.getKey()
                                + " | FOUND_AT=" + HashUtil.format4Digits(result.getAddress())
                                + " | NEXT=" + (result.getNextAddress() == -1 ? "NULL" : HashUtil.format4Digits(result.getNextAddress()))
                                + " | READS=" + result.getReads()
                                + " | CHAIN_LENGTH=" + result.getChainLength()
                );
            } else {
                System.out.println("KEY=" + result.getKey() + " | NOT FOUND | READS=" + result.getReads());
            }
        }

        System.out.println();
    }

    /*
     * מחלקת עזר פנימית לשמירת תוצאת החיפוש.
     * כך אפשר להחזיר כמה נתונים יחד בצורה מסודרת.
     */
    public static class SearchResult {
        private final boolean found;
        private final String key;
        private final int address;
        private final int nextAddress;
        private final int reads;
        private final int chainLength;

        public SearchResult(boolean found, String key, int address, int nextAddress, int reads, int chainLength) {
            this.found = found;
            this.key = key;
            this.address = address;
            this.nextAddress = nextAddress;
            this.reads = reads;
            this.chainLength = chainLength;
        }

        public boolean isFound() {
            return found;
        }

        public String getKey() {
            return key;
        }

        public int getAddress() {
            return address;
        }

        public int getNextAddress() {
            return nextAddress;
        }

        public int getReads() {
            return reads;
        }

        public int getChainLength() {
            return chainLength;
        }
    }
}