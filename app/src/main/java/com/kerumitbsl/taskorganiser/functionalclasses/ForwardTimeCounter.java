package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Activity;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class ForwardTimeCounter {
    final Thread thread = new Thread(new Runnable() {
        @Override
        public void run() {
            while (work) {
                if (doCount) {
                    time += 10;
                    calendar.setTimeInMillis(time);
                    activity.runOnUiThread(() -> textView.setText(simpleDateFormat.format(calendar.getTime())));
                }

                try {
                    synchronized (thread) {
                        thread.wait(10);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    });
    Activity activity;
    int textViewId;
    long time = -10;
    TextView textView;
    Calendar calendar = Calendar.getInstance();
    boolean work, doCount;
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("mm : ss");

    public ForwardTimeCounter(Activity activity, int textViewId) {
        this.activity = activity;
        this.textViewId = textViewId;
    }

    public void startCounting() {
        calendar.clear();
        textView = activity.findViewById(textViewId);
        work = true;
        doCount = true;
        thread.start();
    }

    public void pauseCounting() {
        doCount = false;
    }

    public void continueCounting() {
        doCount = true;
    }

    public long releaseCounter() {
        work = false;
        return time;
    }
}
