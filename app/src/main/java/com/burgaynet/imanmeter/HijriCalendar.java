package com.burgaynet.imanmeter;

import java.util.Calendar;

public class HijriCalendar {

    private static final String[] HIJRI_MONTHS = {
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    };

    // Islamic events: key = "month-day" (1-indexed Hijri), value = event name
    private static final String[][] ISLAMIC_EVENTS = {
        {"1-1",  "Islamic New Year"},
        {"1-10", "Day of Ashura"},
        {"3-12", "Mawlid al-Nabi ﷺ"},
        {"7-27", "Isra and Mi'raj"},
        {"8-15", "Shab-e-Barat"},
        {"9-1",  "First Day of Ramadan"},
        {"9-27", "Laylat al-Qadr (probable)"},
        {"10-1", "Eid al-Fitr"},
        {"12-8", "Day of Arafah (approximate)"},
        {"12-10","Eid al-Adha"},
        {"12-18","Eid al-Adha (end of days)"},
    };

    public static int[] gregorianToHijri(int year, int month, int day) {
        // Simple algorithmic conversion (Kuwaiti algorithm)
        long jd = gregorianToJulian(year, month, day);
        return julianToHijri(jd);
    }

    private static long gregorianToJulian(int year, int month, int day) {
        if (month < 3) { year--; month += 12; }
        long a = year / 100;
        long b = 2 - a + (a / 4);
        return (long)(365.25 * (year + 4716)) + (long)(30.6001 * (month + 1)) + day + b - 1524;
    }

    private static int[] julianToHijri(long jd) {
        long l = jd - 1948440 + 10632;
        long n = (l - 1) / 10631;
        l = l - 10631 * n + 354;
        long j = ((10985 - l) / 5316) * ((50 * l) / 17719)
                + (l / 5670) * ((43 * l) / 15238);
        l = l - ((30 - j) / 15) * ((17719 * j) / 50)
                - (j / 16) * ((15238 * j) / 43) + 29;
        long month = (24 * l) / 709;
        long day = l - (709 * month) / 24;
        long year = 30 * n + j - 30;
        return new int[]{(int) year, (int) month, (int) day};
    }

    public static int[] todayHijri() {
        Calendar cal = Calendar.getInstance();
        return gregorianToHijri(cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    public static String getHijriMonthName(int month) {
        if (month < 1 || month > 12) return "Unknown";
        return HIJRI_MONTHS[month - 1];
    }

    public static String formatHijriDate(int[] hijri) {
        return hijri[2] + " " + getHijriMonthName(hijri[1]) + " " + hijri[0] + " AH";
    }

    public static String shortHijri(int[] hijri) {
        return hijri[2] + " " + getHijriMonthName(hijri[1]);
    }

    public static java.util.List<String> getEventsForMonth(int hijriMonth) {
        java.util.List<String> events = new java.util.ArrayList<>();
        for (String[] e : ISLAMIC_EVENTS) {
            String[] parts = e[0].split("-");
            if (Integer.parseInt(parts[0]) == hijriMonth) {
                events.add(parts[1] + " " + getHijriMonthName(hijriMonth) + " — " + e[1]);
            }
        }
        return events;
    }

    public static java.util.List<String[]> getAllEventsForMonth(int hijriMonth) {
        java.util.List<String[]> events = new java.util.ArrayList<>();
        for (String[] e : ISLAMIC_EVENTS) {
            String[] parts = e[0].split("-");
            if (Integer.parseInt(parts[0]) == hijriMonth) {
                events.add(new String[]{parts[1], e[1]});
            }
        }
        return events;
    }
}
