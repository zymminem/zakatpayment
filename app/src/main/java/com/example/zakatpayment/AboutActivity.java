package com.example.zakatpayment;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.TextView;

public class AboutActivity extends AppCompatActivity {

    TextView tvLink;
    Button okButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvLink = findViewById(R.id.tv_link);
        okButton = findViewById(R.id.ok_button);

        tvLink.setOnClickListener(v -> {
            Intent openURL = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/hazimbasar"));
            startActivity(openURL);
        });

        okButton.setOnClickListener(v -> {
            finish();
        });
    }
}
