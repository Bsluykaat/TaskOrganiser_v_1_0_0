package com.kerumitbsl.taskorganiser.mainfragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.animation.Transformation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.CounterFragmentDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.NumCounterDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.TimeCounterDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalclasses.DelayedTimeAndNumCounterDeletion;
import com.kerumitbsl.taskorganiser.functionalfragments.NumCounterFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.TimeCounterFragment;
import com.kerumitbsl.taskorganiser.interfaces.CounterListener;
import com.kerumitbsl.taskorganiser.interfaces.NumCounterListener;
import com.kerumitbsl.taskorganiser.interfaces.TasksAndCountersReestablisher;
import com.kerumitbsl.taskorganiser.interfaces.TimeCounterListener;
import com.kerumitbsl.taskorganiser.pickers.FullDeleteRequest;
import com.kerumitbsl.taskorganiser.pickers.NumCounterPicker;
import com.kerumitbsl.taskorganiser.pickers.TimeCounterPicker;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import static android.app.Activity.RESULT_OK;

public class CounterFragment extends Fragment implements TimeCounterListener, NumCounterListener {
    FrameLayout addNewNumCounterButton, addNewTimeCounterButton;
    RelativeLayout containerOfNumButton, containerOfTimeButton;
    public CounterFragmentDataContainer dataContainer;
    ImageButton deleteButton, doneButton, editButton, fullDeleteButton, reestablishButton, undoneButton;
    public boolean deleted = false;
    TextView descriptionTextView, nameTextView;
    public Timer execute, refresher;
    public FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    CounterListener listener;
    FrameLayout mainLayout;
    View.OnClickListener onClickListener;
    TasksAndCountersReestablisher reestablisher;
    Snackbar snackbar;
    View v;
    Fragment variableFragment;
    @ColorInt int colorSecondary;
    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> createNumCounter = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                NumCounterFragment numCounterFragment = new NumCounterFragment();
                dataContainer.getRealm().beginTransaction();
                NumCounterDataContainer numCounterDataContainer = new NumCounterDataContainer();
                numCounterDataContainer.count = result.getData().getIntExtra("primaryValueForNumCounter", 0);
                numCounterDataContainer.nameOfCounter = result.getData().getStringExtra("nameForNumCounter");
                dataContainer.nums.add(numCounterDataContainer);
                numCounterFragment.numCounterDataContainer = numCounterDataContainer;
                dataContainer.getRealm().commitTransaction();
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfNumCounters, numCounterFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
    }), createTimeCounter = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                TimeCounterFragment timeCounterFragment = new TimeCounterFragment();
                dataContainer.getRealm().beginTransaction();
                TimeCounterDataContainer timeCounterDataContainer = new TimeCounterDataContainer();
                if (result.getData().getLongExtra("timeInMilliseconds", 0) > 604800000 + Calendar.getInstance().getTimeInMillis()) {
                    timeCounterDataContainer.time = 604801000 + Calendar.getInstance().getTimeInMillis();
                    timeCounterDataContainer.summaryTime = 604801000;
                } else {
                    timeCounterDataContainer.time = 1000 + result.getData().getLongExtra("timeInMilliseconds", 0);
                    timeCounterDataContainer.summaryTime = 1000 + (result.getData().getLongExtra("timeInMilliseconds", 0) - Calendar.getInstance().getTimeInMillis());
                }
                timeCounterDataContainer.paused = false;
                timeCounterDataContainer.nameOfCounter = result.getData().getStringExtra("nameForTimeCounter");
                dataContainer.dates.add(timeCounterDataContainer);
                timeCounterFragment.timeCounterDataContainer = timeCounterDataContainer;
                dataContainer.getRealm().commitTransaction();
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfTimeCounters, timeCounterFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
                /*if (snackbar != null && fragmentManager.getFragments().size() >= 4) {
                    snackbar.dismiss();
                }
                if (execute != null) {
                    checkForCountOfTimeCounters(4, true);
                } else {
                    checkForCountOfTimeCounters(3, true);
                }*/
            }
        }
    }), fullDeleteRequest = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if(result.getResultCode() == RESULT_OK) {
                disappear(mainLayout, R.id.button_full_delete_counter);
            }
        }
    });

    @Override
    public void onAttach(@NonNull Context context) {
        if (deleted) {
            reestablisher = (TasksAndCountersReestablisher) getParentFragment();
        } else {
            listener = (CounterListener) getParentFragment();
        }
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_counter, container, false);
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        colorSecondary = AnimsAndConsts.resolveColorAttr(getContext(), R.attr.colorSecondary);
        return v;
    }

    void Initialization() {
        mainLayout = v.findViewById(R.id.counter_fragment_main_layout);
        addNewNumCounterButton = v.findViewById(R.id.clickable_to_add_new_num_counter);
        addNewTimeCounterButton = v.findViewById(R.id.clickable_to_add_new_time_counter);
        nameTextView = v.findViewById(R.id.counter_name);
        descriptionTextView = v.findViewById(R.id.counter_description);
        doneButton = v.findViewById(R.id.button_done_counter);
        undoneButton = v.findViewById(R.id.button_undone_counter);
        deleteButton = v.findViewById(R.id.button_delete_counter);
        editButton = v.findViewById(R.id.button_edit_counter);
        fullDeleteButton = v.findViewById(R.id.button_full_delete_counter);
        reestablishButton = v.findViewById(R.id.button_reestablish_counter);
        containerOfTimeButton = v.findViewById(R.id.button_to_add_new_time_counter);
        containerOfNumButton = v.findViewById(R.id.button_to_add_new_num_counter);
        fragmentManager = getChildFragmentManager();
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.button_done_counter:
                    List listOfFragments = fragmentManager.getFragments();
                    ArrayList timeFragments = new ArrayList<TimeCounterFragment>();
                    for (int i = 0; i < listOfFragments.size(); i++) {
                        if (listOfFragments.get(i).getClass() == TimeCounterFragment.class) {
                            timeFragments.add(listOfFragments.get(i));
                        }
                    }
                    for (int i = 0; i < timeFragments.size(); i++) {
                        if (((TimeCounterFragment) timeFragments.get(i)).pauseOrContinue) {
                            ((TimeCounterFragment) timeFragments.get(i)).pauseCounter();
                        }
                    }
                    disappear(mainLayout, v.getId());
                    break;
                case R.id.button_reestablish_counter:
                    disappear(mainLayout, v.getId());
                    break;
                case R.id.button_full_delete_counter:
                    Intent intent = new Intent(getContext(), FullDeleteRequest.class);
                    fullDeleteRequest.launch(intent);
                    break;
                case R.id.button_edit_counter:
                    listener.onCounterEdit(CounterFragment.this);
                    break;
                case R.id.button_undone_counter:
                    int b;
                    List listOfCounters = fragmentManager.getFragments();
                    ArrayList timeCounters = new ArrayList<TimeCounterFragment>();
                    for (int i = 0; i < listOfCounters.size(); i++) {
                        if (listOfCounters.get(i).getClass() == TimeCounterFragment.class) {
                            timeCounters.add(listOfCounters.get(i));
                        }
                    }
                    for (int i = 0; i < timeCounters.size(); i++) {
                        if (((TimeCounterFragment) timeCounters.get(i)).pauseOrContinue) {
                            ((TimeCounterFragment) timeCounters.get(i)).pauseCounter();
                        }
                    }
                    disappear(mainLayout, v.getId());
                    break;
                case R.id.button_delete_counter:
                    int a, c;
                    List fragments = fragmentManager.getFragments();
                    ArrayList time = new ArrayList<TimeCounterFragment>();
                    for (int i = 0; i < fragments.size(); i++) {
                        if (fragments.get(i).getClass() == TimeCounterFragment.class) {
                            time.add(fragments.get(i));
                        }
                    }
                    for (int i = 0; i < time.size(); i++) {
                        if (((TimeCounterFragment) time.get(i)).pauseOrContinue) {
                            ((TimeCounterFragment) time.get(i)).pauseCounter();
                        }
                    }
                    disappear(mainLayout, v.getId());
                    break;
                case R.id.clickable_to_add_new_time_counter: {
                    Intent timeCounterintent = new Intent(getContext(), TimeCounterPicker.class);
                    createTimeCounter.launch(timeCounterintent);
                    break;
                }
                case R.id.clickable_to_add_new_num_counter:
                    Intent numCounterintent = new Intent(getContext(), NumCounterPicker.class);
                    createNumCounter.launch(numCounterintent);
                    break;
            }
        };
    }

    void Valuation() {
        List list = fragmentManager.getFragments();
        fragmentTransaction = fragmentManager.beginTransaction();
        for (int i = 0; i < list.size(); i++) {
            Fragment fragment = (Fragment) list.get(i);
            fragmentTransaction.remove(fragment);
        }
        try {
            fragmentTransaction.commitAllowingStateLoss();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        nameTextView.setText(dataContainer.name);
        descriptionTextView.setText(dataContainer.description);
        if (!deleted) {
            doneButton.setOnClickListener(onClickListener);
            undoneButton.setOnClickListener(onClickListener);
            deleteButton.setOnClickListener(onClickListener);
            editButton.setOnClickListener(onClickListener);
            addNewNumCounterButton.setOnClickListener(onClickListener);
            addNewTimeCounterButton.setOnClickListener(onClickListener);
            fullDeleteButton.setVisibility(View.GONE);
            reestablishButton.setVisibility(View.GONE);
        } else {
            doneButton.setVisibility(View.GONE);
            undoneButton.setVisibility(View.GONE);
            deleteButton.setVisibility(View.GONE);
            editButton.setVisibility(View.GONE);
            containerOfNumButton.setVisibility(View.GONE);
            containerOfTimeButton.setVisibility(View.GONE);
            fullDeleteButton.setOnClickListener(onClickListener);
            reestablishButton.setOnClickListener(onClickListener);
        }
        if (dataContainer.dates.size() > 0) {
            for (int i = 0; i < dataContainer.dates.size(); i++) {
                FragmentTransaction fragmentTransaction;
                TimeCounterFragment timeCounterFragment = new TimeCounterFragment();
                timeCounterFragment.timeCounterDataContainer = dataContainer.dates.get(i);
                timeCounterFragment.deleted = deleted;
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfTimeCounters, timeCounterFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
        if (dataContainer.nums.size() > 0) {
            for (int i = 0; i < dataContainer.nums.size(); i++) {
                FragmentTransaction fragmentTransaction;
                NumCounterFragment numCounterFragment = new NumCounterFragment();
                numCounterFragment.numCounterDataContainer = (dataContainer.nums.get(i));
                numCounterFragment.deleted = deleted;
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfNumCounters, numCounterFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
        /*if (!deleted) {
            checkForCountOfTimeCounters(3, false);
        }*/
    }

    @Override
    public void onStart() {
        Initialization();
        Valuation();
        super.onStart();
    }

    void applyChanges() {
        List list = fragmentManager.getFragments();
        fragmentTransaction = fragmentManager.beginTransaction();
        for (int i = 0; i < list.size(); i++) {
            Fragment fragment = (Fragment) list.get(i);
            fragmentTransaction.remove(fragment);
        }
        fragmentTransaction.commitAllowingStateLoss();
        Valuation();
    }

    public void checkForCountOfTimeCounters(int count, boolean animate) {
        List list = fragmentManager.getFragments();
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getClass() == TimeCounterFragment.class) {
                arrayList.add(list.get(i));
            }
        }
        if (arrayList.size() >= count) {
            containerOfTimeButton.setVisibility(View.GONE);
        } else {
            containerOfTimeButton.setVisibility(View.VISIBLE);
            if (animate) {
                AnimsAndConsts.appear(containerOfTimeButton, getContext());
            }
        }
    }

    protected void disappear(View view, int id) {
        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.disappearing);
        AnimationSet animationSet = new AnimationSet(false);
        animationSet.addAnimation(animation);
        int matchParentMeasureSpec = View.MeasureSpec.makeMeasureSpec(((View) view.getParent()).getWidth(), View.MeasureSpec.EXACTLY);
        int wrapContentMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        view.measure(matchParentMeasureSpec, wrapContentMeasureSpec);
        int targetHeight = v.getMeasuredHeight();
        Animation disappearAnim = new Animation() {
            @Override
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                view.getLayoutParams().height = interpolatedTime == 1
                        ? 0
                        : targetHeight - (int) (targetHeight * interpolatedTime);
                view.requestLayout();
                super.applyTransformation(interpolatedTime, t);
            }
        };
        disappearAnim.setDuration(380);
        disappearAnim.setStartOffset(610);
        animationSet.addAnimation(disappearAnim);
        switch (id) {
            case R.id.button_undone_counter:
                listener.onCounterUnDone(CounterFragment.this);
                break;
            case R.id.button_reestablish_counter:
                reestablisher.onRestoreDataContainer(dataContainer, CounterFragment.this, mainLayout, (byte) 3);
                break;
            case R.id.button_full_delete_counter:
                reestablisher.onFullDeleteDataContainer(dataContainer, CounterFragment.this, mainLayout, (byte) 3);
                break;
            case R.id.button_done_counter:
                listener.onCounterDone(CounterFragment.this);
                break;
            case R.id.button_delete_counter:
                listener.onCounterDelete(CounterFragment.this);
                break;
        }
        animationSet.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                mainLayout.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        view.startAnimation(animationSet);
    }


    @Override
    public void onDeleteNumCounter(NumCounterFragment numCounterFragment) {
        if (execute != null) {
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            try {
                fragmentTransaction.remove(variableFragment);
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            fragmentTransaction.commit();
            List listOfCounters = fragmentManager.getFragments();
            ArrayList listOfTimeCounters = new ArrayList();
            ArrayList listOfNumCounters = new ArrayList();
            for (int i = 0; i < listOfCounters.size(); i++) {
                if (listOfCounters.get(i).getClass() == TimeCounterFragment.class) {
                    listOfTimeCounters.add(listOfCounters.get(i));
                } else if (listOfCounters.get(i).getClass() == NumCounterFragment.class) {
                    listOfNumCounters.add(listOfCounters.get(i));
                }
            }
            dataContainer.getRealm().beginTransaction();
            dataContainer.dates.clear();
            for (int i = 0; i < listOfTimeCounters.size(); i++) {
                dataContainer.dates.add(((TimeCounterFragment) listOfTimeCounters.get(i)).timeCounterDataContainer);
            }
            this.dataContainer.nums.clear();
            for (int i = 0; i < listOfNumCounters.size(); i++) {
                dataContainer.nums.add(((NumCounterFragment) listOfNumCounters.get(i)).numCounterDataContainer);
            }
            try {
                dataContainer.getRealm().commitTransaction();
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            variableFragment = null;
        }
        execute = new Timer();
        variableFragment = numCounterFragment;
        DelayedTimeAndNumCounterDeletion delayedTimeAndNumCounterDeletion = new DelayedTimeAndNumCounterDeletion(getActivity(),
                dataContainer, numCounterFragment, fragmentManager, fragmentTransaction, CounterFragment.this);
        execute.schedule(delayedTimeAndNumCounterDeletion, 5000);
        snackbar = Snackbar.make(numCounterFragment.mainLayout, R.string.NumCounterDeletedString, 5000).setAction(R.string.CANCELstring, v -> {
            Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            variableFragment = null;
            execute = null;
            numCounterFragment.mainLayout.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(numCounterFragment.mainLayout, getContext());
            //checkForCountOfTimeCounters(3, false);
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        TimerTask refresherTask = new TimerTask() {
            @Override
            public void run() {
                if (execute != null) {
                    execute.cancel();
                    execute.purge();
                }
                execute = null;
            }
        };
        if (refresher != null){
            refresher.cancel();
            refresher.purge();
        }
        refresher = null;
        refresher = new Timer();
        refresher.schedule(refresherTask, 5000);
    }

    @Override
    public void onDeleteTimeCounter(TimeCounterFragment timeCounterFragment) {
        if (execute != null) {
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            try {
                fragmentTransaction.remove(variableFragment);
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            fragmentTransaction.commit();
            List listOfCounters = fragmentManager.getFragments();
            ArrayList listOfTimeCounters = new ArrayList();
            ArrayList listOfNumCounters = new ArrayList();
            for (int i = 0; i < listOfCounters.size(); i++) {
                if (listOfCounters.get(i).getClass() == TimeCounterFragment.class) {
                    listOfTimeCounters.add(listOfCounters.get(i));
                } else if (listOfCounters.get(i).getClass() == NumCounterFragment.class) {
                    listOfNumCounters.add(listOfCounters.get(i));
                }
            }
            dataContainer.getRealm().beginTransaction();
            dataContainer.dates.clear();
            for (int i = 0; i < listOfTimeCounters.size(); i++) {
                dataContainer.dates.add(((TimeCounterFragment) listOfTimeCounters.get(i)).timeCounterDataContainer);
            }
            this.dataContainer.nums.clear();
            for (int i = 0; i < listOfNumCounters.size(); i++) {
                dataContainer.nums.add(((NumCounterFragment) listOfNumCounters.get(i)).numCounterDataContainer);
            }
            try {
                dataContainer.getRealm().commitTransaction();
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            variableFragment = null;
        }
        execute = new Timer();
        variableFragment = timeCounterFragment;
        DelayedTimeAndNumCounterDeletion delayedTimeAndNumCounterDeletion = new DelayedTimeAndNumCounterDeletion(getActivity(),
                this.dataContainer, timeCounterFragment, fragmentManager, fragmentTransaction, CounterFragment.this);
        execute.schedule(delayedTimeAndNumCounterDeletion, 5000);
        snackbar = Snackbar.make(timeCounterFragment.mainLayout, R.string.TimeCounterDeletedString, 5000).setAction(R.string.CANCELstring, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
                try {
                    execute.cancel();
                    execute.purge();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                variableFragment = null;
                execute = null;
                timeCounterFragment.mainLayout.setVisibility(View.VISIBLE);
                AnimsAndConsts.appear(timeCounterFragment.mainLayout, getContext());
                //checkForCountOfTimeCounters(3, false);
            }
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        //checkForCountOfTimeCounters(1 + fragmentManager.getFragments().size(), containerOfTimeButton.getVisibility() != View.VISIBLE);
        TimerTask refresherTask = new TimerTask() {
            @Override
            public void run() {
                if (execute != null) {
                    execute.cancel();
                    execute.purge();
                }
                execute = null;
            }
        };
        if (refresher != null){
            refresher.cancel();
            refresher.purge();
        }
        refresher = null;
        refresher = new Timer();
        refresher.schedule(refresherTask, 5000);
    }

    @Override
    public void onStop() {
        try {
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitNowAllowingStateLoss();
        } catch (Exception nullPointerException) {
            nullPointerException.printStackTrace();
        }
        List listOfCounters = fragmentManager.getFragments();
        ArrayList listOfTimeCounters = new ArrayList();
        ArrayList listOfNumCounters = new ArrayList();
        for (int i = 0; i < listOfCounters.size(); i++) {
            if (listOfCounters.get(i).getClass() == TimeCounterFragment.class) {
                listOfTimeCounters.add(listOfCounters.get(i));
            } else if (listOfCounters.get(i).getClass() == NumCounterFragment.class) {
                listOfNumCounters.add(listOfCounters.get(i));
            }
        }
        try {
            dataContainer.getRealm().beginTransaction();
            dataContainer.dates.clear();
            for (int i = 0; i < listOfTimeCounters.size(); i++) {
                dataContainer.dates.add(((TimeCounterFragment) listOfTimeCounters.get(i)).timeCounterDataContainer);
            }
            this.dataContainer.nums.clear();
            for (int i = 0; i < listOfNumCounters.size(); i++) {
                dataContainer.nums.add(((NumCounterFragment) listOfNumCounters.get(i)).numCounterDataContainer);
            }
            dataContainer.getRealm().commitTransaction();
        } catch (IllegalStateException illegalStateException) {
            illegalStateException.printStackTrace();
        }
        if (execute != null) {
            execute.cancel();
            execute.purge();
        }
        execute = null;
        variableFragment = null;
        super.onStop();
    }
}