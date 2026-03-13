package com.burgaynet.imanmeter;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class GetStartedActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_started);

        LinearLayout c1 = findViewById(R.id.card1);
        LinearLayout c2 = findViewById(R.id.card2);
        LinearLayout c3 = findViewById(R.id.card3);
        LinearLayout c4 = findViewById(R.id.card4);
        Button btn = findViewById(R.id.btnGetStarted);

        AnimUtils.animateCards(c1, c2, c3, c4, btn);

        btn.setOnClickListener(v -> {
            new PrefManager(this).setFirstLaunchDone();
            AnimUtils.navigateTo(this, MenuActivity.class);
            finish();
        });
    }
}
