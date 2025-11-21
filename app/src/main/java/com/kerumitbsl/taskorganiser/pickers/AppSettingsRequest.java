package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;

import io.realm.Realm;

public class AppSettingsRequest extends AppCompatActivity {
    CheckBox checkBox;
    Button openButton, cancelButton;
    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()){
                case R.id.open_settings:
                    if (checkBox.isChecked()){
                        Realm.getDefaultInstance().executeTransaction(realm -> realm.where(OrganiserApplicationData.class).findFirst().grantedRequests.add("ApplicationSettings"));
                    }
                    String packageName = "com.kerumitbsl.taskorganiser";
                    Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + packageName));
                    startActivity(intent);
                    finish();
                    break;
                case R.id.cancel_open_settings:
                    if (checkBox.isChecked()){
                        Realm.getDefaultInstance().executeTransaction(realm -> realm.where(OrganiserApplicationData.class).findFirst().grantedRequests.add("ApplicationSettings"));
                    }
                    finish();
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_settings_request);
        cancelButton = findViewById(R.id.cancel_open_settings);
        checkBox = findViewById(R.id.do_not_show_again_checkbox_in_request_app_settings);
        openButton = findViewById(R.id.open_settings);
        cancelButton.setOnClickListener(onClickListener);
        openButton.setOnClickListener(onClickListener);
    }
}