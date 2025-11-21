package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.RemainTimeCounter;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class ImplementDatePicker extends AppCompatActivity {
    Button addButton, cancelButton;
    RemainTimeCounter counter;
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM \nyyyy");
    SimpleDateFormat timeFormat = new SimpleDateFormat("kk : mm");
    TextView dateTextView, remainDaysTextView, remainYearsTextView, remainTimeTextView, remainMonthsTextView, timeTextView;
    ImageButton editDate, editTime;
    Calendar plannedTime = Calendar.getInstance();
    View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.cancel_new_implementation_time:
                    setResult(RESULT_CANCELED);
                    if (counter != null) {
                        counter.cancel();
                        counter.purge();
                        counter = null;
                    }
                    counter = null;
                    finish();
                    break;
                case R.id.add_new_implementation_time:
                    Intent intent = new Intent();
                    intent.putExtra("date", plannedTime.getTimeInMillis());
                    setResult(RESULT_OK, intent);
                    if (counter != null) {
                        counter.cancel();
                        counter.purge();
                        counter = null;
                    }
                    finish();
                    break;
                case R.id.edit_time_in_new_implementation_time_picker:
                    Calendar timeCalendar = Calendar.getInstance();
                    TimePickerDialog timePickerDialog = new TimePickerDialog(ImplementDatePicker.this, timeListener, timeCalendar.get(Calendar.HOUR), timeCalendar.get(Calendar.MINUTE), true);
                    timePickerDialog.show();
                    break;
                case R.id.edit_date_in_new_implementation_time_picker:
                    Calendar dateCalendar = Calendar.getInstance();
                    DatePickerDialog datePickerDialog = new DatePickerDialog(ImplementDatePicker.this, dateListener, dateCalendar.get(Calendar.YEAR), dateCalendar.get(Calendar.MONTH), dateCalendar.get(Calendar.DAY_OF_MONTH));
                    datePickerDialog.show();
                    break;
            }
        }
    };
    DatePickerDialog.OnDateSetListener dateListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            Calendar currentDate = Calendar.getInstance();
            Calendar bufferPlannedDate = Calendar.getInstance();
            if (counter != null) {
                counter.cancel();
                counter.purge();
                counter = null;
            }
            bufferPlannedDate.set(Calendar.HOUR_OF_DAY, plannedTime.get(Calendar.HOUR_OF_DAY));
            bufferPlannedDate.set(Calendar.MINUTE, plannedTime.get(Calendar.MINUTE));
            bufferPlannedDate.set(Calendar.YEAR, year);
            bufferPlannedDate.set(Calendar.MONTH, month);
            bufferPlannedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            if (bufferPlannedDate.before(currentDate)) {
                Toast.makeText(ImplementDatePicker.this, R.string.IfDateIsInvalidString, Toast.LENGTH_LONG).show();
            } else {
                plannedTime.set(Calendar.YEAR, year);
                plannedTime.set(Calendar.MONTH, month);
                plannedTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                dateTextView.setText(dateFormat.format(plannedTime.getTime()));
                long timeInMillis = plannedTime.getTimeInMillis();
                counter = new RemainTimeCounter(timeInMillis, ImplementDatePicker.this, remainTimeTextView,
                        remainDaysTextView, remainMonthsTextView,
                        remainYearsTextView, true);
            }
        }
    };
    TimePickerDialog.OnTimeSetListener timeListener = new TimePickerDialog.OnTimeSetListener() {
        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            Calendar currentDate = Calendar.getInstance();
            Calendar bufferPlannedDate = Calendar.getInstance();
            if (counter != null) {
                counter.cancel();
                counter.purge();
                counter = null;
            }
            bufferPlannedDate.set(Calendar.YEAR, plannedTime.get(Calendar.YEAR));
            bufferPlannedDate.set(Calendar.MONTH, plannedTime.get(Calendar.MONTH));
            bufferPlannedDate.set(Calendar.DAY_OF_MONTH, plannedTime.get(Calendar.DAY_OF_MONTH));
            bufferPlannedDate.set(Calendar.HOUR_OF_DAY, hourOfDay);
            bufferPlannedDate.set(Calendar.MINUTE, minute);
            if (bufferPlannedDate.before(currentDate)) {
                Toast.makeText(ImplementDatePicker.this, R.string.IfTimeIsInvalidString, Toast.LENGTH_LONG).show();
            } else {
                plannedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                plannedTime.set(Calendar.MINUTE, minute);
                plannedTime.set(Calendar.SECOND, 0);
                timeTextView.setText(timeFormat.format(plannedTime.getTime()));
                long timeInMillis = plannedTime.getTimeInMillis();
                counter = new RemainTimeCounter(timeInMillis, ImplementDatePicker.this, remainTimeTextView,
                        remainDaysTextView, remainMonthsTextView,
                        remainYearsTextView, true);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_implement_date_picker);
        dateTextView = findViewById(R.id.date_text_view_in_new_implementation_time_picker);
        timeTextView = findViewById(R.id.time_text_view_in_new_implementation_time_picker);
        remainTimeTextView = findViewById(R.id.timer_text_view_in_new_implementation_time_picker);
        remainYearsTextView = findViewById(R.id.years_text_view_in_new_implementation_time_picker);
        remainMonthsTextView = findViewById(R.id.months_text_view_in_new_implementation_time_picker);
        remainDaysTextView = findViewById(R.id.days_text_view_in_new_implementation_time_picker);
        editDate = findViewById(R.id.edit_date_in_new_implementation_time_picker);
        editTime = findViewById(R.id.edit_time_in_new_implementation_time_picker);
        addButton = findViewById(R.id.add_new_implementation_time);
        cancelButton = findViewById(R.id.cancel_new_implementation_time);
        cancelButton.setOnClickListener(listener);
        addButton.setOnClickListener(listener);
        editTime.setOnClickListener(listener);
        editDate.setOnClickListener(listener);
    }
}