package com.burgaynet.imanmeter;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PrefManager {
    private static final String PREFS_NAME = "ImanMeterPrefs";
    private static final int MAX_HISTORY = 20;
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public PrefManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public static String today() {
        return new SimpleDateFormat("yyyy_MM_dd", Locale.getDefault()).format(new Date());
    }

    public static String displayDate() {
        return new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(new Date());
    }

    // First launch
    public boolean isFirstLaunch() { return prefs.getBoolean("first_launch", true); }
    public void setFirstLaunchDone() { editor.putBoolean("first_launch", false).apply(); }

    // Namaz
    public void saveNamaz(boolean fajr, boolean dhuhr, boolean asr, boolean maghrib, boolean isha) {
        String d = today();
        editor.putBoolean("fajr_" + d, fajr).putBoolean("dhuhr_" + d, dhuhr)
              .putBoolean("asr_" + d, asr).putBoolean("maghrib_" + d, maghrib)
              .putBoolean("isha_" + d, isha).apply();
    }
    public boolean getNamazState(String prayer) { return prefs.getBoolean(prayer + "_" + today(), false); }
    public int getNamazCount() {
        String d = today(); int c = 0;
        for (String p : new String[]{"fajr","dhuhr","asr","maghrib","isha"})
            if (prefs.getBoolean(p + "_" + d, false)) c++;
        return c;
    }

    // Sunnah checklist
    public void saveSunnahScore(int score) { editor.putInt("sunnah_score_" + today(), score).apply(); }
    public int getSunnahScore() { return prefs.getInt("sunnah_score_" + today(), 0); }
    public void saveSunnahChecks(boolean morning, boolean quran, boolean sunnahPrayer, boolean smile, boolean charity, boolean evening) {
        String d = today();
        editor.putBoolean("cb_morning_" + d, morning).putBoolean("cb_quran_" + d, quran)
              .putBoolean("cb_sunnahprayer_" + d, sunnahPrayer).putBoolean("cb_smile_" + d, smile)
              .putBoolean("cb_charity_" + d, charity).putBoolean("cb_evening_" + d, evening).apply();
    }
    public boolean getSunnahCheck(String key) { return prefs.getBoolean(key + "_" + today(), false); }

    // Personal Sunnahs
    public List<String> getPersonalSunnahs() {
        String raw = prefs.getString("personal_sunnahs", "");
        if (raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split("\\|\\|")));
    }
    public void addPersonalSunnah(String item) {
        List<String> list = getPersonalSunnahs();
        if (list.size() >= MAX_HISTORY) list.remove(0);
        list.add(item);
        editor.putString("personal_sunnahs", join(list, "||")).apply();
    }
    public void clearPersonalSunnahs() { editor.putString("personal_sunnahs", "").apply(); }

    // Reflection
    public void saveReflection(String text) {
        editor.putString("reflection_" + today(), text).apply();
        addReflectionHistory(today().replace("_", "-") + ": " + text);
    }
    public String getReflection() { return prefs.getString("reflection_" + today(), ""); }
    private void addReflectionHistory(String entry) {
        List<String> list = getReflectionHistory();
        if (list.size() >= MAX_HISTORY) list.remove(0);
        list.add(entry);
        editor.putString("reflection_history", join(list, "||")).apply();
    }
    public List<String> getReflectionHistory() {
        String raw = prefs.getString("reflection_history", "");
        if (raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split("\\|\\|")));
    }
    public void clearReflectionHistory() { editor.putString("reflection_history", "").apply(); }

    // Streak
    public int getStreak() { return prefs.getInt("streak", 0); }
    public void updateStreak() {
        String d = today();
        String lastActive = prefs.getString("last_active_day", "");
        if (d.equals(lastActive)) return;
        String yesterday = new SimpleDateFormat("yyyy_MM_dd", Locale.getDefault())
                .format(new Date(System.currentTimeMillis() - 86400000L));
        int streak = prefs.getInt("streak", 0);
        streak = lastActive.equals(yesterday) ? streak + 1 : 1;
        editor.putInt("streak", streak).putString("last_active_day", d).apply();
    }

    // Score history
    public void addScoreHistory(String entry) {
        List<String> list = getScoreHistory();
        if (list.size() >= MAX_HISTORY) list.remove(0);
        list.add(entry);
        editor.putString("score_history", join(list, "||")).apply();
    }
    public List<String> getScoreHistory() {
        String raw = prefs.getString("score_history", "");
        if (raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split("\\|\\|")));
    }
    public void clearScoreHistory() { editor.putString("score_history", "").apply(); }

    // Tasbeeh
    public int getTasbeehCount(String dhikrKey) { return prefs.getInt("tasbeeh_" + dhikrKey, 0); }
    public void setTasbeehCount(String dhikrKey, int count) { editor.putInt("tasbeeh_" + dhikrKey, count).apply(); }
    public void resetAllTasbeeh() {
        for (String k : new String[]{"subhanallah","alhamdulillah","allahuakbar","lailaha","astaghfirullah"})
            editor.putInt("tasbeeh_" + k, 0);
        editor.apply();
    }

    private String join(List<String> list, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) { if (i > 0) sb.append(sep); sb.append(list.get(i)); }
        return sb.toString();
    }
}
