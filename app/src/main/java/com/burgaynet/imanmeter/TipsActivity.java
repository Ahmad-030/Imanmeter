package com.burgaynet.imanmeter;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
public class TipsActivity extends AppCompatActivity {
    private static final String[][] TIPS = {
        {"🌟","Consistency Over Quantity","The most beloved deeds to Allah are the consistent ones, even if they are small."},
        {"😊","A Smile is Sadaqah","Smiling at your brother is an act of charity. Spread joy with every interaction."},
        {"🌅","Blessings of Fajr","Whoever prays Fajr on time is under the protection of Allah for that entire day."},
        {"📖","Read Daily","Even one ayah of the Quran a day brings light and guidance to your soul."},
        {"🤲","Make Du'a Often","Du'a is the weapon of the believer. Turn to Allah in every moment — big or small."},
        {"💧","Istighfar Daily","Seeking forgiveness purifies the heart and opens doors you cannot imagine."},
        {"🕌","Sunnah Prayers","Sunnah prayers guard your obligatory Fard prayers and raise your rank."},
        {"🧠","Morning Dhikr","Begin each morning with the remembrance of Allah to protect yourself throughout the day."},
        {"🌙","Evening Dhikr","End each evening with Dhikr to maintain connection with Allah as you rest."},
        {"❤️","Love for the Prophet ﷺ","Acting on even one Sunnah daily is a declaration of love for the Prophet ﷺ."},
        {"🤝","Help Others","The best of people are those who are most beneficial to others."},
        {"🌿","Gratitude Grows Blessings","If you are grateful, Allah will surely increase you in every way."},
        {"🏡","Rights of Parents","Honour your parents daily — their pleasure is connected to Allah's pleasure."},
        {"💝","Give in Charity","Sadaqah does not decrease wealth. Give whatever you can — it returns multiplied."},
        {"🌄","Rise Early","The early morning hours are blessed. Establish your Fajr and start with purpose."},
    };
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);
        LinearLayout ll = findViewById(R.id.llTipsList);
        ((TextView)findViewById(R.id.btnBack)).setOnClickListener(v->AnimUtils.navigateBack(this));
        int dp=0; int delay=0;
        for(String[] tip:TIPS){
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(getDrawable(R.drawable.tip_card_bg)); card.setPadding(dp(16),dp(16),dp(16),dp(16));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0,0,0,dp(12)); card.setLayoutParams(lp);
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT));
            TextView em=new TextView(this); em.setText(tip[0]); em.setTextSize(22f);
            LinearLayout.LayoutParams elp=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            elp.setMarginEnd(dp(10)); em.setLayoutParams(elp);
            TextView title=new TextView(this); title.setText(tip[1]); title.setTextSize(15f);
            title.setTypeface(null,android.graphics.Typeface.BOLD);
            title.setTextColor(getResources().getColor(R.color.primary,null));
            title.setLayoutParams(new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f));
            row.addView(em); row.addView(title); card.addView(row);
            android.view.View div=new android.view.View(this); div.setBackgroundColor(getResources().getColor(R.color.divider,null));
            LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,dp(1));
            dlp.setMargins(0,dp(8),0,dp(8)); div.setLayoutParams(dlp); card.addView(div);
            TextView body=new TextView(this); body.setText(tip[2]); body.setTextSize(14f);
            body.setTextColor(getResources().getColor(R.color.text_secondary,null)); body.setLineSpacing(0,1.5f);
            card.addView(body); ll.addView(card);
            AnimUtils.slideUp(card, delay); delay+=60;
        }
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
}
