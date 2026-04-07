package org.example;

public class RandomRecord {

    /*
     * originalKey - המספר המקורי מתוך קובץ הקלט, באורך 8 ספרות.
     * content - התוכן של הרשומה, באורך 22 תווים.
     * address - הכתובת בפועל שבה הרשומה נשמרה בקובץ האקראי.
     * homeAddress - כתובת הבית שהתקבלה מפונקציית ההמרה.
     * nextAddress - כתובת הרשומה הבאה בשרשרת.
     *               אם אין רשומה הבאה, נשמר הערך 1-.
     */
    private final String originalKey;
    private final String content;
    private final int address;
    private final int homeAddress;
    private int nextAddress;

    /*
     * בנאי המחלקה.
     * בעת יצירת רשומה חדשה, עדיין אין לה המשך בשרשרת,
     * ולכן nextAddress מאותחל ל-1-.
     */
    public RandomRecord(String originalKey, String content, int address, int homeAddress) {
        this.originalKey = originalKey;
        this.content = content;
        this.address = address;
        this.homeAddress = homeAddress;
        this.nextAddress = -1;
    }

    public String getOriginalKey() {
        return originalKey;
    }

    public String getContent() {
        return content;
    }

    public int getAddress() {
        return address;
    }

    public int getHomeAddress() {
        return homeAddress;
    }

    public int getNextAddress() {
        return nextAddress;
    }

    public void setNextAddress(int nextAddress) {
        this.nextAddress = nextAddress;
    }

    /*
     * מחזירה את כתובת הרשומה הבאה כטקסט בן 4 ספרות.
     * אם אין רשומה הבאה, מוחזר מחרוזת ריקה.
     * מתודה זו נוחה במיוחד לכתיבה לקובץ האקסל.
     */
    public String getNextAddressAsText() {
        return nextAddress == -1 ? "" : HashUtil.format4Digits(nextAddress);
    }

    /*
     * הצגה נוחה של הרשומה למסך.
     * משמשת להדפסת שורות הפלט בזמן ריצת התוכנית.
     */
    @Override
    public String toString() {
        return "ADDR=" + HashUtil.format4Digits(address)
                + " | KEY=" + originalKey
                + " | NEXT=" + (nextAddress == -1 ? "NULL" : HashUtil.format4Digits(nextAddress))
                + " | HOME=" + HashUtil.format4Digits(homeAddress)
                + " | CONTENT=" + content;
    }
}