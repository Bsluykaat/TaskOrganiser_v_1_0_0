package com.kerumitbsl.taskorganiser.mainfragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.animation.Transformation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.view.menu.MenuPopupHelper;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.databinding.FragmentSimpleTaskBinding;
import com.kerumitbsl.taskorganiser.datacontainers.SimpleTaskFragmentDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalclasses.RemainTimeCounter;
import com.kerumitbsl.taskorganiser.functionalfragments.PhoneNumberFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.PhotoFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.SoundFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.SubtaskFragment;
import com.kerumitbsl.taskorganiser.interfaces.SimpleTaskListener;
import com.kerumitbsl.taskorganiser.interfaces.TasksAndCountersReestablisher;
import com.kerumitbsl.taskorganiser.pickers.FullDeleteRequest;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SimpleTaskFragment extends Fragment {
    private Animation appearAnim, rotateBackAnim, rotateAnim;
    RemainTimeCounter counter;
    public SimpleTaskFragmentDataContainer dataContainer;
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy, kk : mm"), counterFormat = new SimpleDateFormat("mm : ss : SS");
    TextView dayShow, descriptionName, extraDescriptionName, yearShow, taskName, timeShow, otherDatesView, plannedDateTextView, monthShow, playerCounterTextView;
    public boolean deleted = false;
    public LinearLayout descriptionLayout;
    private ImageButton expandCollapseButton, toolButton, showTimeButton, pauseOrContinuePlayingButton;
    private boolean expandOrCollapse = true;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    FragmentSimpleTaskBinding preLoader;
    SimpleTaskListener listener;
    public FrameLayout mainLayout, timerLayout;
    View.OnClickListener onClickListener;
    View.OnTouchListener onTouchListener;
    public Activity parentActivity;
    TasksAndCountersReestablisher reestablisher;
    View v;
    ConstraintLayout nameLayout, playerLayout;
    MediaPlayer mediaPlayer;
    SeekBar seekBar;
    String stringPath;
    boolean wasPlaying;
    int progressPerPosition;
    MediaPlayer.OnCompletionListener onCompletionListener;
    SeekBar.OnSeekBarChangeListener onSeekBarChangeListener;
    View.OnTouchListener seekBarOnTouchListener;
    Timer timer;

    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> fullDeleteRequest = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == Activity.RESULT_OK) {
                disappear(mainLayout, R.id.full_delete_item_in_context_menu);
            }
        }
    });

    @Override
    public void onAttach(@NonNull Context context) {
        if (!deleted) {
            listener = (SimpleTaskListener) getParentFragment();
        } else {
            reestablisher = (TasksAndCountersReestablisher) getParentFragment();
        }
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        preLoader = FragmentSimpleTaskBinding.inflate(inflater, container, false);
        v = preLoader.getRoot();
        Initialization();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    @SuppressLint("RestrictedApi")
    private void Initialization() {
        expandCollapseButton = v.findViewById(R.id.expand_or_collapse_button_in_simple_task);
        toolButton = v.findViewById(R.id.tools_in_simple_task);
        showTimeButton = v.findViewById(R.id.show_time_button_in_simple_task);
        rotateAnim = AnimationUtils.loadAnimation(getContext(), R.anim.rotating);
        rotateBackAnim = AnimationUtils.loadAnimation(getContext(), R.anim.rotating_back);
        appearAnim = AnimationUtils.loadAnimation(getContext(), R.anim.appearing);
        taskName = v.findViewById(R.id.name_text_view_in_simple_task);
        descriptionName = v.findViewById(R.id.description_text_view_in_simple_task);
        timeShow = v.findViewById(R.id.time_text_view_in_timer_layout);
        yearShow = v.findViewById(R.id.years_text_view_in_timer_layout);
        monthShow = v.findViewById(R.id.months_text_view_in_timer_layout);
        dayShow = v.findViewById(R.id.days_text_view_in_timer_layout);
        mainLayout = v.findViewById(R.id.simple_task_main_layout);
        plannedDateTextView = v.findViewById(R.id.planned_date_text_view_in_simple_task);
        descriptionLayout = v.findViewById(R.id.description_layout_in_simple_task);
        timerLayout = v.findViewById(R.id.timer_layout_in_simple_task);
        otherDatesView = v.findViewById(R.id.other_dates_text_view_in_simple_task);
        nameLayout = v.findViewById(R.id.simple_task_name_layout);
        playerLayout = v.findViewById(R.id.player_layout_in_simple_task);
        extraDescriptionName = v.findViewById(R.id.description_extra_text_view_in_simple_task);
        seekBar = v.findViewById(R.id.seek_bar_in_simple_task);
        pauseOrContinuePlayingButton = v.findViewById(R.id.pause_or_continue_playing_in_simple_task);
        playerCounterTextView = v.findViewById(R.id.counter_of_playing_time_in_simple_task);
        fragmentManager = getChildFragmentManager();
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.tools_in_simple_task:
                    if (deleted) {
                        MenuBuilder menuBuilder = new MenuBuilder(getContext());
                        new MenuInflater(getContext()).inflate(R.menu.context_menu_deleted, menuBuilder);
                        MenuPopupHelper menuPopupHelper = new MenuPopupHelper(getContext(), menuBuilder, v);
                        menuPopupHelper.setForceShowIcon(true);
                        menuBuilder.setCallback(new MenuBuilder.Callback() {
                            @Override
                            public boolean onMenuItemSelected(@NonNull MenuBuilder menu, @NonNull MenuItem item) {
                                switch (item.getItemId()) {
                                    case R.id.restore_item_in_context_menu: {
                                        disappear(mainLayout, item.getItemId());
                                        break;
                                    }
                                    case R.id.full_delete_item_in_context_menu: {
                                        Intent intent = new Intent(getContext(), FullDeleteRequest.class);
                                        fullDeleteRequest.launch(intent);
                                    }
                                }
                                return false;
                            }

                            @Override
                            public void onMenuModeChange(@NonNull MenuBuilder menu) {

                            }
                        });
                        menuPopupHelper.show();
                    } else {
                        MenuBuilder menuBuilder = new MenuBuilder(getContext());
                        new MenuInflater(getContext()).inflate(R.menu.context_menu, menuBuilder);
                        MenuPopupHelper menuPopupHelper = new MenuPopupHelper(getContext(), menuBuilder, v);
                        menuPopupHelper.setForceShowIcon(true);
                        if (dataContainer.typeOfTask == 1) {
                            menuBuilder.getItem(4).setIcon(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_sound, null));
                        } else if (dataContainer.typeOfTask == 2) {
                            menuBuilder.getItem(4).setIcon(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_text, null));
                        }
                        menuBuilder.setCallback(new MenuBuilder.Callback() {
                            @Override
                            public boolean onMenuItemSelected(@NonNull MenuBuilder menu, @NonNull MenuItem item) {
                                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                                    pausePlaying();
                                }
                                switch (item.getItemId()) {
                                    case R.id.doned_item_in_context_menu:
                                        checkForImplementationDates(item.getItemId());
                                        break;
                                    case R.id.undoned_item_in_context_menu:
                                        checkForImplementationDates(item.getItemId());
                                        break;
                                    case R.id.change_item_in_context_menu:
                                        listener.onEditingTask(SimpleTaskFragment.this);
                                        break;
                                    case R.id.delete_item_in_context_menu:
                                        disappear(mainLayout, item.getItemId());
                                        break;
                                    case R.id.change_between_sound_and_text:
                                        if (dataContainer.typeOfTask == 1) {
                                            dataContainer.getRealm().executeTransaction(realm -> dataContainer.typeOfTask = 2);
                                            if (dataContainer.pathOfVoiceRecord == null) {
                                                Toast.makeText(getContext(), R.string.SOUNDFILEISABSENTstring, Toast.LENGTH_SHORT).show();
                                            }
                                            Valuation();
                                        } else if (dataContainer.typeOfTask == 2) {
                                            dataContainer.getRealm().executeTransaction(realm -> dataContainer.typeOfTask = 1);
                                            Valuation();
                                        }
                                        break;
                                }
                                return false;
                            }

                            @Override
                            public void onMenuModeChange(@NonNull MenuBuilder menu) {

                            }
                        });
                        menuPopupHelper.show();
                    }
                    break;
                case R.id.expand_or_collapse_button_in_simple_task:
                    if (expandOrCollapse) {
                        ExpandValuation();
                        AnimsAndConsts.expand(descriptionLayout);
                        expandCollapseButton.startAnimation(rotateAnim);
                        descriptionName.startAnimation(appearAnim);
                    } else {
                        AnimsAndConsts.collapse(descriptionLayout);
                        expandCollapseButton.startAnimation(rotateBackAnim);
                    }
                    expandOrCollapse = !expandOrCollapse;
                    break;
                case R.id.pause_or_continue_playing_in_simple_task:
                    try {
                        if (mediaPlayer.isPlaying()) {
                            pausePlaying();
                        } else {
                            startPlaying();
                        }
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                    break;
            }
        };
        onTouchListener = (v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (counter != null) {
                    counter.cancel();
                    counter = null;
                }
                counter = new RemainTimeCounter(dataContainer.dates.get(0).date, parentActivity, timeShow, dayShow, monthShow,
                        yearShow, true);
                AnimsAndConsts.show(timerLayout);
                v.performClick();
                return false;
            } else if (event.getAction() == 1) {
                if (counter != null) {
                    counter.cancel();
                    counter = null;
                }
                AnimsAndConsts.hide(timerLayout);
                v.performClick();
            }
            return false;
        };
        onCompletionListener = mp -> {
            pausePlaying();
            try {
                TimerTask timerTask = new TimerTask() {
                    @Override
                    public void run() {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(100 * progressPerPosition);
                        getActivity().runOnUiThread(() -> {
                            playerCounterTextView.setText(counterFormat.format(calendar.getTime()));
                            seekBar.setProgress(100);
                        });
                    }
                };
                new Timer().schedule(timerTask, 5);
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
        onSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeInMillis(progress * progressPerPosition);
                    playerCounterTextView.setText(counterFormat.format(calendar.getTime()));
                    mediaPlayer.seekTo(progress * progressPerPosition);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar thisSeekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        };
        seekBarOnTouchListener = (v, event) -> {
            try {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (mediaPlayer.isPlaying()) {
                            wasPlaying = true;
                        } else {
                            wasPlaying = false;
                        }
                        pausePlaying();
                        break;
                    case MotionEvent.ACTION_UP:
                        mediaPlayer.seekTo(seekBar.getProgress() * progressPerPosition);
                        if (wasPlaying) {
                            startPlaying();
                        }
                        break;
                }
            } catch (Exception exception) {
                exception.printStackTrace();
                return false;
            }
            return false;
        };
    }

    private void Valuation() {
        /*List list = fragmentManager.getFragments();
        fragmentTransaction = fragmentManager.beginTransaction();
        for (int i = 0; i < list.size(); i++) {
            Fragment fragment = (Fragment) list.get(i);
            fragmentTransaction.remove(fragment);
        }
        fragmentTransaction.commitNowAllowingStateLoss();*/
        taskName.setText(dataContainer.name);
        descriptionName.setText(dataContainer.description);
        extraDescriptionName.setText(dataContainer.description);
        switch (dataContainer.typeOfTask) {
            case 1:
                preLoader.descriptionExtraTextViewInSimpleTask.setVisibility(View.GONE);
                preLoader.descriptionTextViewInSimpleTask.setVisibility(View.VISIBLE);
                preLoader.playerLayoutInSimpleTask.setVisibility(View.GONE);
                preLoader.nameTextViewInSimpleTask.setVisibility(View.VISIBLE);
                if (mediaPlayer != null) {
                    pausePlaying();
                    mediaPlayer.release();
                    mediaPlayer = null;
                }
                break;
            case 2:
                if ((dataContainer.description != null) && (!dataContainer.description.equals(""))) {
                    preLoader.descriptionExtraTextViewInSimpleTask.setVisibility(View.VISIBLE);
                } else {
                    preLoader.descriptionExtraTextViewInSimpleTask.setVisibility(View.GONE);
                }
                if (dataContainer.pathOfVoiceRecord != null) {
                    if (new File(dataContainer.pathOfVoiceRecord).exists()) {
                        mediaPlayer = new MediaPlayer();
                        seekBar.setProgress(0);
                        pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue, null));
                        stringPath = dataContainer.pathOfVoiceRecord;
                        mediaPlayer = new MediaPlayer();
                        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                        mediaPlayer.setOnCompletionListener(onCompletionListener);
                        try {
                            mediaPlayer.setDataSource(stringPath);
                            mediaPlayer.prepare();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        playerCounterTextView.setText(counterFormat.format(mediaPlayer.getDuration()));
                        progressPerPosition = mediaPlayer.getDuration() / 100;
                        preLoader.descriptionTextViewInSimpleTask.setVisibility(View.GONE);
                        preLoader.playerLayoutInSimpleTask.setVisibility(View.VISIBLE);
                        preLoader.nameTextViewInSimpleTask.setVisibility(View.GONE);
                    }
                } else {
                    preLoader.descriptionExtraTextViewInSimpleTask.setVisibility(View.GONE);
                    preLoader.descriptionTextViewInSimpleTask.setVisibility(View.VISIBLE);
                    preLoader.playerLayoutInSimpleTask.setVisibility(View.GONE);
                    preLoader.nameTextViewInSimpleTask.setVisibility(View.VISIBLE);
                }
                break;
        }
        if (!deleted) {
            listener.createNewNotification(SimpleTaskFragment.this);
        }
        int matchParentMeasureSpec = View.MeasureSpec.makeMeasureSpec(((View) nameLayout.getParent()).getWidth(), View.MeasureSpec.EXACTLY);
        int wrapContentMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        nameLayout.measure(matchParentMeasureSpec, wrapContentMeasureSpec);
        nameLayout.getLayoutParams().height = nameLayout.getMeasuredHeight();
        showTimeButton.setOnTouchListener(onTouchListener);
        expandCollapseButton.setOnClickListener(onClickListener);
        toolButton.setOnClickListener(onClickListener);
        pauseOrContinuePlayingButton.setOnClickListener(onClickListener);
        seekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
        seekBar.setOnTouchListener(seekBarOnTouchListener);
        if (dataContainer.dates.get(0).date < Calendar.getInstance().getTimeInMillis()) {
            mainLayout.setBackground(parentActivity.getResources().getDrawable(R.drawable.expiring_task_shape_gradient_red));
        } else {
            mainLayout.setBackground(null);
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    try {
                        parentActivity.runOnUiThread(() -> mainLayout.setBackground(parentActivity.getResources().getDrawable(R.drawable.expiring_task_shape_gradient_red)));
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }
                }
            };
            new Timer().schedule(timerTask, dataContainer.dates.get(0).date - Calendar.getInstance().getTimeInMillis());
        }
    }

    void ExpandValuation() {
        List list = fragmentManager.getFragments();
        fragmentTransaction = fragmentManager.beginTransaction();
        for (int i = 0; i < list.size(); i++) {
            Fragment fragment = (Fragment) list.get(i);
            fragmentTransaction.remove(fragment);
        }
        fragmentTransaction.commitNowAllowingStateLoss();
        Calendar plannedDateCalendar = Calendar.getInstance();
        plannedDateCalendar.setTimeInMillis(dataContainer.dates.get(0).date);
        plannedDateTextView.setText(dateFormat.format(plannedDateCalendar.getTime()));
        if (dataContainer.dates.size() > 1) {
            otherDatesView.setVisibility(View.VISIBLE);
            String mainText = "";
            for (int i = 1; i < dataContainer.dates.size(); i++) {
                Calendar otherDateCalendar = Calendar.getInstance();
                otherDateCalendar.setTimeInMillis(dataContainer.dates.get(i).date);
                String text = dateFormat.format(otherDateCalendar.getTime());
                if (i != dataContainer.dates.size() - 1) {
                    text = text.concat("\n");
                }
                mainText = mainText.concat(text);
            }
            otherDatesView.setText(mainText);
        } else {
            otherDatesView.setText(null);
            otherDatesView.setVisibility(View.GONE);
        }
        if (dataContainer.subtasks.size() != 0) {
            for (int i = 0; i < dataContainer.subtasks.size(); i++) {
                SubtaskFragment subtaskFragment = new SubtaskFragment();
                subtaskFragment.subtaskDataContainer = dataContainer.subtasks.get(i);
                subtaskFragment.deleted = deleted;
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfSubtasksInSimpleTask, subtaskFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
        if (dataContainer.photoPaths.size() != 0) {
            for (int i = 0; i < dataContainer.photoPaths.size(); i++) {
                PhotoFragment photoFragment = new PhotoFragment();
                photoFragment.stringPath = dataContainer.photoPaths.get(i);
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfPhotoInSimpleTask, photoFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
        if (dataContainer.sounds.size() != 0) {
            for (int i = 0; i < dataContainer.sounds.size(); i++) {
                FragmentTransaction fragmentTransaction;
                SoundFragment soundFragment = new SoundFragment();
                soundFragment.soundDataContainer = (dataContainer.sounds.get(i));
                soundFragment.deleted = deleted;
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfSoundsInSimpleTask, soundFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
        if (dataContainer.telNumbers.size() != 0) {
            for (int i = 0; i < dataContainer.telNumbers.size(); i++) {
                PhoneNumberFragment phoneNumberFragment = new PhoneNumberFragment();
                phoneNumberFragment.numberItself = dataContainer.telNumbers.get(i);
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfPhoneNumbersInSimpleTask, phoneNumberFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
            }
        }
    }

    @Override
    public void onPause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            pausePlaying();
        }
        super.onPause();
    }

    @Override
    public void onResume() {
        Valuation();
        super.onResume();
    }

    public void applyChanges() {
        Valuation();
        //Toast.makeText(getContext(), "works", Toast.LENGTH_SHORT).show();
    }

    void applyTimeChanges() {
        if (dataContainer.dates.size() > 1) {
            otherDatesView.setVisibility(View.VISIBLE);
            String mainText = "";
            for (int i = 1; i < dataContainer.dates.size(); i++) {
                Calendar otherDateCalendar = Calendar.getInstance();
                otherDateCalendar.setTimeInMillis(dataContainer.dates.get(i).date);
                String text = dateFormat.format(otherDateCalendar.getTime());
                if (i != dataContainer.dates.size() - 1) {
                    text = text.concat("\n");
                }
                mainText = mainText.concat(text);
            }
            otherDatesView.setText(mainText);
        } else {
            otherDatesView.setText(null);
            otherDatesView.setVisibility(View.GONE);
        }
    }

    public void checkForImplementationDates(int id) {
        if (dataContainer.dates.size() > 1) {
            reestablish(mainLayout, id);
        } else {
            disappear(mainLayout, id);
        }
    }

    protected void disappear(View view, int id) {
        Animation animation = AnimationUtils.loadAnimation(this.getContext(), R.anim.disappearing);
        AnimationSet animationSet = new AnimationSet(false);
        animationSet.addAnimation(animation);
        int matchParentMeasureSpec = View.MeasureSpec.makeMeasureSpec(((View) view.getParent()).getWidth(), View.MeasureSpec.EXACTLY);
        int wrapContentMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        view.measure(matchParentMeasureSpec, wrapContentMeasureSpec);
        final int targetHeight = view.getMeasuredHeight();
        Animation collapseAnimation = new Animation() {
            @Override
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                view.getLayoutParams().height = interpolatedTime == 1
                        ? 0
                        : targetHeight - (int) (targetHeight * interpolatedTime);
                view.requestLayout();
            }
        };
        collapseAnimation.setDuration(300);
        collapseAnimation.setStartOffset(300);
        animationSet.addAnimation(collapseAnimation);
        switch (id) {
            case R.id.undoned_item_in_context_menu:
                listener.onUndoneTask(this);
                break;
            case R.id.restore_item_in_context_menu:
                reestablisher.onRestoreDataContainer(dataContainer, SimpleTaskFragment.this, mainLayout, (byte) 1);
                break;
            case R.id.full_delete_item_in_context_menu:
                reestablisher.onFullDeleteDataContainer(dataContainer, SimpleTaskFragment.this, mainLayout, (byte) 1);
                break;
            case R.id.doned_item_in_context_menu:
                listener.onDoneTask(this);
                break;
            case R.id.delete_item_in_context_menu:
                listener.onDeleteTask(this);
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

    protected void reestablish(View view, int id) {
        Animation firstHalf = AnimationUtils.loadAnimation(getContext(), R.anim.first_half_rotation_with_decrease);
        Animation secondHalf = AnimationUtils.loadAnimation(getContext(), R.anim.second_half_rotation_with_increase);
        Animation reverseFirstHalf = AnimationUtils.loadAnimation(getContext(), R.anim.reverse_first_half_rotation_with_decrease);
        Animation reverseSecondHalf = AnimationUtils.loadAnimation(getContext(), R.anim.reverse_second_half_rotation_with_increase);
        firstHalf.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                dataContainer.getRealm().beginTransaction();
                dataContainer.dates.remove(0);
                dataContainer.getRealm().commitTransaction();
                applyTimeChanges();
                view.startAnimation(secondHalf);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        reverseFirstHalf.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                dataContainer.getRealm().beginTransaction();
                dataContainer.dates.remove(0);
                dataContainer.getRealm().commitTransaction();
                applyTimeChanges();
                view.startAnimation(reverseSecondHalf);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        if (id == R.id.undoned_item_in_context_menu) {
            view.startAnimation(reverseFirstHalf);
        } else if (id == R.id.doned_item_in_context_menu) {
            view.startAnimation(firstHalf);
        }
    }

    void startPlaying() {
        pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause, null));
        try {
            timer = new Timer();
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    parentActivity.runOnUiThread(() -> {
                        try {
                            Calendar calendar = Calendar.getInstance();
                            calendar.setTimeInMillis(mediaPlayer.getCurrentPosition());
                            seekBar.setProgress(mediaPlayer.getCurrentPosition() / progressPerPosition);
                            playerCounterTextView.setText(counterFormat.format(calendar.getTime()));
                        } catch (Exception exception) {
                            exception.printStackTrace();
                        }
                    });
                }
            };
            timer.schedule(timerTask, 0, 1);
            mediaPlayer.start();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    void pausePlaying() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue, null));
        if (timer != null) {
            timer.cancel();
            timer.purge();
            timer = null;
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(mediaPlayer.getCurrentPosition());
            seekBar.setProgress(mediaPlayer.getCurrentPosition() / progressPerPosition);
            playerCounterTextView.setText(counterFormat.format(calendar.getTime()));
        }
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            pausePlaying();
            mediaPlayer.release();
        }
        super.onDestroy();
    }
}