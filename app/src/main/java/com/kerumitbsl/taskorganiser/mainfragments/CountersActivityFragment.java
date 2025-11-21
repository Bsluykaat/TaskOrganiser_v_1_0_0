package com.kerumitbsl.taskorganiser.mainfragments;

import android.content.Intent;
import android.os.Bundle;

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
import androidx.work.WorkManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.Toast;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.datacontainers.CounterFragmentDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalclasses.DelayedCounterDeletion;
import com.kerumitbsl.taskorganiser.functionalfragments.TimeCounterFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.TipFragment;
import com.kerumitbsl.taskorganiser.interfaces.CounterListener;
import com.kerumitbsl.taskorganiser.CounterCreatingActivity;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import io.realm.Realm;

import static android.app.Activity.RESULT_OK;

public class CountersActivityFragment extends Fragment implements CounterListener {
    ScrollView SV;
    OrganiserApplicationData organiserApplicationData;
    CounterFragment editableFragment, variableFragment;
    private Timer execute, refresherExecutor = new Timer();
    FloatingActionButton fab;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    Realm realm;
    Snackbar snackbar;
    byte sortIndex;
    View v;
    WorkManager workManager;
    AdView bannerAdView;
    @ColorInt int colorSecondary;
    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> createCounter = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                realm.beginTransaction();
                CounterFragmentDataContainer counterFragmentDataContainer = realm.createObject(CounterFragmentDataContainer.class);
                counterFragmentDataContainer.name = result.getData().getStringExtra("nameForCounter");
                counterFragmentDataContainer.description = result.getData().getStringExtra("descriptionForCounter");
                organiserApplicationData.allCounters.add(counterFragmentDataContainer);
                organiserApplicationData.usableCounters.add(counterFragmentDataContainer);
                realm.commitTransaction();
                CounterFragment counterFragment = new CounterFragment();
                counterFragment.dataContainer = counterFragmentDataContainer;
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfCounters, counterFragment);
                fragmentTransaction.commitAllowingStateLoss();
            }
        }
    }), editCounter = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                realm.beginTransaction();
                editableFragment.dataContainer.name = result.getData().getStringExtra("nameForCounter");
                editableFragment.dataContainer.description = result.getData().getStringExtra("descriptionForCounter");
                realm.commitTransaction();
                editableFragment.applyChanges();
                editableFragment = null;
            }
        }
    });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_counters_activity, container, false);
        fragmentManager = this.getChildFragmentManager();
        workManager = WorkManager.getInstance(getContext());
        realm = Realm.getDefaultInstance();
        organiserApplicationData = realm.where(OrganiserApplicationData.class).findFirst();
        SV = v.findViewById(R.id.scroll_view_in_counters_activity);
        fab = v.findViewById(R.id.new_counter_fab);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), CounterCreatingActivity.class);
            createCounter.launch(intent);
        });
        colorSecondary = AnimsAndConsts.resolveColorAttr(getContext(), R.attr.colorSecondary);
        bannerAdView = v.findViewById(R.id.ad_view_banner_in_counters_activity);
        AdRequest adRequest = new AdRequest.Builder().build();
        bannerAdView.loadAd(adRequest);
        return v;
    }

    void getCountersOnCreate() {
        if (!fragmentManager.getFragments().isEmpty()) {
            List listOfFragments = fragmentManager.getFragments();
            fragmentTransaction = fragmentManager.beginTransaction();
            for (int i = 0; i < listOfFragments.size(); i++) {
                Fragment fragment = (Fragment) listOfFragments.get(i);
                fragmentTransaction.remove(fragment);
            }
            fragmentTransaction.commitNowAllowingStateLoss();
        }
        if (!organiserApplicationData.viewedTips.contains("CountersTip")) {
            TipFragment tipFragment = new TipFragment("bottom", "CountersTip", organiserApplicationData, true, R.string.CountersTip);
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.ContainerOfCounters, tipFragment);
            fragmentTransaction.commitNowAllowingStateLoss();
        }
        if (!organiserApplicationData.usableCounters.isEmpty()) {
            fragmentTransaction = fragmentManager.beginTransaction();
            for (int i = 0; i < organiserApplicationData.usableCounters.size(); i++) {
                CounterFragment counterFragment = new CounterFragment();
                counterFragment.dataContainer = organiserApplicationData.usableCounters.get(i);
                fragmentTransaction.add(R.id.ContainerOfCounters, counterFragment);
            }
            fragmentTransaction.commit();
        }
    }

    @Override
    public void onCounterDone(CounterFragment counterFragment) {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableCounters.remove(variableFragment.dataContainer);
            if (sortIndex == 1) {
                try {
                    organiserApplicationData.donedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
            } else if (sortIndex == 2) {
                try {
                    organiserApplicationData.undonedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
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
        variableFragment = counterFragment;
        snackbar = Snackbar.make(counterFragment.mainLayout, R.string.CounterDonedString, 5000).
                setAction(R.string.CANCELstring, v -> {
                    Toast.makeText(getContext(), R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
                    execute.cancel();
                    execute.purge();
                    execute = null;
                    counterFragment.mainLayout.setVisibility(View.VISIBLE);
                    AnimsAndConsts.appear(counterFragment.mainLayout, getContext());
                    List list = counterFragment.fragmentManager.getFragments();
                    for (int i = 0; i < list.size(); i++) {
                        if (list.get(i).getClass() == TimeCounterFragment.class) {
                            ((TimeCounterFragment)list.get(i)).continueCounter();
                        }
                    }
                })
                .setActionTextColor(colorSecondary);
        snackbar.show();
        DelayedCounterDeletion delayedCounterDeletion = new DelayedCounterDeletion(counterFragment,
                realm, getActivity(), fragmentManager, fragmentTransaction, (byte) 1, counterFragment.dataContainer);
        execute = new Timer();
        execute.schedule(delayedCounterDeletion, 5000);
        sortIndex = (byte) 1;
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
        if (refresherExecutor != null){
            refresherExecutor.cancel();
            refresherExecutor.purge();
        }
        refresherExecutor = null;
        refresherExecutor = new Timer();
        refresherExecutor.schedule(refresherTask, 5000);
    }

    @Override
    public void onCounterEdit(CounterFragment counterFragment) {
        editableFragment = counterFragment;
        Intent intent = new Intent(getContext(), CounterCreatingActivity.class);
        intent.putExtra("CounterName", counterFragment.dataContainer.name);
        intent.putExtra("CounterDescription", counterFragment.dataContainer.description);
        editCounter.launch(intent);
    }

    @Override
    public void onCounterUnDone(CounterFragment counterFragment) {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableCounters.remove(variableFragment.dataContainer);
            if (sortIndex == 1) {
                try {
                    organiserApplicationData.donedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
            } else if (sortIndex == 2) {
                try {
                    organiserApplicationData.undonedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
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
        variableFragment = counterFragment;
        snackbar = Snackbar.make(counterFragment.mainLayout, R.string.CounterUndonedString, 5000).
                setAction(R.string.CANCELstring, v -> {
                    Toast.makeText(getContext(), R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
                    execute.cancel();
                    execute.purge();
                    execute = null;
                    counterFragment.mainLayout.setVisibility(View.VISIBLE);
                    AnimsAndConsts.appear(counterFragment.mainLayout, getContext());
                    List list = fragmentManager.getFragments();
                    for (int i = 0; i < list.size(); i++) {
                        if (list.get(i).getClass() == TimeCounterFragment.class) {
                            ((TimeCounterFragment)list.get(i)).continueCounter();
                        }
                    }
                })
                .setActionTextColor(colorSecondary);
        snackbar.show();
        DelayedCounterDeletion delayedCounterDeletion = new DelayedCounterDeletion(counterFragment,
                realm, getActivity(), fragmentManager, fragmentTransaction, (byte) 2, counterFragment.dataContainer);
        execute = new Timer();
        execute.schedule(delayedCounterDeletion, 5000);
        sortIndex = (byte) 2;
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                if (execute != null) {
                    execute.cancel();
                    execute.purge();
                }
                execute = null;
            }
        };
        if (refresherExecutor != null){
            refresherExecutor.cancel();
            refresherExecutor.purge();
        }
        refresherExecutor = null;
        refresherExecutor = new Timer();
        refresherExecutor.schedule(timerTask, 5000);
    }

    @Override
    public void onCounterDelete(CounterFragment counterFragment) {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableCounters.remove(variableFragment.dataContainer);
            if (sortIndex == 1) {
                try {
                    organiserApplicationData.donedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
            } else if (sortIndex == 2) {
                try {
                    organiserApplicationData.undonedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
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
        variableFragment = counterFragment;
        snackbar = Snackbar.make(counterFragment.mainLayout, R.string.CounterDeleltedString, 5000).
                setAction(R.string.CANCELstring, v -> {
                    Toast.makeText(getContext(), R.string.CANCELEDstring, Toast.LENGTH_SHORT).show();
                    execute.cancel();
                    execute.purge();
                    execute = null;
                    counterFragment.mainLayout.setVisibility(View.VISIBLE);
                    AnimsAndConsts.appear(counterFragment.mainLayout, getContext());
                    List listOfCounters = counterFragment.fragmentManager.getFragments();
                    for (int i = 0; i < listOfCounters.size(); i++) {
                        if (listOfCounters.get(i).getClass() == TimeCounterFragment.class) {
                            ((TimeCounterFragment)listOfCounters.get(i)).continueCounter();
                        }
                    }
                })
                .setActionTextColor(colorSecondary);
        snackbar.show();
        DelayedCounterDeletion delayedCounterDeletion = new DelayedCounterDeletion(counterFragment,
                realm, getActivity(), fragmentManager, fragmentTransaction, (byte) 3, counterFragment.dataContainer);
        execute = new Timer();
        execute.schedule(delayedCounterDeletion, 5000);
        sortIndex = (byte) 3;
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
        if (refresherExecutor != null){
            refresherExecutor.cancel();
            refresherExecutor.purge();
        }
        refresherExecutor = null;
        refresherExecutor = new Timer();
        refresherExecutor.schedule(refresherTask, 5000);
    }

    @Override
    public void onStart() {
        getCountersOnCreate();
        super.onStart();
    }

    @Override
    public void onDestroy() {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableCounters.remove(variableFragment.dataContainer);
            if (sortIndex == 1) {
                try {
                    organiserApplicationData.donedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
            } else if (sortIndex == 2) {
                try {
                    organiserApplicationData.undonedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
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

    @Override
    public void onPause() {
        if (execute != null) {
            realm.beginTransaction();
            organiserApplicationData.usableCounters.remove(variableFragment.dataContainer);
            if (sortIndex == 1) {
                try {
                    organiserApplicationData.donedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
            } else if (sortIndex == 2) {
                try {
                    organiserApplicationData.undonedCounters.add(variableFragment.dataContainer);
                } catch (IllegalStateException illegalStateException) {
                    illegalStateException.printStackTrace();
                }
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
}