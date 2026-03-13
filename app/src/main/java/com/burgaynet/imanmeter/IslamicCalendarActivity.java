package com.burgaynet.imanmeter;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.List;

public class IslamicCalendarActivity extends AppCompatActivity {

    private int[] todayHijri;
    private int displayYear, displayMonth;
    private TextView tvMonthYear, tvHijriDate, tvGregorian, tvHijriDay;
    private LinearLayout llGrid, llEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_islamic_calendar);

        todayHijri    = HijriCalendar.todayHijri();
        displayYear   = todayHijri[0];
        displayMonth  = todayHijri[1];

        tvMonthYear   = findViewById(R.id.tvMonthYear);
        tvHijriDate   = findViewById(R.id.tvHijriDateBig);
        tvGregorian   = findViewById(R.id.tvGregorianDate);
        tvHijriDay    = findViewById(R.id.tvHijriDay);
        llGrid        = findViewById(R.id.llCalendarGrid);
        llEvents      = findViewById(R.id.llEvents);

        tvHijriDate.setText(HijriCalendar.formatHijriDate(todayHijri));
        tvGregorian.setText(PrefManager.displayDate());
        tvHijriDay.setText(String.valueOf(todayHijri[2]));

        renderCalendar();
        AnimUtils.fadeIn(llGrid);

        findViewById(R.id.btnPrevMonth).setOnClickListener(v -> {
            displayMonth--;
            if (displayMonth < 1) { displayMonth = 12; displayYear--; }
            renderCalendar();
        });
        findViewById(R.id.btnNextMonth).setOnClickListener(v -> {
            displayMonth++;
            if (displayMonth > 12) { displayMonth = 1; displayYear++; }
            renderCalendar();
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> AnimUtils.navigateBack(this));
    }

    private void renderCalendar() {
        tvMonthYear.setText(HijriCalendar.getHijriMonthName(displayMonth) + "  " + displayYear + " AH");
        llGrid.removeAllViews();
        llEvents.removeAllViews();

        // Hijri month has 29 or 30 days; alternate (simplified)
        int daysInMonth = (displayMonth % 2 == 1 || displayMonth == 12) ? 30 : 29;

        // Calculate starting day of week (approximate using JD)
        int[] gregStart = HijriCalendar.gregorianToHijri(displayYear, displayMonth, 1);
        // We'll use a simple offset based on today
        int startDow = getStartDayOfWeek(displayYear, displayMonth);

        int cellIdx = 0;
        LinearLayout row = null;

        for (int i = 0; i < startDow + daysInMonth; i++) {
            if (cellIdx % 7 == 0) {
                row = new LinearLayout(this);
                row.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                row.setOrientation(LinearLayout.HORIZONTAL);
                llGrid.addView(row);
            }

            TextView cell = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(2), dp(2), dp(2), dp(2));
            cell.setLayoutParams(lp);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(0, dp(10), 0, dp(10));

            int dayNum = i - startDow + 1;
            if (i < startDow || dayNum > daysInMonth) {
                cell.setText("");
            } else {
                cell.setText(String.valueOf(dayNum));
                cell.setTextSize(14f);

                boolean isToday = (dayNum == todayHijri[2]
                        && displayMonth == todayHijri[1]
                        && displayYear == todayHijri[0]);
                boolean isFriday = ((startDow + dayNum - 1) % 7 == 5);

                if (isToday) {
                    cell.setBackground(getDrawable(R.drawable.calendar_day_today));
                    cell.setTextColor(getResources().getColor(R.color.white, null));
                    cell.setTypeface(null, Typeface.BOLD);
                } else if (isFriday) {
                    cell.setTextColor(getResources().getColor(R.color.gold, null));
                    cell.setTypeface(null, Typeface.BOLD);
                } else {
                    cell.setTextColor(getResources().getColor(R.color.text_primary, null));
                }
            }
            if (row != null) row.addView(cell);
            cellIdx++;
        }

        // Fill last row
        if (cellIdx % 7 != 0 && row != null) {
            for (int i = cellIdx % 7; i < 7; i++) {
                TextView empty = new TextView(this);
                empty.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(empty);
            }
        }

        // Events
        List<String[]> events = HijriCalendar.getAllEventsForMonth(displayMonth);
        if (events.isEmpty()) {
            TextView noEvt = new TextView(this);
            noEvt.setText("No major Islamic events this month.");
            noEvt.setTextSize(14f);
            noEvt.setTextColor(getResources().getColor(R.color.text_secondary, null));
            llEvents.addView(noEvt);
        } else {
            for (String[] evt : events) {
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setBackground(getDrawable(R.drawable.event_card_bg));
                card.setGravity(android.view.View.GONE | android.view.Gravity.CENTER_VERTICAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(dp(16), dp(14), dp(16), dp(14));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                clp.setMargins(0, 0, 0, dp(10));
                card.setLayoutParams(clp);

                TextView dot = new TextView(this);
                dot.setText("🌙");
                dot.setTextSize(18f);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                dlp.setMarginEnd(dp(12));
                dot.setLayoutParams(dlp);

                LinearLayout info = new LinearLayout(this);
                info.setOrientation(LinearLayout.VERTICAL);
                info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView name = new TextView(this);
                name.setText(evt[1]);
                name.setTextSize(15f);
                name.setTypeface(null, Typeface.BOLD);
                name.setTextColor(getResources().getColor(R.color.primary, null));

                TextView date = new TextView(this);
                date.setText(evt[0] + " " + HijriCalendar.getHijriMonthName(displayMonth));
                date.setTextSize(12f);
                date.setTextColor(getResources().getColor(R.color.text_secondary, null));

                info.addView(name); info.addView(date);
                card.addView(dot); card.addView(info);
                llEvents.addView(card);
                AnimUtils.slideUp(card, 0);
            }
        }
    }

    private int getStartDayOfWeek(int hijriYear, int hijriMonth) {
        // Use today's Gregorian calendar as anchor
        Calendar cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun
        int[] todayH = HijriCalendar.todayHijri();
        int dayDiff = (hijriYear - todayH[0]) * 354
                + (hijriMonth - todayH[1]) * 29
                + (1 - todayH[2]);
        return ((dow + dayDiff) % 7 + 7) % 7;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
