package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.kerumitbsl.taskorganiser.R;

public class FullDeleteRequest extends AppCompatActivity {
    Button approveButton;
    Button cancelButton;
    View.OnClickListener onClickListener = v -> {
        switch (v.getId()){
            case R.id.approve_button_in_full_delete_request:
                setResult(RESULT_OK);
                finish();
                break;
            case R.id.cancel_button_in_full_delete_request:
                setResult(RESULT_CANCELED);
                finish();
                break;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_delete_request);
        cancelButton = findViewById(R.id.cancel_button_in_full_delete_request);
        approveButton = findViewById(R.id.approve_button_in_full_delete_request);
        cancelButton.setOnClickListener(onClickListener);
        approveButton.setOnClickListener(onClickListener);
    }
}