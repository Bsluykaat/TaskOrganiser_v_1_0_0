package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.kerumitbsl.taskorganiser.R;

public class TimeCounterPicker extends AppCompatActivity {
    Button cancel, create;
    EditText days, hours, minutes, seconds, name;
    char[] nums = "0123456789".toCharArray();
    View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.add_button_in_time_counter_picker:
                    Intent intent = new android.content.Intent();
                    int daysCount = getOnlyNumbers(days.getText().toString(), true);
                    int hoursCount = getOnlyNumbers(hours.getText().toString(), false);
                    int minutesCount = getOnlyNumbers(minutes.getText().toString(), false);
                    int secondsCount = getOnlyNumbers(seconds.getText().toString(), false);
                    intent.putExtra("timeInMilliseconds", (long) (86400000 * daysCount + 3600000 * hoursCount + 60000 * minutesCount + secondsCount * 1000) + java.util.Calendar.getInstance().getTimeInMillis());
                    intent.putExtra("nameForTimeCounter", name.getText().toString());
                    setResult(RESULT_OK, intent);
                    finish();
                    break;
                case R.id.cancel_button_in_time_counter_picker:
                    setResult(RESULT_CANCELED);
                    finish();
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_time_counter_picker);
        name = findViewById(R.id.name_getter_in_time_counter_picker);
        days = findViewById(R.id.days_edit_text_in_timer_units);
        hours = findViewById(R.id.hours_edit_text_in_timer_units);
        minutes = findViewById(R.id.minutes_edit_text_in_timer_units);
        seconds = findViewById(R.id.seconds_edit_text_in_timer_units);
        cancel = findViewById(R.id.add_button_in_time_counter_picker);
        create = findViewById(R.id.cancel_button_in_time_counter_picker);
        cancel.setOnClickListener(listener);
        create.setOnClickListener(listener);
    }

    int getOnlyNumbers(String string, boolean isDays) {
        if (string.equals("")) {
            return 0;
        }
        int counter = 0;
        char[] input = string.toCharArray();
        char[] filteredInput = new char[input.length];
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < nums.length; j++) {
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
            if (isDays) {
                if (Long.parseLong(filteredString) > 7) {
                    return 7;
                } else {
                    return Integer.parseInt(filteredString);
                }
            } else {
                if (Long.parseLong(filteredString) >= Integer.MAX_VALUE) {
                    return Integer.MAX_VALUE;
                } else {
                    return Integer.parseInt(filteredString);
                }
            }
        } catch (Exception numberFormatException) {
            numberFormatException.printStackTrace();
            return 0;
        }
    }
}