package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.interfaces.SoundListener;
import com.kerumitbsl.taskorganiser.pickers.StringValuePicker;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Timer;
import java.util.TimerTask;

public class EditableSoundFragment extends Fragment {
    File appreciateFile;
    SimpleDateFormat counterFormat = new SimpleDateFormat("mm : ss : SS");
    ImageButton deleteButton, pauseOrContinueButton;
    public FrameLayout mainLayout;
    MediaPlayer mediaPlayer;
    View.OnClickListener onClickListener;
    MediaPlayer.OnCompletionListener onCompletionListener;
    SeekBar.OnSeekBarChangeListener onSeekBarChangeListener;
    TextView playerCounterTextView;
    public EditText description;
    int progressPerPosition;
    SeekBar seekBar;
    View.OnTouchListener seekBarOnTouchListener;
    SoundListener soundListener;
    public String stringPath, textValue;
    Timer timer;
    View v;
    boolean wasPlaying;

    @Override
    public void onAttach(@NonNull Context context) {
        soundListener = (SoundListener) getActivity();
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_editable_sound, container, false);
        Initialisation();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    void Initialisation() {
        seekBar = v.findViewById(R.id.seek_bar_in_editable_sound_fragment);
        deleteButton = v.findViewById(R.id.delete_button_in_editable_sound_fragment);
        pauseOrContinueButton = v.findViewById(R.id.pause_or_continue_button_in_editable_sound_fragment);
        description = v.findViewById(R.id.description_edit_text_in_editable_sound_fragment);
        mainLayout = v.findViewById(R.id.editable_sound_fragment_main_layout);
        playerCounterTextView = v.findViewById(R.id.timer_in_editable_sound_fragment);
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.pause_or_continue_button_in_editable_sound_fragment:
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
                case R.id.delete_button_in_editable_sound_fragment:
                    AnimsAndConsts.soundDisappear(mainLayout, soundListener, getContext(), EditableSoundFragment.this);
                    break;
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
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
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
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        };
        seekBarOnTouchListener = (v, event) -> {
            try {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (mediaPlayer.isPlaying()) {
                        wasPlaying = true;
                    } else {
                        wasPlaying = false;
                    }
                    pausePlaying();
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    mediaPlayer.seekTo(seekBar.getProgress() * progressPerPosition);
                    if (wasPlaying) {
                        startPlaying();
                    }
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            return false;
        };
    }

    void Valuation() {
        try {
            appreciateFile = new File(stringPath);
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setOnCompletionListener(onCompletionListener);
            mediaPlayer.setDataSource(appreciateFile.getAbsolutePath());
            mediaPlayer.prepare();
            progressPerPosition = mediaPlayer.getDuration() / 100;
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        deleteButton.setOnClickListener(onClickListener);
        pauseOrContinueButton.setOnClickListener(onClickListener);
        seekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
        seekBar.setOnTouchListener(seekBarOnTouchListener);
        description.setText(textValue);
    }

    void pausePlaying() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        pauseOrContinueButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue, null));
        if (timer != null) {
            timer.cancel();
            timer.purge();
            timer = null;
        }
    }

    void startPlaying() {
        pauseOrContinueButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause, null));
        try {
            mediaPlayer.start();
            timer = new Timer();
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    try {
                        getActivity().runOnUiThread(() -> {
                            try {
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTimeInMillis(mediaPlayer.getCurrentPosition());
                                seekBar.setProgress(mediaPlayer.getCurrentPosition() / progressPerPosition);
                                playerCounterTextView.setText(counterFormat.format(calendar.getTime()));
                            } catch (Exception exception) {
                                exception.printStackTrace();
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            timer.schedule(timerTask, 0, 1);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        try {
            pausePlaying();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        super.onDestroy();
    }
}