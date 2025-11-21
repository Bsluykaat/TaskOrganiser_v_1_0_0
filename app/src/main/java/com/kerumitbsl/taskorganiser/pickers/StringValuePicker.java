package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.kerumitbsl.taskorganiser.R;

public class StringValuePicker extends AppCompatActivity {
    Button cancelButton, createButton;
    EditText nameEditText;
    View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.cancel_button_in_string_value_picker:
                    setResult(RESULT_CANCELED);
                    finish();
                    break;
                case R.id.add_button_in_string_value_picker:
                    Intent intent = new android.content.Intent();
                    intent.putExtra("newStringValue", nameEditText.getText().toString());
                    setResult(RESULT_OK, intent);
                    finish();
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_string_value_picker);
        createButton = findViewById(R.id.add_button_in_string_value_picker);
        cancelButton = findViewById(R.id.cancel_button_in_string_value_picker);
        nameEditText = findViewById(R.id.value_getter_in_string_value_picker);
        createButton.setOnClickListener(listener);
        cancelButton.setOnClickListener(listener);
        nameEditText.setText(getIntent().getStringExtra("previousStringValue"));
    }
}