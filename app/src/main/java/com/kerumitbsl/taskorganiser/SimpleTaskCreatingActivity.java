package com.kerumitbsl.taskorganiser;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalfragments.EditablePhoneNumberFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.EditablePhotoFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.EditableSoundFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.EditableSubtaskFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.ImplementationTimeFragment;
import com.kerumitbsl.taskorganiser.interfaces.ImplementationTimeListener;
import com.kerumitbsl.taskorganiser.interfaces.PhoneNumberListener;
import com.kerumitbsl.taskorganiser.interfaces.PhotoListener;
import com.kerumitbsl.taskorganiser.interfaces.SoundListener;
import com.kerumitbsl.taskorganiser.interfaces.SubtaskListener;
import com.kerumitbsl.taskorganiser.pickers.ImplementDatePicker;
import com.kerumitbsl.taskorganiser.pickers.PicturePicker;
import com.kerumitbsl.taskorganiser.pickers.SoundPicker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.os.Environment;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SimpleTaskCreatingActivity extends AppCompatActivity implements ImplementationTimeListener, SubtaskListener, PhotoListener, SoundListener, PhoneNumberListener {
    FrameLayout addNewImplementationTimeButton, addNewPhotoButton, addNewSoundButton, addNewSubtaskButton, addNewPhoneNumberButton;
    Button createButton;
    ImageButton startRecordingButton, pauseOrContinueRecordingButton, completeRecordingButton, pauseOrContinuePlayingButton, deleteRecordingButton, changeBetweenSoundAndTextButton;
    TextView playerCounterTextView, recorderTimeCounterTextView, recorderSizeCounterTextView;
    SeekBar seekBar;
    EditText editDescription, editName;
    Timer execute, timer, sizeCounter;
    FragmentManager fragmentManager = getSupportFragmentManager();
    FragmentTransaction fragmentTransaction;
    Snackbar snackBar;
    Fragment variableFragment;
    FloatingActionButton fab;
    AdView bannerAdView;
    RelativeLayout relativeLayout, soundLayout;
    String stringPath, stringPathForDeletion;
    SimpleDateFormat counterFormat = new SimpleDateFormat("mm : ss : SS"), timeFormat = new SimpleDateFormat("mm : ss : SS"),
            timeOfCreationFormat = new SimpleDateFormat("dd_MM_yyyy_kk_mm_ss_");
    File appreciateFile, audioStorage, existingFile;
    AudioRecord audioRecord;
    MediaPlayer mediaPlayer;
    int bufferLength, bytesPerSecond, progressPerPosition;
    @ColorInt int colorSecondary;
    float totalCount = 0;
    long timeLength = 0, startTimePoint;
    boolean wasPlaying, readInProcess, soundChanged = false;
    byte type = 1;
    FileOutputStream outputStream;
    ConstraintLayout recorderLayout, playerLayout;
    List<File> filesForDeletion = new ArrayList<>(), addedFiles = new ArrayList<>();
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
    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> createImplementationTime = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                ImplementationTimeFragment implementationTimeFragment = new ImplementationTimeFragment();
                implementationTimeFragment.dateInMillis = result.getData().getLongExtra("date", Calendar.getInstance().getTimeInMillis());
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfImplementationTimeFragments, implementationTimeFragment);
                fragmentTransaction.commitAllowingStateLoss();
            }
        }
    }),
            createPhoto = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        EditablePhotoFragment editablePhotoFragment = new EditablePhotoFragment();
                        editablePhotoFragment.stringPath = result.getData().getStringExtra("pathOfThePicture");
                        addedFiles.add(new File(result.getData().getStringExtra("pathOfThePicture")));
                        fragmentTransaction = fragmentManager.beginTransaction();
                        fragmentTransaction.add(R.id.ContainerOfPhotoFragments, editablePhotoFragment);
                        fragmentTransaction.commitAllowingStateLoss();
                    /*Intent galleryIntent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
                    galleryIntent.setData(FileProvider.getUriForFile(getApplicationContext(), "com.example.android.organiserdraftapp", new File(galleryIntent.getStringExtra("pathOfThePicture"))));
                    sendBroadcast(galleryIntent);*/
                    }
                }
            }),
            createSound = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        EditableSoundFragment editableSoundFragment = new EditableSoundFragment();
                        editableSoundFragment.stringPath = result.getData().getStringExtra("pathForSound");
                        editableSoundFragment.textValue = result.getData().getStringExtra("nameForSound");
                        addedFiles.add(new File(result.getData().getStringExtra("pathForSound")));
                        fragmentTransaction = fragmentManager.beginTransaction();
                        fragmentTransaction.add(R.id.ContainerOfSoundFragments, editableSoundFragment);
                        fragmentTransaction.commitAllowingStateLoss();
                    }
                }
            });
    View.OnClickListener listener = v -> {
        switch (v.getId()) {
            case R.id.create_button_in_create_new_simple_task:
                Create();
                break;
            case R.id.complete_creation_fab_in_create_new_simple_task:
                Create();
                break;
            case R.id.clickable_to_add_new_subtask:
                EditableSubtaskFragment editableSubtaskFragment = new EditableSubtaskFragment();
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfSubtasksFragments, editableSubtaskFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
                editableSubtaskFragment.editText.post(() -> {
                    InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.toggleSoftInputFromWindow(editableSubtaskFragment.editText.getApplicationWindowToken(),
                            InputMethodManager.SHOW_IMPLICIT, 0);
                    editableSubtaskFragment.editText.requestFocus();
                });
                break;
            case R.id.clickable_to_add_new_soundtrack:
                if (ActivityCompat.checkSelfPermission(SimpleTaskCreatingActivity.this, "android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(SimpleTaskCreatingActivity.this, new String[]{"android.permission.RECORD_AUDIO"}, 0);
                    Toast.makeText(SimpleTaskCreatingActivity.this, R.string.PERMISSIONNOTGRANTEDstring, Toast.LENGTH_SHORT).show();
                } else {
                    Intent soundIntent = new Intent(SimpleTaskCreatingActivity.this, SoundPicker.class);
                    createSound.launch(soundIntent);
                }
                break;
            case R.id.clickable_to_add_new_photo:
                Intent photoIntent = new Intent(SimpleTaskCreatingActivity.this, PicturePicker.class);
                createPhoto.launch(photoIntent);
                break;
            case R.id.clickable_to_add_new_implementation_time:
                Intent implementationTimeIntent = new Intent(SimpleTaskCreatingActivity.this, ImplementDatePicker.class);
                createImplementationTime.launch(implementationTimeIntent);
                break;
            case R.id.clickable_to_add_new_phone_number:
                EditablePhoneNumberFragment editablePhoneNumberFragment = new EditablePhoneNumberFragment();
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfPhoneNumbersFragments, editablePhoneNumberFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
                editablePhoneNumberFragment.numberEditText.post(() -> {
                    InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.toggleSoftInputFromWindow(editablePhoneNumberFragment.numberEditText.getApplicationWindowToken(),
                            InputMethodManager.SHOW_IMPLICIT, 0);
                    editablePhoneNumberFragment.numberEditText.requestFocus();
                });
                break;
            case R.id.simple_task_creating_instrumental_layout:
                View view = getCurrentFocus();
                if (view != null) {
                    view.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }
                break;
            case R.id.start_recording_button_in_simple_task_creation:
                startRecording();
                pauseOrContinueRecordingButton.setClickable(true);
                completeRecordingButton.setClickable(true);
                startRecordingButton.setClickable(false);
                AnimsAndConsts.simpleAppear(pauseOrContinueRecordingButton, SimpleTaskCreatingActivity.this);
                AnimsAndConsts.simpleAppear(completeRecordingButton, SimpleTaskCreatingActivity.this);
                AnimsAndConsts.simpleDisappear(startRecordingButton, SimpleTaskCreatingActivity.this);
                break;
            case R.id.pause_or_continue_recording_button_in_simple_task_creation:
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
            case R.id.complete_recording_button_in_simple_task_creation:
                stopRecording();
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
            case R.id.delete_recording_in_simple_task_creation:
                restartRecording();
                break;
            case R.id.change_between_sound_and_text_button:
                if (type == 1) {
                    if (ActivityCompat.checkSelfPermission(SimpleTaskCreatingActivity.this, "android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(SimpleTaskCreatingActivity.this, new String[]{"android.permission.RECORD_AUDIO"}, 0);
                        Toast.makeText(SimpleTaskCreatingActivity.this, R.string.PERMISSIONNOTGRANTEDstring, Toast.LENGTH_SHORT).show();
                    } else {
                        type = 2;
                        soundLayout.setClickable(true);
                        startRecordingButton.setClickable(true);
                        editName.setClickable(false);
                        changeBetweenSoundAndTextButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_text, null));
                        AnimsAndConsts.simpleAppear(soundLayout, SimpleTaskCreatingActivity.this);
                        AnimsAndConsts.simpleDisappear(editName, SimpleTaskCreatingActivity.this);
                    }
                } else if (type == 2) {
                    type = 1;
                    soundLayout.setClickable(false);
                    startRecordingButton.setClickable(false);
                    editName.setClickable(true);
                    changeBetweenSoundAndTextButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_sound, null));
                    AnimsAndConsts.simpleAppear(editName, SimpleTaskCreatingActivity.this);
                    AnimsAndConsts.simpleDisappear(soundLayout, SimpleTaskCreatingActivity.this);
                }
                break;
        }
    };

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Intent soundIntent = new Intent(SimpleTaskCreatingActivity.this, SoundPicker.class);
            createSound.launch(soundIntent);
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_CANCELED);
        if (execute != null) {
            if (snackBar.isShown()) {
                snackBar.dismiss();
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            execute.cancel();
            execute.purge();
            execute = null;
            variableFragment = null;
        }
        filesForDeletion.clear();
        if (!addedFiles.isEmpty()) {
            for (int i = 0; i < addedFiles.size(); i++) {
                addedFiles.get(i).delete();
            }
        }
        if (appreciateFile != null) {
            appreciateFile.delete();
        }
        finish();
        super.onBackPressed();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_task_creating);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        audioStorage = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        createAudioRecord();
        colorSecondary = AnimsAndConsts.resolveColorAttr(SimpleTaskCreatingActivity.this, R.attr.colorSecondary);
        createButton = findViewById(R.id.create_button_in_create_new_simple_task);
        editName = findViewById(R.id.name_of_new_simple_task);
        editDescription = findViewById(R.id.description_of_new_simple_task);
        addNewImplementationTimeButton = findViewById(R.id.clickable_to_add_new_implementation_time);
        addNewSubtaskButton = findViewById(R.id.clickable_to_add_new_subtask);
        addNewPhotoButton = findViewById(R.id.clickable_to_add_new_photo);
        addNewSoundButton = findViewById(R.id.clickable_to_add_new_soundtrack);
        addNewPhoneNumberButton = findViewById(R.id.clickable_to_add_new_phone_number);
        relativeLayout = findViewById(R.id.simple_task_creating_instrumental_layout);

        seekBar = findViewById(R.id.seek_bar_in_simple_task);
        recorderLayout = findViewById(R.id.recording_layout_in_simple_task_creation);
        playerLayout = findViewById(R.id.player_layout_simple_task_creation);
        startRecordingButton = findViewById(R.id.start_recording_button_in_simple_task_creation);
        pauseOrContinueRecordingButton = findViewById(R.id.pause_or_continue_recording_button_in_simple_task_creation);
        completeRecordingButton = findViewById(R.id.complete_recording_button_in_simple_task_creation);
        pauseOrContinuePlayingButton = findViewById(R.id.pause_or_continue_playing_in_simple_task);
        deleteRecordingButton = findViewById(R.id.delete_recording_in_simple_task_creation);
        changeBetweenSoundAndTextButton = findViewById(R.id.change_between_sound_and_text_button);
        soundLayout = findViewById(R.id.sound_layout_in_simple_task_creation);
        recorderTimeCounterTextView = findViewById(R.id.counter_of_recording_time_in_simple_task_creation);
        recorderSizeCounterTextView = findViewById(R.id.counter_of_recording_size_in_simple_task_creation);
        playerCounterTextView = findViewById(R.id.counter_of_playing_time_in_simple_task);

        fab = findViewById(R.id.complete_creation_fab_in_create_new_simple_task);
        bannerAdView = findViewById(R.id.ad_view_banner_in_simple_task_creating_activity);
        AdRequest adRequest = new AdRequest.Builder().build();
        bannerAdView.loadAd(adRequest);
        if (this.getIntent().getExtras() != null) {
            editName.setText(getIntent().getStringExtra("fragmentTaskName"));
            editDescription.setText(getIntent().getStringExtra("fragmentDescription"));
            stringPath = getIntent().getStringExtra("fragmentPathOfMainSound");
            type = getIntent().getByteExtra("fragmentTypeOfTask", (byte) 1);
            long[] dates = getIntent().getLongArrayExtra("fragmentDates");
            String[] subtasks = getIntent().getStringArrayExtra("fragmentSubtasks");
            String[] photoPaths = getIntent().getStringArrayExtra("fragmentPhotoPaths");
            String[] sounds = getIntent().getStringArrayExtra("fragmentSounds");
            String[] soundNames = getIntent().getStringArrayExtra("fragmentSoundNames");
            String[] phoneNumbers = getIntent().getStringArrayExtra("fragmentPhoneNumbers");
            fragmentTransaction = fragmentManager.beginTransaction();
            for (int i = 0; i < dates.length; i++) {
                ImplementationTimeFragment implementationTimeFragment = new ImplementationTimeFragment();
                implementationTimeFragment.dateInMillis = dates[i];
                fragmentTransaction.add(R.id.ContainerOfImplementationTimeFragments, implementationTimeFragment);
            }
            for (int i = 0; i < subtasks.length; i++) {
                EditableSubtaskFragment editableSubtaskFragment = new EditableSubtaskFragment();
                editableSubtaskFragment.textValue = subtasks[i];
                fragmentTransaction.add(R.id.ContainerOfSubtasksFragments, editableSubtaskFragment);
            }
            for (int i = 0; i < photoPaths.length; i++) {
                EditablePhotoFragment editablePhotoFragment = new EditablePhotoFragment();
                editablePhotoFragment.stringPath = photoPaths[i];
                fragmentTransaction.add(R.id.ContainerOfPhotoFragments, editablePhotoFragment);
            }
            for (int i = 0; i < sounds.length; i++) {
                EditableSoundFragment editableSoundFragment = new EditableSoundFragment();
                editableSoundFragment.stringPath = sounds[i];
                editableSoundFragment.textValue = soundNames[i];
                fragmentTransaction.add(R.id.ContainerOfSoundFragments, editableSoundFragment);
            }
            for (int i = 0; i < phoneNumbers.length; i++) {
                EditablePhoneNumberFragment editablePhoneNumberFragment = new EditablePhoneNumberFragment();
                editablePhoneNumberFragment.number = phoneNumbers[i];
                fragmentTransaction.add(R.id.ContainerOfPhoneNumbersFragments, editablePhoneNumberFragment);
            }
            fragmentTransaction.commit();
            createButton.setText(R.string.APPLYstring);
            if (stringPath != null) {
                existingFile = new File(stringPath);
                recorderLayout.setVisibility(View.INVISIBLE);
                playerLayout.setVisibility(View.VISIBLE);
                int matchParentMeasureSpec = View.MeasureSpec.makeMeasureSpec(((View) playerLayout.getParent()).getWidth(), View.MeasureSpec.EXACTLY);
                int wrapContentMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                playerLayout.measure(matchParentMeasureSpec, wrapContentMeasureSpec);
                playerLayout.getLayoutParams().height = playerLayout.getMeasuredHeight();
                seekBar.setProgress(0);
                pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue, null));
                try {
                    mediaPlayer = new MediaPlayer();
                    mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                    mediaPlayer.setOnCompletionListener(onCompletionListener);
                    mediaPlayer.setDataSource(stringPath);
                    mediaPlayer.prepare();
                    progressPerPosition = mediaPlayer.getDuration() / 100;
                } catch (Exception exception) {
                    exception.printStackTrace();
                    //Toast.makeText(this, R.string.RecordingButtonInstructions, Toast.LENGTH_LONG).show();
                }
            }
            if (type == 2) {
                editName.setVisibility(View.INVISIBLE);
                soundLayout.setVisibility(View.VISIBLE);
                changeBetweenSoundAndTextButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_text, null));
            }
        }

        createButton.setOnClickListener(listener);
        addNewImplementationTimeButton.setOnClickListener(listener);
        addNewSubtaskButton.setOnClickListener(listener);
        addNewPhotoButton.setOnClickListener(listener);
        addNewSoundButton.setOnClickListener(listener);
        addNewPhoneNumberButton.setOnClickListener(listener);
        relativeLayout.setOnClickListener(listener);
        changeBetweenSoundAndTextButton.setOnClickListener(listener);
        startRecordingButton.setOnClickListener(listener);
        pauseOrContinueRecordingButton.setOnClickListener(listener);
        completeRecordingButton.setOnClickListener(listener);
        pauseOrContinuePlayingButton.setOnClickListener(listener);
        deleteRecordingButton.setOnClickListener(listener);
        fab.setOnClickListener(listener);
        seekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
        seekBar.setOnTouchListener(seekBarOnTouchListener);
    }

    public long[] sortByIncrement(long[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            for (int j = 0; j < array.length - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    long l = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = l;
                }

            }
        }
        return array;
    }

    private void Create() {
        if (execute != null) {
            execute.cancel();
            execute.purge();
            execute = null;
            try {
                new File(((EditablePhotoFragment) variableFragment).stringPath).delete();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            try {
                new File(((EditableSoundFragment) variableFragment).stringPath).delete();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitNowAllowingStateLoss();
            variableFragment = null;
        }
        if (!filesForDeletion.isEmpty()) {
            for (int i = 0; i < filesForDeletion.size(); i++) {
                filesForDeletion.get(i).delete();
            }
        }
        if (soundChanged && (existingFile != null)) {
            existingFile.delete();
        }
        List<Fragment> listOfFragments = fragmentManager.getFragments();
        List<ImplementationTimeFragment> listOfImplementationTimes = new ArrayList();
        List<EditableSubtaskFragment> listOfSubtasks = new ArrayList();
        List<EditablePhotoFragment> listOfPhotos = new ArrayList();
        List<EditableSoundFragment> listOfSounds = new ArrayList();
        List<EditablePhoneNumberFragment> listOfPhoneNumbers = new ArrayList();
        for (int i = 0; i < listOfFragments.size(); i++) {
            if (listOfFragments.get(i).getClass() == ImplementationTimeFragment.class) {
                listOfImplementationTimes.add((ImplementationTimeFragment) listOfFragments.get(i));
            } else if (listOfFragments.get(i).getClass() == EditableSubtaskFragment.class) {
                listOfSubtasks.add((EditableSubtaskFragment) listOfFragments.get(i));
            } else if ((listOfFragments.get(i)).getClass() == EditablePhotoFragment.class) {
                listOfPhotos.add((EditablePhotoFragment) listOfFragments.get(i));
            } else if ((listOfFragments.get(i)).getClass() == EditableSoundFragment.class) {
                listOfSounds.add((EditableSoundFragment) listOfFragments.get(i));
            } else if ((listOfFragments.get(i)).getClass() == EditablePhoneNumberFragment.class) {
                listOfPhoneNumbers.add((EditablePhoneNumberFragment) listOfFragments.get(i));
            }
        }
        long[] dates;
        if (listOfImplementationTimes.size() != 0) {
            dates = new long[listOfImplementationTimes.size()];
            for (int i = 0; i < listOfImplementationTimes.size(); i++) {
                dates[i] = (listOfImplementationTimes.get(i)).dateInMillis;
            }
        } else {
            dates = new long[]{Calendar.getInstance().getTimeInMillis()};
        }
        String[] subtasks = new String[listOfSubtasks.size()];
        if (listOfSubtasks.size() != 0) {
            for (int i = 0; i < listOfSubtasks.size(); i++) {
                subtasks[i] = (listOfSubtasks.get(i)).editText.getText().toString();
            }
        }
        String[] photoPaths = new String[listOfPhotos.size()];
        if (listOfPhotos.size() != 0) {
            for (int i = 0; i < listOfPhotos.size(); i++) {
                photoPaths[i] = (listOfPhotos.get(i)).stringPath;
            }
        }
        String[] soundPaths = new String[listOfSounds.size()];
        String[] soundDescriptions = new String[listOfSounds.size()];
        if (listOfSounds.size() != 0) {
            for (int i = 0; i < listOfSounds.size(); i++) {
                soundPaths[i] = (listOfSounds.get(i)).stringPath;
                soundDescriptions[i] = (listOfSounds.get(i)).description.getText().toString();
            }
        }
        String[] phoneNumbers = new String[listOfPhoneNumbers.size()];
        if (listOfPhoneNumbers.size() != 0) {
            for (int i = 0; i < listOfPhoneNumbers.size(); i++) {
                phoneNumbers[i] = listOfPhoneNumbers.get(i).numberEditText.getText().toString();
            }
        }
        Intent intent = new Intent();
        intent.putExtra("dates", sortByIncrement(dates));
        intent.putExtra("namesOfSubtasks", subtasks);
        intent.putExtra("photoPaths", photoPaths);
        intent.putExtra("soundPaths", soundPaths);
        intent.putExtra("soundNames", soundDescriptions);
        intent.putExtra("phoneNumbers", phoneNumbers);
        intent.putExtra("simpleTaskName", editName.getText().toString());
        intent.putExtra("simpleTaskDescription", editDescription.getText().toString());
        intent.putExtra("pathOfMainSound", stringPath);
        intent.putExtra("typeOfTask", type);
        setResult(RESULT_OK, intent);
        finish();
    }

    /*String getOnlyNumbers(String string) {
        char[] nums = "*#0123456789".toCharArray();
        if (string.equals("")) {
            return "";
        }
        int counter = 0;
        char[] input = string.toCharArray();
        char[] filteredInput = new char[input.length];
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < nums.length; j++) {
                if (input[i] == nums[j]) {
                    filteredInput[counter] = input[i];
                    counter++;
                }
            }
        }
        char[] filteredInputAdvanced = new char[counter];
        for (int i = 0; i < filteredInputAdvanced.length; i++) {
            filteredInputAdvanced[i] = filteredInput[i];
        }
        String filteredString = String.valueOf(filteredInputAdvanced);
        if (!filteredString.equals("")){
            return filteredString;
        } else {
            return "";
        }
    }*/

    @SuppressLint("MissingPermission")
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

    void startRecording() {
        try {
            appreciateFile = File.createTempFile("organiser_track_" + timeOfCreationFormat.format(Calendar.getInstance().getTime()), ".pcm", audioStorage);
        } catch (Exception iOException) {
            iOException.printStackTrace();
        }
        startRecordingButton.setClickable(false);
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
        deleteRecordingButton.setClickable(true);
        seekBar.setClickable(true);
        playerCounterTextView.setText(R.string.ExtendedNumericCountingBeginning);
        try {
            seekBar.setProgress(0);
            pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_continue, null));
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
            AnimsAndConsts.disappear(recorderLayout, this);
            AnimsAndConsts.appear(playerLayout, this);
        } catch (Exception exception) {
            exception.printStackTrace();
            Toast.makeText(this, R.string.RecordingButtonInstructions, Toast.LENGTH_LONG).show();
        }
    }

    void startPlaying() {
        pauseOrContinuePlayingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause, null));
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
        deleteRecordingButton.setClickable(false);
        startRecordingButton.setClickable(true);
        seekBar.setClickable(false);
        pauseOrContinueRecordingButton.setVisibility(View.INVISIBLE);
        completeRecordingButton.setVisibility(View.INVISIBLE);
        startRecordingButton.setVisibility(View.VISIBLE);
        if (mediaPlayer.isPlaying()) {
            pausePlaying();
        }
        pauseOrContinueRecordingButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_action_pause_for_recorder, null));
        try {
            recorderTimeCounterTextView.setText(R.string.ExtendedNumericCountingBeginning);
            recorderSizeCounterTextView.setText(R.string.NumericSizeCountingBeginning);
            totalCount = 0;
            try {
                appreciateFile.delete();
            } catch (Exception e) {

            }
            stringPath = null;
            soundChanged = true;
            startRecordingButton.setClickable(true);
            AnimsAndConsts.disappear(playerLayout, this);
            AnimsAndConsts.appear(recorderLayout, this);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void onImplementationTimeDeleting(ImplementationTimeFragment implementationTimeFragment) {
        if (execute != null) {
            execute.cancel();
            execute.purge();
            execute = null;
            if (stringPathForDeletion != null) {
                filesForDeletion.add(new File(stringPathForDeletion));
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            variableFragment = null;
            stringPathForDeletion = null;
        }
        variableFragment = implementationTimeFragment;
        execute = new Timer();
        TimerTask deletionTask = new TimerTask() {
            @Override
            public void run() {
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(implementationTimeFragment);
                fragmentTransaction.commitAllowingStateLoss();
                variableFragment = null;
                try {
                    execute.cancel();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
            }
        };
        execute.schedule(deletionTask, 5000);
        snackBar = Snackbar.make(implementationTimeFragment.mainLayout, R.string.IMPLEMENTATIONTIMEDELETEDstring, 5000).setAction(R.string.CANCELstring, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    execute.cancel();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
                variableFragment = null;
                Toast.makeText(SimpleTaskCreatingActivity.this, R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
                implementationTimeFragment.mainLayout.setVisibility(View.VISIBLE);
                AnimsAndConsts.appear(implementationTimeFragment.mainLayout, SimpleTaskCreatingActivity.this);
            }
        }).setActionTextColor(colorSecondary);
        snackBar.show();
    }

    @Override
    public void onDeletingSubtask(EditableSubtaskFragment editableSubtaskFragment) {
        if (execute != null) {
            execute.cancel();
            execute.purge();
            execute = null;
            if (stringPathForDeletion != null) {
                filesForDeletion.add(new File(stringPathForDeletion));
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            variableFragment = null;
            stringPathForDeletion = null;
        }
        variableFragment = editableSubtaskFragment;
        execute = new Timer();
        TimerTask deletionTask = new TimerTask() {
            @Override
            public void run() {
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(editableSubtaskFragment);
                fragmentTransaction.commitAllowingStateLoss();
                variableFragment = null;
                try {
                    execute.cancel();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
            }
        };
        execute.schedule(deletionTask, 5000);
        snackBar = Snackbar.make(editableSubtaskFragment.mainLayout, R.string.SUBTASKDELETEDstring, 5000).setAction(R.string.CANCELstring, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    execute.cancel();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
                variableFragment = null;
                Toast.makeText(SimpleTaskCreatingActivity.this, R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
                editableSubtaskFragment.mainLayout.setVisibility(View.VISIBLE);
                AnimsAndConsts.appear(editableSubtaskFragment.mainLayout, SimpleTaskCreatingActivity.this);
            }
        }).setActionTextColor(colorSecondary);
        snackBar.show();
    }

    @Override
    public void onPhotoDeleting(EditablePhotoFragment editablePhotoFragment) {
        if (execute != null) {
            execute.cancel();
            execute.purge();
            execute = null;
            filesForDeletion.add(new File(stringPathForDeletion));
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            variableFragment = null;
            stringPathForDeletion = null;
        }
        variableFragment = editablePhotoFragment;
        stringPathForDeletion = editablePhotoFragment.stringPath;
        execute = new Timer();
        TimerTask deletionTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    filesForDeletion.add(new File(editablePhotoFragment.stringPath));
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(editablePhotoFragment);
                fragmentTransaction.commitAllowingStateLoss();
                variableFragment = null;
                try {
                    execute.cancel();
                    execute.purge();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
            }
        };
        execute.schedule(deletionTask, 5000);
        snackBar = Snackbar.make(editablePhotoFragment.mainLayout, R.string.PHOTODELETEDstring, 5000).setAction(R.string.CANCELstring, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    execute.cancel();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
                variableFragment = null;
                Toast.makeText(SimpleTaskCreatingActivity.this, R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
                editablePhotoFragment.mainLayout.setVisibility(View.VISIBLE);
                AnimsAndConsts.appear(editablePhotoFragment.mainLayout, SimpleTaskCreatingActivity.this);
            }
        }).setActionTextColor(colorSecondary);
        snackBar.show();
    }

    @Override
    public void onDeletingSound(EditableSoundFragment editableSoundFragment) {
        if (execute != null) {
            execute.cancel();
            execute.purge();
            execute = null;
            if (stringPathForDeletion != null) {
                filesForDeletion.add(new File(stringPathForDeletion));
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            variableFragment = null;
            stringPathForDeletion = null;
        }
        variableFragment = editableSoundFragment;
        stringPathForDeletion = editableSoundFragment.stringPath;
        execute = new Timer();
        TimerTask deletionTask = new TimerTask() {
            @Override
            public void run() {
                filesForDeletion.add(new File(editableSoundFragment.stringPath));
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(editableSoundFragment);
                fragmentTransaction.commitAllowingStateLoss();
                variableFragment = null;
                try {
                    execute.cancel();
                    execute.purge();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
            }
        };
        execute.schedule(deletionTask, 5000);
        snackBar = Snackbar.make(editableSoundFragment.mainLayout, R.string.SOUNDDELETEDstring, 5000).setAction(R.string.CANCELstring, v -> {
            try {
                execute.cancel();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
            variableFragment = null;
            Toast.makeText(SimpleTaskCreatingActivity.this, R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
            editableSoundFragment.mainLayout.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(editableSoundFragment.mainLayout, SimpleTaskCreatingActivity.this);
        }).setActionTextColor(colorSecondary);
        snackBar.show();
    }

    @Override
    public void onPhoneNumberDeletion(EditablePhoneNumberFragment editablePhoneNumberFragment) {
        if (execute != null) {
            execute.cancel();
            execute.purge();
            execute = null;
            if (stringPathForDeletion != null) {
                filesForDeletion.add(new File(stringPathForDeletion));
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            variableFragment = null;
            stringPathForDeletion = null;
        }
        variableFragment = editablePhoneNumberFragment;
        execute = new Timer();
        TimerTask deletionTask = new TimerTask() {
            @Override
            public void run() {
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(editablePhoneNumberFragment);
                fragmentTransaction.commitAllowingStateLoss();
                variableFragment = null;
                try {
                    execute.cancel();
                } catch (NullPointerException nullPointerException) {
                    nullPointerException.printStackTrace();
                }
                execute = null;
            }
        };
        execute.schedule(deletionTask, 5000);
        snackBar = Snackbar.make(editablePhoneNumberFragment.mainLayout, R.string.PHONENUMBERDELETEDstring, 5000).setAction(R.string.CANCELstring, v -> {
            try {
                execute.cancel();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
            variableFragment = null;
            Toast.makeText(SimpleTaskCreatingActivity.this, R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
            editablePhoneNumberFragment.mainLayout.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(editablePhoneNumberFragment.mainLayout, SimpleTaskCreatingActivity.this);
        }).setActionTextColor(colorSecondary);
        snackBar.show();
    }

    @Override
    protected void onPause() {
        if (execute != null) {
            if (snackBar.isShown()) {
                snackBar.dismiss();
            }
            execute.cancel();
            execute.purge();
            execute = null;
            if (stringPathForDeletion != null) {
                filesForDeletion.add(new File(stringPathForDeletion));
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitAllowingStateLoss();
            variableFragment = null;
            stringPathForDeletion = null;
        }
        super.onPause();
    }
}