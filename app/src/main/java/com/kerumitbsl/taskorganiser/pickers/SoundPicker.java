package com.kerumitbsl.taskorganiser.pickers;

import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.res.ResourcesCompat;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.SimpleTaskCreatingActivity;
import com.kerumitbsl.taskorganiser.databinding.ActivitySoundPickerBinding;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Timer;
import java.util.TimerTask;

public class SoundPicker extends AppCompatActivity {
    File appreciateFile, audioStorage;
    Button cancelButton, createButton;
    Timer timer, sizeCounter;
    SimpleDateFormat counterFormat = new SimpleDateFormat("mm : ss : SS"), timeFormat = new SimpleDateFormat("mm : ss : SS"),
            timeOfCreationFormat = new SimpleDateFormat("dd_MM_yyyy_kk_mm_ss_");
    ImageButton deleteButton, pauseOrContinuePlayingButton, recordingButton, pauseOrContinueRecordingButton, completeRecordingButton;
    MediaPlayer mediaPlayer;
    TextView playerCounterTextView, recorderTimeCounterTextView, recorderSizeCounterTextView;
    RelativeLayout playerLayout;
    ConstraintLayout recorderLayout;
    int progressPerPosition, bufferLength, bytesPerSecond;
    SeekBar seekBar;
    String stringPath;
    EditText description;
    Vibrator vibrator;
    boolean wasPlaying, readInProcess, approveAdding = false;
    AudioRecord audioRecord;
    FileOutputStream outputStream;
    float totalCount = 0;
    long timeLength = 0, startTimePoint;
    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.cancel_new_sound:
                    setResult(RESULT_CANCELED);
                    appreciateFile.delete();
                    finish();
                    break;
                case R.id.add_new_sound:
                    approveAdding = true;
                    if (stringPath == null) {
                        Toast.makeText(SoundPicker.this, R.string.SOUNDISABSENTstring, Toast.LENGTH_SHORT).show();
                    } else {
                        Intent intent = new Intent();
                        intent.putExtra("pathForSound", stringPath);
                        intent.putExtra("nameForSound", description.getText().toString());
                        setResult(RESULT_OK, intent);
                        finish();
                    }
                    break;
                case R.id.button_pause_or_continue_button_in_sound_picker:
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
                case R.id.button_delete_sound_in_sound_picker:
                    restartRecording();
                    pauseOrContinueRecordingButton.setVisibility(View.INVISIBLE);
                    completeRecordingButton.setVisibility(View.INVISIBLE);
                    recordingButton.setVisibility(View.VISIBLE);
                    AnimsAndConsts.disappear(playerLayout, SoundPicker.this);
                    AnimsAndConsts.appear(recorderLayout, SoundPicker.this);
                    break;
                case R.id.pause_or_continue_recording_button_in_sound_picker:
                    try {
                        if (readInProcess) {
                            pauseRecording();
                        } else {
                            continueRecording();
                        }
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                    break;
                case R.id.complete_recording_button_in_sound_picker:
                    stopRecording();
                    AnimsAndConsts.disappear(recorderLayout, SoundPicker.this);
                    AnimsAndConsts.appear(playerLayout, SoundPicker.this);
                    break;
                case R.id.button_control_recording_in_sound_picker:
                    startRecording();
                    AnimsAndConsts.simpleAppear(pauseOrContinueRecordingButton, SoundPicker.this);
                    AnimsAndConsts.simpleAppear(completeRecordingButton, SoundPicker.this);
                    AnimsAndConsts.simpleDisappear(recordingButton, SoundPicker.this);
                    break;
            }
        }
    };
    MediaPlayer.OnCompletionListener onCompletionListener = new MediaPlayer.OnCompletionListener() {
        @Override
        public void onCompletion(MediaPlayer mp) {
            pausePlaying();
            try {
                TimerTask timerTask = new TimerTask() {
                    @Override
                    public void run() {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(100 * progressPerPosition);
                        runOnUiThread(() -> {
                            playerCounterTextView.setText(counterFormat.format(calendar.getTime()));
                            seekBar.setProgress(100);
                        });
                    }
                };
                new Timer().schedule(timerTask, 5);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };
    SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {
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
    View.OnTouchListener seekBarOnTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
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
        }
    };
    /*View.OnTouchListener onTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                stopRecording();
            }
            return false;
        }
    };*/
    /*View.OnLongClickListener onLongClickListener = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View v) {
            if (Build.VERSION.SDK_INT >= 26) {
                VibrationEffect vibrationEffect = VibrationEffect.createOneShot(70, -1);
                vibrator.vibrate(vibrationEffect);
            } else {
                long[] pattern = new long[]{0, 70};
                vibrator.vibrate(pattern, -1);
            }
            startRecording();
            return false;
        }
    };*/

    void createAudioRecord() {
        int sampleRate = 44100;
        int channelConfig = AudioFormat.CHANNEL_IN_MONO;
        int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
        bufferLength = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat);
        int internalBufferSize = bufferLength * 4;
        audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC,
                sampleRate, channelConfig, audioFormat, internalBufferSize);
        bytesPerSecond = (sampleRate * 1 * 16) / 8;
    }

    void createRecordingThread() {
        new Thread(() -> {
            if (audioRecord == null) {
                return;
            }
            byte[] bitRecord = new byte[bufferLength];
            int readCount;
            TimerTask dataCountingTask = new TimerTask() {
                @Override
                public void run() {
                    runOnUiThread(() -> {
                        recorderSizeCounterTextView.setText(String.valueOf(totalCount / 1000));
                    });
                }
            };
            sizeCounter = new Timer();
            sizeCounter.schedule(dataCountingTask, 250, 250);
            while (readInProcess) {
                runOnUiThread(() -> {
                    recorderTimeCounterTextView.setText(timeFormat.format(Calendar.getInstance().getTimeInMillis() - startTimePoint));
                });
                readCount = audioRecord.read(bitRecord, 0, bufferLength);
                totalCount += readCount;
                if (outputStream != null) {
                    try {
                        outputStream.write(bitRecord);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            if (sizeCounter != null) {
                sizeCounter.cancel();
                sizeCounter.purge();
                sizeCounter = null;
            }
        }).start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sound_picker);
        audioStorage = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        try {
            appreciateFile = File.createTempFile("organiser_track_" + timeOfCreationFormat.format(Calendar.getInstance().getTime()), ".pcm", audioStorage);
        } catch (Exception iOException) {
            iOException.printStackTrace();
        }
        createAudioRecord();
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        recorderTimeCounterTextView = findViewById(R.id.timer_of_recording_in_sound_picker);
        playerCounterTextView = findViewById(R.id.timer_of_soundtrack_in_sound_picker);
        recorderSizeCounterTextView = findViewById(R.id.counter_of_recording_size_in_sound_picker);
        playerLayout = findViewById(R.id.player_layout_in_sound_picker);
        recorderLayout = findViewById(R.id.recording_layout_in_sound_picker);
        recordingButton = findViewById(R.id.button_control_recording_in_sound_picker);
        pauseOrContinueRecordingButton = findViewById(R.id.pause_or_continue_recording_button_in_sound_picker);
        completeRecordingButton = findViewById(R.id.complete_recording_button_in_sound_picker);
        pauseOrContinuePlayingButton = findViewById(R.id.button_pause_or_continue_button_in_sound_picker);
        deleteButton = findViewById(R.id.button_delete_sound_in_sound_picker);
        createButton = findViewById(R.id.add_new_sound);
        cancelButton = findViewById(R.id.cancel_new_sound);
        seekBar = findViewById(R.id.seek_bar_in_sound_picker);
        description = findViewById(R.id.description_of_sound_in_sound_picker);
        recordingButton.setOnClickListener(onClickListener);
        pauseOrContinuePlayingButton.setOnClickListener(onClickListener);
        deleteButton.setOnClickListener(onClickListener);
        createButton.setOnClickListener(onClickListener);
        cancelButton.setOnClickListener(onClickListener);
        seekBar.setOnTouchListener(seekBarOnTouchListener);
        seekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
        pauseOrContinueRecordingButton.setOnClickListener(onClickListener);
        completeRecordingButton.setOnClickListener(onClickListener);
    }

    void startRecording() {
        pauseOrContinueRecordingButton.setClickable(true);
        completeRecordingButton.setClickable(true);
        recordingButton.setClickable(false);
        try {
            audioRecord.startRecording();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        readInProcess = true;
        outputStream = null;
        try {
            outputStream = new FileOutputStream(appreciateFile.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
        startTimePoint = Calendar.getInstance().getTimeInMillis();
        createRecordingThread();
    }

    void pauseRecording() {
        readInProcess = false;
        timeLength = (long) (totalCount * 1000L) / bytesPerSecond;
        Calendar instance = Calendar.getInstance();
        instance.clear();
        instance.setTimeInMillis(timeLength);
        recorderTimeCounterTextView.setText(counterFormat.format(instance.getTime()));
        recorderSizeCounterTextView.setText(String.valueOf(totalCount / 1000));
        pauseOrContinueRecordingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue_for_recorder, null));
    }

    void continueRecording() {
        readInProcess = true;
        pauseOrContinueRecordingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause, null));
        startTimePoint = Calendar.getInstance().getTimeInMillis() - timeLength;
        createRecordingThread();
    }

    void stopRecording() {
        pauseOrContinueRecordingButton.setClickable(false);
        completeRecordingButton.setClickable(false);
        pauseOrContinuePlayingButton.setClickable(true);
        deleteButton.setClickable(true);
        seekBar.setClickable(true);
        playerCounterTextView.setText(R.string.ExtendedNumericCountingBeginning);
        pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue, null));
        try {
            seekBar.setProgress(0);
            readInProcess = false;
            try {
                outputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            timeLength = (long) (totalCount * 1000L) / bytesPerSecond;
            Calendar instance = Calendar.getInstance();
            instance.clear();
            instance.setTimeInMillis(timeLength);
            recorderTimeCounterTextView.setText(counterFormat.format(instance.getTime()));
            recorderSizeCounterTextView.setText(String.valueOf(totalCount / 1000));
            audioRecord.stop();
            File wavFile = File.createTempFile("organiser_track_" + timeOfCreationFormat.format(Calendar.getInstance().getTime()), ".wav", audioStorage);
            AnimsAndConsts.rawToWave(appreciateFile, wavFile);
            if (appreciateFile.delete()) {
                appreciateFile = null;
                appreciateFile = wavFile;
            }
            stringPath = appreciateFile.getAbsolutePath();
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setOnCompletionListener(onCompletionListener);
            mediaPlayer.setDataSource(stringPath);
            mediaPlayer.prepare();
            progressPerPosition = mediaPlayer.getDuration() / 100;
        } catch (Exception exception) {
            exception.printStackTrace();
            Toast.makeText(this, R.string.RecordingButtonInstructions, Toast.LENGTH_LONG).show();
        }
    }

    void startPlaying() {
        pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause_for_recorder, null));
        try {
            timer = new Timer();
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    runOnUiThread(() -> {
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
        }
    }

    void restartRecording() {
        pauseOrContinuePlayingButton.setClickable(false);
        deleteButton.setClickable(false);
        recordingButton.setClickable(true);
        seekBar.setClickable(false);
        if (mediaPlayer.isPlaying()) {
            pausePlaying();
        }
        pauseOrContinueRecordingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause_for_recorder, null));
        try {
            recorderTimeCounterTextView.setText(R.string.ExtendedNumericCountingBeginning);
            recorderSizeCounterTextView.setText(R.string.NumericSizeCountingBeginning);
            totalCount = 0;
            if (appreciateFile.delete()) {
                try {
                    appreciateFile = File.createTempFile("organiser_track_" + timeOfCreationFormat.format(Calendar.getInstance().getTime()), ".pcm", audioStorage);
                    stringPath = null;
                } catch (Exception iOException) {
                    iOException.printStackTrace();
                }
            }
            recordingButton.setClickable(true);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        readInProcess = false;
        if (mediaPlayer != null) {
            pausePlaying();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
            audioRecord = null;
        }
        if (timer != null) {
            timer.cancel();
            timer.purge();
            timer = null;
        }
        if (!approveAdding){
            appreciateFile.delete();
        }
        super.onDestroy();
    }
}