package com.kerumitbsl.taskorganiser;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.pickers.PrivacyPolicyActivity;

import io.realm.Realm;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        Intent intent;
        if (!(Realm.getDefaultInstance().where(OrganiserApplicationData.class).findFirst()).grantedRequests.contains("PrivacyPolicy")) {
            intent = new Intent(SplashActivity.this, PrivacyPolicyActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, MainActivity.class);
        }
        startActivity(intent);
        finish();
    }
}