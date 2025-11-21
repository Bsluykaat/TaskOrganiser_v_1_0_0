package com.kerumitbsl.taskorganiser;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.kerumitbsl.taskorganiser.R;

public class CounterCreatingActivity extends AppCompatActivity {
    Button cancelButton, createButton;
    EditText descriptionTextView, nameTextView;
    AdView bannerAdView;
    View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()){
                case R.id.add_new_counter:
                    Intent intent = new Intent();
                    intent.putExtra("nameForCounter", nameTextView.getText().toString());
                    intent.putExtra("descriptionForCounter", descriptionTextView.getText().toString());
                    setResult(RESULT_OK, intent);
                    finish();
                    break;
                case R.id.cancel_new_counter:
                    setResult(RESULT_CANCELED);
                    finish();
                    break;
            }
        }
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter_creating);
        nameTextView = findViewById(R.id.name_of_counter);
        descriptionTextView = findViewById(R.id.description_of_counter);
        createButton = findViewById(R.id.add_new_counter);
        cancelButton = findViewById(R.id.cancel_new_counter);
        cancelButton.setOnClickListener(listener);
        createButton.setOnClickListener(listener);
        bannerAdView = findViewById(R.id.ad_view_banner_in_counters_creating_activity);
        AdRequest adRequest = new AdRequest.Builder().build();
        bannerAdView.loadAd(adRequest);
        if (getIntent().getExtras() != null) {
            nameTextView.setText(getIntent().getStringExtra("CounterName"));
            descriptionTextView.setText(getIntent().getStringExtra("CounterDescription"));
            createButton.setText(R.string.APPLYstring);
        }
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_CANCELED);
        finish();
        super.onBackPressed();
    }
}