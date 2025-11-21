package com.kerumitbsl.taskorganiser.pickers;

import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.res.ResourcesCompat;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Timer;
import java.util.TimerTask;

public class QuickSoundPickerActivity extends AppCompatActivity {
    File appreciateFile, audioStorage;
    Timer timer, sizeCounter;
    SimpleDateFormat counterFormat = new SimpleDateFormat("mm : ss : SS"), timeFormat = new SimpleDateFormat("mm : ss : SS"),
            timeOfCreationFormat = new SimpleDateFormat("dd_MM_yyyy_kk_mm_ss_");
    ImageButton pauseOrContinueRecordingButton, completeRecordingButton;
    TextView recorderTimeCounterTextView, recorderSizeCounterTextView, speakTextView;
    ConstraintLayout recorderLayout;
    int bufferLength, bytesPerSecond;
    String stringPath;
    Vibrator vibrator;
    boolean readInProcess, approveAdding = false;
    AudioRecord audioRecord;
    FileOutputStream outputStream;
    float totalCount = 0;
    long timeLength = 0, startTimePoint;
    Animation blinkingAnimation, appearing;
    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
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
                    break;
            }
        }
    };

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
        setContentView(R.layout.activity_quick_sound_picker);
        audioStorage = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        try {
            appreciateFile = File.createTempFile("organiser_track_" + timeOfCreationFormat.format(Calendar.getInstance().getTime()), ".pcm", audioStorage);
        } catch (Exception iOException) {
            iOException.printStackTrace();
        }
        createAudioRecord();
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        recorderTimeCounterTextView = findViewById(R.id.timer_of_recording_in_sound_picker);
        recorderSizeCounterTextView = findViewById(R.id.counter_of_recording_size_in_sound_picker);
        speakTextView = findViewById(R.id.speak_text_view);
        recorderLayout = findViewById(R.id.recording_layout_in_sound_picker);
        pauseOrContinueRecordingButton = findViewById(R.id.pause_or_continue_recording_button_in_sound_picker);
        completeRecordingButton = findViewById(R.id.complete_recording_button_in_sound_picker);
        pauseOrContinueRecordingButton.setOnClickListener(onClickListener);
        completeRecordingButton.setOnClickListener(onClickListener);
        AnimsAndConsts.simpleAppear(pauseOrContinueRecordingButton, QuickSoundPickerActivity.this);
        AnimsAndConsts.simpleAppear(completeRecordingButton, QuickSoundPickerActivity.this);
        blinkingAnimation = AnimationUtils.loadAnimation(QuickSoundPickerActivity.this, R.anim.blinking);
        appearing = AnimationUtils.loadAnimation(QuickSoundPickerActivity.this, R.anim.appearing);
        appearing.setDuration(700);
        appearing.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                speakTextView.startAnimation(blinkingAnimation);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        speakTextView.startAnimation(appearing);
        startRecording();
    }

    void startRecording() {
        pauseOrContinueRecordingButton.setClickable(true);
        completeRecordingButton.setClickable(true);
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
        speakTextView.getAnimation().cancel();
        speakTextView.setVisibility(View.INVISIBLE);
    }

    void continueRecording() {
        readInProcess = true;
        pauseOrContinueRecordingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause_for_recorder, null));
        startTimePoint = Calendar.getInstance().getTimeInMillis() - timeLength;
        createRecordingThread();
        speakTextView.startAnimation(appearing);
        speakTextView.setVisibility(View.VISIBLE);
    }

    void stopRecording() {
        pauseOrContinueRecordingButton.setClickable(false);
        completeRecordingButton.setClickable(false);
        try {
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
            approveAdding = true;
            Intent intent = new Intent();
            intent.putExtra("pathForQuickSound", stringPath);
            intent.putExtra("Date", Calendar.getInstance().getTimeInMillis());
            setResult(RESULT_OK, intent);
            finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        readInProcess = false;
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
        if (!approveAdding) {
            appreciateFile.delete();
        }
        super.onDestroy();
    }
}