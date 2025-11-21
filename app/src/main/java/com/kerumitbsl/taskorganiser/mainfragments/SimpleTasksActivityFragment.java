package com.kerumitbsl.taskorganiser.mainfragments;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.ColorInt;
import androidx.core.app.ActivityCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.florent37.viewtooltip.ViewTooltip;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.SimpleTaskCreatingActivity;
import com.kerumitbsl.taskorganiser.datacontainers.ImplementationDateDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.datacontainers.SimpleTaskFragmentDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.SoundDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.SubtaskDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalclasses.DelayedSimpleTaskDeletion;
import com.kerumitbsl.taskorganiser.functionalclasses.TimeHasExpiredNotification;
import com.kerumitbsl.taskorganiser.functionalfragments.TipFragment;
import com.kerumitbsl.taskorganiser.interfaces.SimpleTaskListener;
import com.kerumitbsl.taskorganiser.interfaces.Switch;
import com.kerumitbsl.taskorganiser.pickers.QuickSoundPickerActivity;
import com.kerumitbsl.taskorganiser.pickers.SoundPicker;

import java.util.Calendar;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

import io.realm.Realm;

public class SimpleTasksActivityFragment extends Fragment implements SimpleTaskListener, Switch {
    ScrollView SV;
    OrganiserApplicationData organiserApplicationData;
    SimpleTaskFragment editableFragment, variableFragment;
    Timer execute = null;
    FloatingActionButton fab;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    Realm realm;
    Timer refresherExecutor;
    Snackbar snackbar;
    byte sortIndex;
    View v;
    WorkManager workManager;
    AdView bannerAdView;
    @ColorInt
    int colorSecondary;
    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> createTaskLauncher = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                FragmentTransaction fragmentTransaction;
                Random random = new Random();
                realm.beginTransaction();
                SimpleTaskFragmentDataContainer simpleTaskFragmentDataContainer = realm.createObject(SimpleTaskFragmentDataContainer.class);
                simpleTaskFragmentDataContainer.name = result.getData().getStringExtra("simpleTaskName");
                simpleTaskFragmentDataContainer.description = result.getData().getStringExtra("simpleTaskDescription");
                simpleTaskFragmentDataContainer.identificator = random.nextInt(Integer.MAX_VALUE);
                long[] dates = result.getData().getLongArrayExtra("dates");
                for (int i = 0; i < dates.length; i++) {
                    ImplementationDateDataContainer implementationDate = new ImplementationDateDataContainer();
                    implementationDate.date = dates[i];
                    simpleTaskFragmentDataContainer.dates.add(implementationDate);
                }
                String[] subtasks = result.getData().getStringArrayExtra("namesOfSubtasks");
                for (int i = 0; i < subtasks.length; i++) {
                    SubtaskDataContainer subtaskDataContainer = new SubtaskDataContainer();
                    subtaskDataContainer.textOfSubtask = subtasks[i];
                    subtaskDataContainer.typeOfShape = (byte) 0;
                    simpleTaskFragmentDataContainer.subtasks.add(subtaskDataContainer);
                }
                String[] photoPaths = result.getData().getStringArrayExtra("photoPaths");
                for (int i = 0; i < photoPaths.length; i++) {
                    simpleTaskFragmentDataContainer.photoPaths.add(photoPaths[i]);
                }
                String[] soundPaths = result.getData().getStringArrayExtra("soundPaths");
                String[] soundNames = result.getData().getStringArrayExtra("soundNames");
                for (int i = 0; i < soundPaths.length; i++) {
                    SoundDataContainer soundDataContainer = new SoundDataContainer();
                    soundDataContainer.path = soundPaths[i];
                    soundDataContainer.name = soundNames[i];
                    simpleTaskFragmentDataContainer.sounds.add(soundDataContainer);
                }
                String[] phoneNumbers = result.getData().getStringArrayExtra("phoneNumbers");
                for (int i = 0; i < phoneNumbers.length; i++) {
                    simpleTaskFragmentDataContainer.telNumbers.add(phoneNumbers[i]);
                }
                simpleTaskFragmentDataContainer.countOfDates = simpleTaskFragmentDataContainer.dates.size();
                simpleTaskFragmentDataContainer.pathOfVoiceRecord = result.getData().getStringExtra("pathOfMainSound");
                simpleTaskFragmentDataContainer.typeOfTask = result.getData().getByteExtra("typeOfTask", (byte) 1);
                organiserApplicationData.allSimpleTasks.add(simpleTaskFragmentDataContainer);
                organiserApplicationData.usableSimpleTasks.add(simpleTaskFragmentDataContainer);
                realm.commitTransaction();
                SimpleTaskFragment simpleTaskFragment = new SimpleTaskFragment();
                simpleTaskFragment.dataContainer = simpleTaskFragmentDataContainer;
                simpleTaskFragment.parentActivity = getActivity();
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfSimpleTasks, simpleTaskFragment);
                fragmentTransaction.commitAllowingStateLoss();
            } else {
                fragmentTransaction = fragmentManager.beginTransaction();
                editableFragment = null;
            }
        }
    }),
            editTaskLauncher = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        realm.beginTransaction();
                        editableFragment.dataContainer.name = result.getData().getStringExtra("simpleTaskName");
                        editableFragment.dataContainer.description = result.getData().getStringExtra("simpleTaskDescription");
                        editableFragment.dataContainer.dates.clear();
                        long[] editedDates = result.getData().getLongArrayExtra("dates");
                        for (int i = 0; i < editedDates.length; i++) {
                            ImplementationDateDataContainer implementationDate = new ImplementationDateDataContainer();
                            implementationDate.date = editedDates[i];
                            editableFragment.dataContainer.dates.add(implementationDate);
                        }
                        editableFragment.dataContainer.subtasks.clear();
                        String[] editedSubtasks = result.getData().getStringArrayExtra("namesOfSubtasks");
                        for (int i = 0; i < editedSubtasks.length; i++) {
                            SubtaskDataContainer subtaskDataContainer = new SubtaskDataContainer();
                            subtaskDataContainer.textOfSubtask = editedSubtasks[i];
                            subtaskDataContainer.typeOfShape = (byte) 0;
                            editableFragment.dataContainer.subtasks.add(subtaskDataContainer);
                        }
                        editableFragment.dataContainer.photoPaths.clear();
                        String[] editedPhotoPaths = result.getData().getStringArrayExtra("photoPaths");
                        for (int i = 0; i < editedPhotoPaths.length; i++) {
                            editableFragment.dataContainer.photoPaths.add(editedPhotoPaths[i]);
                        }
                        editableFragment.dataContainer.sounds.clear();
                        String[] editedSoundPaths = result.getData().getStringArrayExtra("soundPaths");
                        String[] editedSoundNames = result.getData().getStringArrayExtra("soundNames");
                        for (int i = 0; i < editedSoundPaths.length; i++) {
                            SoundDataContainer soundDataContainer = new SoundDataContainer();
                            soundDataContainer.path = editedSoundPaths[i];
                            soundDataContainer.name = editedSoundNames[i];
                            editableFragment.dataContainer.sounds.add(soundDataContainer);
                        }
                        editableFragment.dataContainer.telNumbers.clear();
                        String[] editedPhoneNumbers = result.getData().getStringArrayExtra("phoneNumbers");
                        for (int i = 0; i < editedPhoneNumbers.length; i++) {
                            editableFragment.dataContainer.telNumbers.add(editedPhoneNumbers[i]);
                        }
                        editableFragment.dataContainer.countOfDates = editableFragment.dataContainer.dates.size();
                        editableFragment.dataContainer.pathOfVoiceRecord = result.getData().getStringExtra("pathOfMainSound");
                        editableFragment.dataContainer.typeOfTask = result.getData().getByteExtra("typeOfTask", (byte) 1);
                        realm.commitTransaction();
                        editableFragment = null;
                        Toast.makeText(getContext(), R.string.CHANGESAPPLIEDstring, Toast.LENGTH_LONG).show();
                    } else {
                        fragmentTransaction = fragmentManager.beginTransaction();
                        editableFragment = null;
                    }
                }
            }),
            createQuickSoundLauncher = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        FragmentTransaction fragmentTransaction;
                        Random random = new Random();
                        realm.beginTransaction();
                        SimpleTaskFragmentDataContainer simpleTaskFragmentDataContainer = realm.createObject(SimpleTaskFragmentDataContainer.class);
                        simpleTaskFragmentDataContainer.name = result.getData().getStringExtra("simpleTaskName");
                        simpleTaskFragmentDataContainer.description = result.getData().getStringExtra("simpleTaskDescription");
                        simpleTaskFragmentDataContainer.identificator = random.nextInt(Integer.MAX_VALUE);
                        ImplementationDateDataContainer implementationDate = new ImplementationDateDataContainer();
                        implementationDate.date = result.getData().getLongExtra("Date", Calendar.getInstance().getTimeInMillis());
                        simpleTaskFragmentDataContainer.dates.add(implementationDate);
                        simpleTaskFragmentDataContainer.countOfDates = simpleTaskFragmentDataContainer.dates.size();
                        simpleTaskFragmentDataContainer.pathOfVoiceRecord = result.getData().getStringExtra("pathForQuickSound");
                        simpleTaskFragmentDataContainer.typeOfTask = 2;
                        organiserApplicationData.allSimpleTasks.add(simpleTaskFragmentDataContainer);
                        organiserApplicationData.usableSimpleTasks.add(simpleTaskFragmentDataContainer);
                        realm.commitTransaction();
                        SimpleTaskFragment simpleTaskFragment = new SimpleTaskFragment();
                        simpleTaskFragment.dataContainer = simpleTaskFragmentDataContainer;
                        simpleTaskFragment.parentActivity = getActivity();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        fragmentTransaction.add(R.id.ContainerOfSimpleTasks, simpleTaskFragment);
                        fragmentTransaction.commitAllowingStateLoss();
                    } else {
                        fragmentTransaction = fragmentManager.beginTransaction();
                        editableFragment = null;
                    }
                }
            });


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_simple_tasks_activity, container, false);
        fragmentManager = getChildFragmentManager();
        workManager = WorkManager.getInstance(getContext());
        realm = Realm.getDefaultInstance();
        organiserApplicationData = realm.where(OrganiserApplicationData.class).findFirst();
        SV = v.findViewById(R.id.scroll_view_in_simple_tasks_activity);
        fab = v.findViewById(R.id.new_simple_task_fab);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), SimpleTaskCreatingActivity.class);
            createTaskLauncher.launch(new Intent(intent));
            /*ViewTooltip.on(getActivity(), v.getRootView(), v).autoHide(true, 5000).clickToHide(true).align(ViewTooltip.ALIGN.CENTER)
                    .position(ViewTooltip.Position.LEFT)
                    .text("The text")
                    .textColor(ResourcesCompat.getColor(getResources(), R.color.white, null))
                    .color(ResourcesCompat.getColor(getResources(), R.color.black, null))
                    .corner(50)
                    .arrowWidth(15)
                    .arrowHeight(15)
                    .distanceWithView(0)
                    .withShadow(false)
                    .show();*/
        });
        fab.setOnLongClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(getContext(), "android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{"android.permission.RECORD_AUDIO"}, 0);
                Toast.makeText(getContext(), R.string.PERMISSIONNOTGRANTEDstring, Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(getContext(), QuickSoundPickerActivity.class);
                createQuickSoundLauncher.launch(new Intent(intent));
            }
            return false;
        });
        colorSecondary = AnimsAndConsts.resolveColorAttr(getContext(), R.attr.colorSecondary);
        bannerAdView = v.findViewById(R.id.ad_view_banner_in_simple_task_activity);
        AdRequest adRequest = new AdRequest.Builder().build();
        bannerAdView.loadAd(adRequest);
        return v;
    }

    /*public void onButtonShowPopupWindowClick(View view) {

        // inflate the layout of the popup window
        LayoutInflater inflater = getLayoutInflater();
        View popupView = inflater.inflate(R.layout.popup_tip, null);

        // create the popup window
        int width = LinearLayout.LayoutParams.WRAP_CONTENT;
        int height = LinearLayout.LayoutParams.WRAP_CONTENT;
        boolean focusable = true; // lets taps outside the popup also dismiss it
        final PopupWindow popupWindow = new PopupWindow(popupView, width, height, focusable);

        // show the popup window
        // which view you pass in doesn't matter, it is only used for the window tolken
        popupWindow.showAtLocation(view, Gravity.CENTER, (int)view.getX(), (int)view.getY());

        // dismiss the popup window when touched
        popupView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                popupWindow.dismiss();
                return true;
            }
        });
    }*/

    void getTasksOnCreate() {
        if (!fragmentManager.getFragments().isEmpty()) {
            List listOfFragments = fragmentManager.getFragments();
            fragmentTransaction = fragmentManager.beginTransaction();
            for (int i = 0; i < listOfFragments.size(); i++) {
                Fragment fragment = (Fragment) listOfFragments.get(i);
                fragmentTransaction.remove(fragment);
            }
            fragmentTransaction.commitNowAllowingStateLoss();
        }
        if (!organiserApplicationData.viewedTips.contains("SimpleTaskTip")) {
            TipFragment tipFragment = new TipFragment("bottom", "SimpleTaskTip", organiserApplicationData, true, R.string.SimpleTaskTip);
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.ContainerOfSimpleTasks, tipFragment);
            fragmentTransaction.commitNowAllowingStateLoss();
        }
        if (!organiserApplicationData.usableSimpleTasks.isEmpty()) {
            fragmentTransaction = fragmentManager.beginTransaction();
            for (int i = 0; i < organiserApplicationData.usableSimpleTasks.size(); i++) {
                SimpleTaskFragment simpleTaskFragment = new SimpleTaskFragment();
                simpleTaskFragment.dataContainer = (organiserApplicationData.usableSimpleTasks.get(i));
                simpleTaskFragment.parentActivity = getActivity();
                fragmentTransaction.add(R.id.ContainerOfSimpleTasks, simpleTaskFragment);
            }
            fragmentTransaction.commitNowAllowingStateLoss();
        }
    }

    @Override
    public void createNewNotification(SimpleTaskFragment simpleTaskFragment) {
        workManager.cancelAllWorkByTag(String.valueOf(simpleTaskFragment.dataContainer.identificator));
        for (int i = 0; i < simpleTaskFragment.dataContainer.dates.size(); i++) {
            if (simpleTaskFragment.dataContainer.dates.get(i).date >= Calendar.getInstance().getTimeInMillis()) {
                Data data = new Data.Builder().putInt("id", simpleTaskFragment.dataContainer.identificator)
                        .putString("title", simpleTaskFragment.dataContainer.name)
                        .putString("text", String.valueOf(i + 1) + " " + getResources().getString(R.string.FROMstring) + " " + String.valueOf(simpleTaskFragment.dataContainer.countOfDates)).build();
                OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(TimeHasExpiredNotification.class)
                        .setInputData(data)
                        .setInitialDelay(simpleTaskFragment.dataContainer.dates.get(i).date - Calendar.getInstance().getTimeInMillis(), TimeUnit.MILLISECONDS)
                        .addTag(String.valueOf(simpleTaskFragment.dataContainer.identificator)).build();
                workManager.enqueue(oneTimeWorkRequest);
            }
        }
    }

    @Override
    public void onUndoneTask(SimpleTaskFragment simpleTaskFragment) {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableSimpleTasks.remove(variableFragment.dataContainer);
            if (sortIndex == 3) {
                organiserApplicationData.donedSimpleTasks.add(variableFragment.dataContainer);
            } else if (sortIndex == 2) {
                organiserApplicationData.undonedSimpleTasks.add(variableFragment.dataContainer);
            }
            realm.commitTransaction();
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commit();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
        }
        variableFragment = simpleTaskFragment;
        sortIndex = (byte) 2;
        snackbar = Snackbar.make(simpleTaskFragment.mainLayout, R.string.TASKUNDONEDstring, 5000).setAction(R.string.CANCELstring, v -> {
            Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
            simpleTaskFragment.mainLayout.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(simpleTaskFragment.mainLayout, getContext());
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        DelayedSimpleTaskDeletion delayedSimpleTaskDeletion = new DelayedSimpleTaskDeletion(simpleTaskFragment,
                realm, simpleTaskFragment.dataContainer, getActivity(), fragmentManager,
                fragmentTransaction, String.valueOf(simpleTaskFragment.dataContainer.identificator), (byte) 2);
        execute = new Timer();
        execute.schedule(delayedSimpleTaskDeletion, 5000);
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
        if (refresherExecutor != null) {
            refresherExecutor.cancel();
            refresherExecutor.purge();
        }
        refresherExecutor = null;
        refresherExecutor = new Timer();
        refresherExecutor.schedule(refresherTask, 5000);
    }

    @Override
    public void onDoneTask(SimpleTaskFragment simpleTaskFragment) {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableSimpleTasks.remove(variableFragment.dataContainer);
            if (sortIndex == 3) {
                organiserApplicationData.donedSimpleTasks.add(variableFragment.dataContainer);
            } else if (sortIndex == 2) {
                organiserApplicationData.undonedSimpleTasks.add(variableFragment.dataContainer);
            }
            realm.commitTransaction();
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commit();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
        }
        variableFragment = simpleTaskFragment;
        sortIndex = (byte) 3;
        snackbar = Snackbar.make(simpleTaskFragment.mainLayout, R.string.TASKDONEDstring, 5000).setAction(R.string.CANCELstring, v -> {
            Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
            simpleTaskFragment.mainLayout.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(simpleTaskFragment.mainLayout, getContext());
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        DelayedSimpleTaskDeletion delayedSimpleTaskDeletion = new DelayedSimpleTaskDeletion(simpleTaskFragment,
                realm, simpleTaskFragment.dataContainer, getActivity(), fragmentManager,
                fragmentTransaction, String.valueOf(simpleTaskFragment.dataContainer.identificator), (byte) 3);
        execute = new Timer();
        execute.schedule(delayedSimpleTaskDeletion, 5000);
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
        if (refresherExecutor != null) {
            refresherExecutor.cancel();
            refresherExecutor.purge();
        }
        refresherExecutor = null;
        refresherExecutor = new Timer();
        refresherExecutor.schedule(refresherTask, 5000);
    }

    @Override
    public void onEditingTask(SimpleTaskFragment simpleTaskFragment) {
        editableFragment = simpleTaskFragment;
        Intent intent = new Intent(getContext(), SimpleTaskCreatingActivity.class);
        intent.putExtra("fragmentTaskName", simpleTaskFragment.dataContainer.name);
        intent.putExtra("fragmentDescription", simpleTaskFragment.dataContainer.description);
        long[] dates = new long[simpleTaskFragment.dataContainer.dates.size()];
        for (int i = 0; i < simpleTaskFragment.dataContainer.dates.size(); i++) {
            dates[i] = simpleTaskFragment.dataContainer.dates.get(i).date;
        }
        intent.putExtra("fragmentDates", dates);
        String[] subtasks = new String[simpleTaskFragment.dataContainer.subtasks.size()];
        for (int i = 0; i < simpleTaskFragment.dataContainer.subtasks.size(); i++) {
            subtasks[i] = simpleTaskFragment.dataContainer.subtasks.get(i).textOfSubtask;
        }
        intent.putExtra("fragmentSubtasks", subtasks);
        String[] photoPaths = new String[simpleTaskFragment.dataContainer.photoPaths.size()];
        for (int i = 0; i < simpleTaskFragment.dataContainer.photoPaths.size(); i++) {
            photoPaths[i] = simpleTaskFragment.dataContainer.photoPaths.get(i);
        }
        intent.putExtra("fragmentPhotoPaths", photoPaths);
        String[] soundPaths = new String[simpleTaskFragment.dataContainer.sounds.size()];
        String[] soundNames = new String[simpleTaskFragment.dataContainer.sounds.size()];
        for (int i = 0; i < simpleTaskFragment.dataContainer.sounds.size(); i++) {
            soundPaths[i] = simpleTaskFragment.dataContainer.sounds.get(i).path;
            soundNames[i] = simpleTaskFragment.dataContainer.sounds.get(i).name;
        }
        intent.putExtra("fragmentSounds", soundPaths);
        String[] phoneNumbers = new String[simpleTaskFragment.dataContainer.telNumbers.size()];
        for (int i = 0; i < simpleTaskFragment.dataContainer.telNumbers.size(); i++) {
            phoneNumbers[i] = simpleTaskFragment.dataContainer.telNumbers.get(i);
        }
        intent.putExtra("fragmentPhoneNumbers", phoneNumbers);
        intent.putExtra("fragmentSoundNames", soundNames);
        intent.putExtra("fragmentPathOfMainSound", simpleTaskFragment.dataContainer.pathOfVoiceRecord);
        intent.putExtra("fragmentTypeOfTask", simpleTaskFragment.dataContainer.typeOfTask);
        editTaskLauncher.launch(intent);
    }

    @Override
    public void onDeleteTask(SimpleTaskFragment simpleTaskFragment) {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableSimpleTasks.remove(variableFragment.dataContainer);
            if (sortIndex == 3) {
                organiserApplicationData.donedSimpleTasks.add(variableFragment.dataContainer);
            } else if (sortIndex == 2) {
                organiserApplicationData.undonedSimpleTasks.add(variableFragment.dataContainer);
            }
            realm.commitTransaction();
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commit();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
        }
        variableFragment = simpleTaskFragment;
        sortIndex = (byte) 1;
        snackbar = Snackbar.make(simpleTaskFragment.mainLayout, R.string.TASKDELETEDstring, 5000).setAction(R.string.CANCELstring, v -> {
            Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
            simpleTaskFragment.mainLayout.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(simpleTaskFragment.mainLayout, getContext());
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        DelayedSimpleTaskDeletion delayedSimpleTaskDeletion = new DelayedSimpleTaskDeletion(simpleTaskFragment,
                realm, simpleTaskFragment.dataContainer, getActivity(), fragmentManager,
                fragmentTransaction, String.valueOf(simpleTaskFragment.dataContainer.identificator), (byte) 1);
        execute = new Timer();
        execute.schedule(delayedSimpleTaskDeletion, 5000);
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
        if (refresherExecutor != null) {
            refresherExecutor.cancel();
            refresherExecutor.purge();
        }
        refresherExecutor = null;
        refresherExecutor = new Timer();
        refresherExecutor.schedule(refresherTask, 5000);
    }

    @Override
    public void onUsing(boolean state) {
        SV.requestDisallowInterceptTouchEvent(true);
    }

    @Override
    public void onStart() {
        getTasksOnCreate();
        super.onStart();
    }

    @Override
    public void onPause() {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableSimpleTasks.remove(variableFragment.dataContainer);
            if (sortIndex == 3) {
                organiserApplicationData.donedSimpleTasks.add(variableFragment.dataContainer);
            } else if (sortIndex == 2) {
                organiserApplicationData.undonedSimpleTasks.add(variableFragment.dataContainer);
            }
            realm.commitTransaction();
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commit();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
        }
        super.onPause();
    }

    @Override
    public void onDestroy() {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableSimpleTasks.remove(variableFragment.dataContainer);
            if (sortIndex == 3) {
                organiserApplicationData.donedSimpleTasks.add(variableFragment.dataContainer);
            } else if (sortIndex == 2) {
                organiserApplicationData.undonedSimpleTasks.add(variableFragment.dataContainer);
            }
            realm.commitTransaction();
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commit();
            try {
                execute.cancel();
                execute.purge();
            } catch (NullPointerException nullPointerException) {
                nullPointerException.printStackTrace();
            }
            execute = null;
        }
        super.onDestroy();
    }
}