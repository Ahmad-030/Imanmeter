package com.burgaynet.imanmeter;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
public class AboutActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        ((TextView)findViewById(R.id.btnBack)).setOnClickListener(v->AnimUtils.navigateBack(this));
        AnimUtils.fadeIn(findViewById(android.R.id.content));
    }
}
