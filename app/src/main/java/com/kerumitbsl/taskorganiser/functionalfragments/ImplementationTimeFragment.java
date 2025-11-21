package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalclasses.RemainTimeCounter;
import com.kerumitbsl.taskorganiser.interfaces.ImplementationTimeListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class ImplementationTimeFragment extends Fragment {
    RemainTimeCounter counter;
    TextView date, time, dayShow, monthShow, yearShow, timeShow;
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd . MM . yyyy"), timeFormat = new SimpleDateFormat("HH : mm");
    public long dateInMillis;
    ImageButton deleteButton;
    ImplementationTimeListener listener;
    public FrameLayout mainLayout, timeContainer;
    View.OnClickListener onClickListener;
    View.OnTouchListener onTouchListener;
    Calendar plannedTime = Calendar.getInstance();
    View v;
    ConstraintLayout viewInterface;

    @Override
    public void onAttach(@NonNull Context context) {
        listener = (ImplementationTimeListener) getActivity();
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_implementation_time, container, false);
        Initialization();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    private void Initialization() {
        date = v.findViewById(R.id.date_text_view_in_implementation_time_fragment);
        time = v.findViewById(R.id.time_text_view_in_implementation_time_fragment);
        deleteButton = v.findViewById(R.id.delete_button_in_implementation_time_fragment);
        timeContainer = v.findViewById(R.id.timer_layout_in_implementation_time_fragment);
        viewInterface = v.findViewById(R.id.date_layout_in_implementation_time_fragment);
        mainLayout = v.findViewById(R.id.implementation_time_fragment_main_layout);
        timeShow = v.findViewById(R.id.timer_text_view_in_implementation_time_fragment);
        yearShow = v.findViewById(R.id.years_text_view_in_new_implementation_time_fragment);
        monthShow = v.findViewById(R.id.months_text_view_in_new_implementation_time_fragment);
        dayShow = v.findViewById(R.id.days_text_view_in_new_implementation_time_fragment);
        onClickListener = v -> AnimsAndConsts.implementationTimeDisappear(mainLayout, listener, getContext(), ImplementationTimeFragment.this);
        onTouchListener = (v, event) -> {
            if (event.getAction() == 0) {
                if (counter != null) {
                    counter.cancel();
                }
                counter = new RemainTimeCounter(dateInMillis, getActivity(), timeShow, dayShow, monthShow, yearShow, true);
                AnimsAndConsts.showImplementationTime(timeContainer, getContext());
                AnimsAndConsts.hideImplementationTime(viewInterface, getContext());
                v.performClick();
            } else if (event.getAction() == 1) {
                if (counter != null) {
                    counter.cancel();
                }
                AnimsAndConsts.hideImplementationTime(timeContainer, getContext());
                AnimsAndConsts.showImplementationTime(viewInterface, getContext());
                v.performClick();
            }
            return false;
        };
    }

    private void Valuation() {
        plannedTime.setTimeInMillis(dateInMillis);
        date.setText(dateFormat.format(plannedTime.getTime()));
        time.setText(timeFormat.format(plannedTime.getTime()));
        viewInterface.setOnTouchListener(onTouchListener);
        deleteButton.setOnClickListener(onClickListener);
    }
}