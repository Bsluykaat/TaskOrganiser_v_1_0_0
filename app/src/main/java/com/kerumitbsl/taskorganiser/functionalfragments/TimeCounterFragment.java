package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.TimeCounterDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalclasses.RemainTimeCounter;
import com.kerumitbsl.taskorganiser.interfaces.TimeCounterListener;
import com.kerumitbsl.taskorganiser.pickers.StringValuePicker;

import java.util.Calendar;
import java.util.TimeZone;

import io.realm.Realm;

import static android.app.Activity.RESULT_OK;

public class TimeCounterFragment extends Fragment {
    ConstraintLayout controlPanel;
    TextView daysTV, hoursTV, minutesTV, secondsTV, nameTV, summaryDaysTV, summaryHoursTV,
            summaryMinutesTV, summarySecondsTV;
    Button decreaseOneDay, decreaseOneHour, decreaseOneMin, decreaseOneSec, decreaseTenHours,
            decreaseTenMin, decreaseTenSec, increaseOneDay, increaseOneHour,
            increaseOneMin, increaseOneSec, increaseTenHours, increaseTenMin, increaseTenSec;
    public boolean deleted = false, pauseOrContinue;
    private boolean expandOrCollapse = true;
    ImageButton expandCollapseButton, pauseButton, deleteButton;
    public FrameLayout mainLayout;
    View.OnClickListener onClickListener;
    Animation rotateAnim, rotateBackAnim;
    RemainTimeCounter timeCounter;
    public TimeCounterDataContainer timeCounterDataContainer;
    TimeCounterListener timeCounterListener;
    View v;
    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> changeNameRequest = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                Realm.getDefaultInstance().beginTransaction();
                timeCounterDataContainer.nameOfCounter = result.getData().getStringExtra("newStringValue");
                Realm.getDefaultInstance().commitTransaction();
                nameTV.setText(timeCounterDataContainer.nameOfCounter);
            }
        }
    });

    @Override
    public void onAttach(@NonNull Context context) {
        if (!deleted) {
            timeCounterListener = (TimeCounterListener) getParentFragment();
        }
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_time_counter, container, false);
        Initialisation();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    void Initialisation() {
        controlPanel = v.findViewById(R.id.control_panel_in_time_counter);
        expandCollapseButton = v.findViewById(R.id.expand_button_in_time_counter);
        mainLayout = v.findViewById(R.id.time_counter_main_layout);
        rotateAnim = AnimationUtils.loadAnimation(getContext(), R.anim.rotating);
        rotateBackAnim = AnimationUtils.loadAnimation(getContext(), R.anim.rotating_back);
        decreaseOneDay = v.findViewById(R.id.button_decrease_by_1_day);
        decreaseOneHour = v.findViewById(R.id.button_decrease_by_1_hour);
        decreaseOneMin = v.findViewById(R.id.button_decrease_by_1_minute);
        decreaseOneSec = v.findViewById(R.id.button_decrease_by_1_second);
        decreaseTenSec = v.findViewById(R.id.button_decrease_by_10_seconds);
        decreaseTenMin = v.findViewById(R.id.button_decrease_by_10_minutes);
        decreaseTenHours = v.findViewById(R.id.button_decrease_by_10_hours);
        increaseOneDay = v.findViewById(R.id.button_increase_by_1_day);
        increaseOneSec = v.findViewById(R.id.button_increase_by_1_second);
        increaseOneMin = v.findViewById(R.id.button_increase_by_1_minute);
        increaseOneHour = v.findViewById(R.id.button_increase_by_1_hour);
        increaseTenSec = v.findViewById(R.id.button_increase_by_10_seconds);
        increaseTenMin = v.findViewById(R.id.button_increase_by_10_minutes);
        increaseTenHours = v.findViewById(R.id.button_increase_by_10_hours);
        deleteButton = v.findViewById(R.id.button_delete_in_time_counter);
        pauseButton = v.findViewById(R.id.button_pause_or_continue_in_time_counter);
        daysTV = v.findViewById(R.id.days_text_view_in_time_counter);
        hoursTV = v.findViewById(R.id.hours_text_view_in_time_counter);
        minutesTV = v.findViewById(R.id.minutes_text_view_in_time_counter);
        secondsTV = v.findViewById(R.id.seconds_text_view_in_time_counter);
        nameTV = v.findViewById(R.id.name_text_view_in_time_counter);
        summaryDaysTV = v.findViewById(R.id.summary_days_text_view_in_time_counter);
        summaryHoursTV = v.findViewById(R.id.summary_hours_text_view_in_time_counter);
        summaryMinutesTV = v.findViewById(R.id.summary_minutes_text_view_in_time_counter);
        summarySecondsTV = v.findViewById(R.id.summary_seconds_text_view_in_time_counter);
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.name_text_view_in_time_counter:
                    Intent intent = new Intent(getContext(), StringValuePicker.class);
                    intent.putExtra("previousStringValue", nameTV.getText().toString());
                    changeNameRequest.launch(intent);
                    break;
                case R.id.expand_button_in_time_counter:
                    if (expandOrCollapse) {
                        AnimsAndConsts.expand(controlPanel);
                        expandCollapseButton.startAnimation(rotateAnim);
                    } else {
                        AnimsAndConsts.collapse(controlPanel);
                        expandCollapseButton.startAnimation(rotateBackAnim);
                    }
                    expandOrCollapse = !expandOrCollapse;
                    break;
                case R.id.button_pause_or_continue_in_time_counter:
                    if (pauseOrContinue) {
                        pauseCounter();
                    } else {
                        continueCounter();
                    }
                    break;
                case R.id.button_increase_by_10_seconds:
                    checkForCurrentTime();
                    applyTimeChanges(10000);
                    break;
                case R.id.button_increase_by_10_minutes:
                    checkForCurrentTime();
                    applyTimeChanges(600000);
                    break;
                case R.id.button_increase_by_10_hours:
                    checkForCurrentTime();
                    applyTimeChanges(36000000);
                    break;
                case R.id.button_increase_by_1_second:
                    checkForCurrentTime();
                    applyTimeChanges(1010);
                    break;
                case R.id.button_increase_by_1_minute:
                    checkForCurrentTime();
                    applyTimeChanges(60000);
                    break;
                case R.id.button_increase_by_1_hour:
                    checkForCurrentTime();
                    applyTimeChanges(3600000);
                    break;
                case R.id.button_increase_by_1_day:
                    checkForCurrentTime();
                    applyTimeChanges(86400000);
                    break;
                case R.id.button_delete_in_time_counter:
                    AnimsAndConsts.timeCounterDisappear(mainLayout, timeCounterListener, getActivity(), TimeCounterFragment.this);
                    break;
                case R.id.button_decrease_by_10_seconds:
                    applyTimeChanges(-10000);
                    break;
                case R.id.button_decrease_by_10_minutes:
                    applyTimeChanges(-600000);
                    break;
                case R.id.button_decrease_by_10_hours:
                    applyTimeChanges(-36000000);
                    break;
                case R.id.button_decrease_by_1_second:
                    applyTimeChanges(-1000);
                    break;
                case R.id.button_decrease_by_1_minute:
                    applyTimeChanges(-60000);
                    break;
                case R.id.button_decrease_by_1_hour:
                    applyTimeChanges(-3600000);
                    break;
                case R.id.button_decrease_by_1_day:
                    applyTimeChanges(-86400000);
                    break;
            }
        };
    }

    void Valuation() {
        if (!deleted) {
            expandCollapseButton.setOnClickListener(onClickListener);
            deleteButton.setOnClickListener(onClickListener);
            pauseButton.setOnClickListener(onClickListener);
            decreaseOneDay.setOnClickListener(onClickListener);
            decreaseOneHour.setOnClickListener(onClickListener);
            decreaseOneMin.setOnClickListener(onClickListener);
            decreaseOneSec.setOnClickListener(onClickListener);
            decreaseTenSec.setOnClickListener(onClickListener);
            decreaseTenMin.setOnClickListener(onClickListener);
            decreaseTenHours.setOnClickListener(onClickListener);
            increaseOneDay.setOnClickListener(onClickListener);
            increaseOneSec.setOnClickListener(onClickListener);
            increaseOneMin.setOnClickListener(onClickListener);
            increaseOneHour.setOnClickListener(onClickListener);
            increaseTenSec.setOnClickListener(onClickListener);
            increaseTenMin.setOnClickListener(onClickListener);
            increaseTenHours.setOnClickListener(onClickListener);
            nameTV.setOnClickListener(onClickListener);
        } else {
            expandCollapseButton.setVisibility(View.GONE);
        }
        nameTV.setText(timeCounterDataContainer.nameOfCounter);
        checkForCurrentTime();
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.setTimeInMillis(timeCounterDataContainer.summaryTime);
        calendar.setTimeZone(TimeZone.getTimeZone(AnimsAndConsts.DEFAULT_TIMEZONE_UNIVERSAL));
        summaryDaysTV.setText(String.valueOf((-1 + calendar.get(Calendar.DAY_OF_MONTH))));
        summaryHoursTV.setText(String.valueOf(calendar.get(Calendar.HOUR_OF_DAY)));
        summaryMinutesTV.setText(String.valueOf(calendar.get(Calendar.MINUTE)));
        summarySecondsTV.setText(String.valueOf(calendar.get(Calendar.SECOND)));
        if (deleted) {
            if (timeCounterDataContainer.remainTime > 0) {
                Calendar calendar2 = Calendar.getInstance();
                calendar2.clear();
                calendar2.setTimeInMillis(timeCounterDataContainer.remainTime);
                calendar2.setTimeZone(TimeZone.getTimeZone((String) AnimsAndConsts.DEFAULT_TIMEZONE_UNIVERSAL));
                daysTV.setText(String.valueOf((-1 + calendar2.get(Calendar.DAY_OF_MONTH))));
                hoursTV.setText(String.valueOf(calendar2.get(Calendar.HOUR_OF_DAY)));
                minutesTV.setText(String.valueOf(calendar2.get(Calendar.MINUTE)));
                secondsTV.setText(String.valueOf(calendar2.get(Calendar.SECOND)));
            } else {
                daysTV.setText(String.valueOf(0));
                hoursTV.setText(String.valueOf(0));
                minutesTV.setText(String.valueOf(0));
                secondsTV.setText(String.valueOf(0));
            }
        } else {
            pauseOrContinue = !timeCounterDataContainer.paused;
            checkForCurrentTime();
            if (timeCounterDataContainer.paused) {
                if (timeCounterDataContainer.remainTime > 0) {
                    Calendar calendar3 = Calendar.getInstance();
                    calendar3.clear();
                    calendar3.setTimeInMillis(timeCounterDataContainer.remainTime);
                    calendar3.setTimeZone(TimeZone.getTimeZone((String) AnimsAndConsts.DEFAULT_TIMEZONE_UNIVERSAL));
                    daysTV.setText(String.valueOf((-1 + calendar3.get(Calendar.DAY_OF_MONTH))));
                    hoursTV.setText(String.valueOf(calendar3.get(Calendar.HOUR_OF_DAY)));
                    minutesTV.setText(String.valueOf(calendar3.get(Calendar.MINUTE)));
                    secondsTV.setText(String.valueOf(calendar3.get(Calendar.SECOND)));
                } else {
                    daysTV.setText(String.valueOf(0));
                    hoursTV.setText(String.valueOf(0));
                    minutesTV.setText(String.valueOf(0));
                    secondsTV.setText(String.valueOf(0));
                }
                pauseButton.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_action_continue));
            } else {
                timeCounter = new RemainTimeCounter(timeCounterDataContainer.time, getActivity(), secondsTV, minutesTV, hoursTV, daysTV, false);
                pauseButton.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_action_pause));
                Realm.getDefaultInstance().beginTransaction();
                timeCounterDataContainer.remainTime = timeCounterDataContainer.time - Calendar.getInstance().getTimeInMillis();
                Realm.getDefaultInstance().commitTransaction();
            }
        }
    }

    public void applyChanges() {
        Valuation();
    }

    void applyTimeChanges(long timeChanges) {
        try {
            timeCounter.cancel();
        } catch (NullPointerException nullPointerException) {
            nullPointerException.printStackTrace();
        }
        timeCounter = null;
        if (timeCounterDataContainer.paused) {
            Realm.getDefaultInstance().beginTransaction();
            timeCounterDataContainer.remainTime = timeChanges + timeCounterDataContainer.remainTime;
            Realm.getDefaultInstance().commitTransaction();
        } else {
            Realm.getDefaultInstance().beginTransaction();
            timeCounterDataContainer.time = timeChanges + timeCounterDataContainer.time;
            Realm.getDefaultInstance().commitTransaction();
        }
        Realm.getDefaultInstance().beginTransaction();
        timeCounterDataContainer.summaryTime = timeChanges + timeCounterDataContainer.summaryTime;
        Realm.getDefaultInstance().commitTransaction();
        applyChanges();
    }

    void checkForCurrentTime() {
        if (timeCounterDataContainer.paused) {
            if (timeCounterDataContainer.remainTime < 0) {
                Realm.getDefaultInstance().beginTransaction();
                timeCounterDataContainer.remainTime = 0;
                Realm.getDefaultInstance().commitTransaction();
            }
        } else {
            Calendar calendar = Calendar.getInstance();
            Calendar calendar2 = Calendar.getInstance();
            calendar2.setTimeInMillis(timeCounterDataContainer.time);
            if (calendar2.before(calendar)) {
                Realm.getDefaultInstance().beginTransaction();
                timeCounterDataContainer.time = Calendar.getInstance().getTimeInMillis();
                Realm.getDefaultInstance().commitTransaction();
            }
        }
        if (timeCounterDataContainer.summaryTime < 0) {
            Realm.getDefaultInstance().beginTransaction();
            timeCounterDataContainer.summaryTime = 0;
            Realm.getDefaultInstance().commitTransaction();
        }
    }

    public void pauseCounter() {
        try {
            timeCounter.cancel();
        }
        catch (NullPointerException nullPointerException) {
            nullPointerException.printStackTrace();
        }
        timeCounter = null;
        Realm.getDefaultInstance().beginTransaction();
        timeCounterDataContainer.remainTime = timeCounterDataContainer.time - Calendar.getInstance().getTimeInMillis();
        timeCounterDataContainer.paused = true;
        Realm.getDefaultInstance().commitTransaction();
        applyChanges();
        pauseButton.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_action_continue));
    }

    public void continueCounter() {
        Realm.getDefaultInstance().beginTransaction();
        timeCounterDataContainer.time = Calendar.getInstance().getTimeInMillis() + timeCounterDataContainer.remainTime;
        timeCounterDataContainer.paused = false;
        Realm.getDefaultInstance().commitTransaction();
        applyChanges();
        pauseButton.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_action_pause));
    }
}