package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Activity;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;

public class RemainTimeCounter extends Timer {
    Activity activity;
    TextView daysOrMinutesTextView;
    TextView monthsOrHoursTextView;
    boolean taskOrCounter;
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH : mm : ss");
    long timeInMillis;
    TextView timerOrSecondsTextView;
    TextView yearsOrDaysTextView;
    private TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            Calendar plannedDate = Calendar.getInstance();
            plannedDate.setTimeInMillis(timeInMillis);
            Calendar currentDate = Calendar.getInstance();
            final Calendar remainTimeCalendar = Calendar.getInstance();
            if (plannedDate.before(currentDate)) {
                activity.runOnUiThread(() -> {
                    daysOrMinutesTextView.setText(String.valueOf(0));
                    monthsOrHoursTextView.setText(String.valueOf(0));
                    yearsOrDaysTextView.setText(String.valueOf(0));
                    if (taskOrCounter) {
                        remainTimeCalendar.clear();
                        timerOrSecondsTextView.setText(timeFormat.format(remainTimeCalendar.getTime()));
                    } else {
                        timerOrSecondsTextView.setText(String.valueOf(0));
                    }
                });
            } else {
                remainTimeCalendar.clear();
                remainTimeCalendar.setTimeInMillis(plannedDate.getTimeInMillis() - currentDate.getTimeInMillis());
                remainTimeCalendar.setTimeZone(TimeZone.getTimeZone(AnimsAndConsts.DEFAULT_TIMEZONE_UNIVERSAL));
                activity.runOnUiThread(() -> {
                    if (taskOrCounter) {
                        timeFormat.setTimeZone(TimeZone.getTimeZone(AnimsAndConsts.DEFAULT_TIMEZONE_UNIVERSAL));
                        daysOrMinutesTextView.setText(String.valueOf(remainTimeCalendar.get(Calendar.DAY_OF_MONTH) - 1));
                        monthsOrHoursTextView.setText(String.valueOf(remainTimeCalendar.get(Calendar.MONTH)));
                        yearsOrDaysTextView.setText(String.valueOf(-1970 + remainTimeCalendar.get(Calendar.YEAR)));
                        timerOrSecondsTextView.setText(timeFormat.format(remainTimeCalendar.getTime()));
                    } else {
                        yearsOrDaysTextView.setText(String.valueOf(remainTimeCalendar.get(Calendar.DAY_OF_MONTH) - 1));
                        monthsOrHoursTextView.setText(String.valueOf(remainTimeCalendar.get(Calendar.HOUR_OF_DAY)));
                        daysOrMinutesTextView.setText(String.valueOf(remainTimeCalendar.get(Calendar.MINUTE)));
                        timerOrSecondsTextView.setText(String.valueOf(remainTimeCalendar.get(Calendar.SECOND)));
                    }
                });
            }
        }
    };

    public RemainTimeCounter(long timeInMillis, Activity activity, TextView timerOrSecondsTextView, TextView daysOrMinutesTextView,
                             TextView monthsOrHoursTextView,TextView yearsOrDaysTextView, boolean taskOrCounter) {
        this.activity = activity;
        this.daysOrMinutesTextView = daysOrMinutesTextView;
        this.monthsOrHoursTextView = monthsOrHoursTextView;
        this.taskOrCounter = taskOrCounter;
        this.timeInMillis = timeInMillis;
        this.timerOrSecondsTextView = timerOrSecondsTextView;
        this.yearsOrDaysTextView = yearsOrDaysTextView;
        this.schedule(timerTask, 0, 1000);
    }
}
