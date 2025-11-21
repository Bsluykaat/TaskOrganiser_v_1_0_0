package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.kerumitbsl.taskorganiser.R;

public class NumCounterPicker extends AppCompatActivity {
    Button cancelButton, createButton;
    View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.cancel_button_in_num_counter_picker:
                    setResult(RESULT_CANCELED);
                    finish();
                    break;
                case R.id.add_button_in_num_counter_picker:
                    Intent intent = new android.content.Intent();
                    intent.putExtra("nameForNumCounter", nameEditText.getText().toString());
                    intent.putExtra("primaryValueForNumCounter", getOnlyNumbers(numEditText.getText().toString()));
                    setResult(RESULT_OK, intent);
                    finish();
                    break;
            }
        }
    };
    EditText nameEditText, numEditText;
    char[] nums = "0123456789".toCharArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_num_counter_picker);
        createButton = findViewById(R.id.add_button_in_num_counter_picker);
        cancelButton = findViewById(R.id.cancel_button_in_num_counter_picker);
        numEditText = findViewById(R.id.primal_value_getter_in_num_counter_picker);
        nameEditText = findViewById(R.id.name_getter_in_num_counter_picker);
        createButton.setOnClickListener(listener);
        cancelButton.setOnClickListener(listener);
    }

    int getOnlyNumbers(String string) {
        if (string.equals("")) {
            return 0;
        }
        int counter = 0;
        char[] input = string.toCharArray();
        char[] filteredInput = new char[input.length];
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < nums.length; ++j) {
                if (input[i] == nums[j]) {
                    filteredInput[counter] = input[i];
                    counter++;
                }
            }
        }
        char[] filteredInputAdvanced = new char[counter];
        for (int i = 0; i < filteredInputAdvanced.length; i++) {
            filteredInputAdvanced[i] = filteredInput[i];
        }
        String filteredString = String.valueOf(filteredInputAdvanced);
        try {
            if (Long.parseLong(filteredString) >= Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            } else {
                return Integer.parseInt(filteredString);
            }
        } catch (Exception numberFormatException) {
            numberFormatException.printStackTrace();
            return 0;
        }
    }
}