package com.kerumitbsl.taskorganiser.ui.main.listfragments;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.datacontainers.CounterFragmentDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.RepeatableTaskFragmentDataContainer;
import com.kerumitbsl.taskorganiser.datacontainers.SimpleTaskFragmentDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.functionalfragments.TipFragment;
import com.kerumitbsl.taskorganiser.interfaces.StatisticsChanger;
import com.kerumitbsl.taskorganiser.interfaces.TasksAndCountersReestablisher;
import com.kerumitbsl.taskorganiser.mainfragments.CounterFragment;
import com.kerumitbsl.taskorganiser.mainfragments.RepeatableTaskFragment;
import com.kerumitbsl.taskorganiser.mainfragments.SimpleTaskFragment;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import io.realm.Realm;
import io.realm.RealmObject;

public class ListOfDonedFragment extends Fragment implements StatisticsChanger, TasksAndCountersReestablisher {
    View v;
    OrganiserApplicationData organiserApplicationData;
    byte deleteOrRestoreIndex, indexValue = 1, sortIndex;
    Timer executor;
    public FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    Snackbar snackbar;
    TasksAndCountersReestablisher updater;
    RealmObject variableDataContainer;
    Fragment variableFragment;
    AdView bannerAdView;
    @ColorInt int colorSecondary;

    @Override
    public void onAttach(@NonNull Context context) {
        updater = (TasksAndCountersReestablisher) getActivity();
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_list_of_doned, container, false);
        colorSecondary = AnimsAndConsts.resolveColorAttr(getContext(), R.attr.colorSecondary);
        Initialization();
        Valuation();
        return v;
    }

    void Initialization() {
        organiserApplicationData = Realm.getDefaultInstance().where(OrganiserApplicationData.class).findFirst();
        fragmentManager = getChildFragmentManager();
    }

    void Valuation() {
        bannerAdView = v.findViewById(R.id.ad_view_banner_in_doned_section_in_statistics);
        AdRequest adRequest = new AdRequest.Builder().build();
        bannerAdView.loadAd(adRequest);
        if (!fragmentManager.getFragments().isEmpty()) {
            List list = fragmentManager.getFragments();
            fragmentTransaction = fragmentManager.beginTransaction();
            for (int i = 0; i < list.size(); i++) {
                Fragment fragment = (Fragment) list.get(i);
                fragmentTransaction.remove(fragment);
            }
            fragmentTransaction.commitNowAllowingStateLoss();
        }
        if (indexValue == 1) {
            for (int i = 0; i < organiserApplicationData.donedSimpleTasks.size(); i++) {
                SimpleTaskFragment simpleTaskFragment = new SimpleTaskFragment();
                simpleTaskFragment.dataContainer = (organiserApplicationData.donedSimpleTasks.get(i));
                simpleTaskFragment.deleted = true;
                simpleTaskFragment.parentActivity = getActivity();
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfDonedFragments, simpleTaskFragment);
                fragmentTransaction.commitAllowingStateLoss();
            }
        } else if (indexValue == 2) {
            for (int i = 0; i < organiserApplicationData.donedRepeatableTasks.size(); i++) {
                RepeatableTaskFragment repeatableTaskFragment = new RepeatableTaskFragment();
                //repeatableTaskFragment.dataContainer = (organiserApplicationData.donedRepeatableTasks.get(i));
                //repeatableTaskFragment.deleted = true;
                fragmentTransaction = fragmentManager.beginTransaction();
                //fragmentTransaction.add(R.id.ContainerOfDonedFragments, repeatableTaskFragment);
                fragmentTransaction.commitAllowingStateLoss();
            }
        } else if (indexValue == 3) {
            for (int i = 0; i < organiserApplicationData.donedCounters.size(); i++) {
                CounterFragment counterFragment = new CounterFragment();
                counterFragment.dataContainer = (organiserApplicationData.donedCounters.get(i));
                counterFragment.deleted = true;
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.ContainerOfDonedFragments, counterFragment);
                fragmentTransaction.commitAllowingStateLoss();
            }
        }
    }

    @Override
    public void ChangeState(byte index) {
        indexValue = index;
        applyChanges();
    }

    @Override
    public void applyChanges() {
        try {
            Valuation();
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onFullDeleteDataContainer(RealmObject realmObject, Fragment fragment, View viewOfFragment, byte index) {
        if (executor != null) {
            organiserApplicationData.getRealm().beginTransaction();
            if (deleteOrRestoreIndex == 1) {
                if (sortIndex == 1) {
                    organiserApplicationData.usableSimpleTasks.add((SimpleTaskFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedSimpleTasks.remove(variableDataContainer);
                } else if (sortIndex == 2) {
                    organiserApplicationData.usableRepeatableTasks.add((RepeatableTaskFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedRepeatableTasks.remove(variableDataContainer);
                } else if (sortIndex == 3) {
                    organiserApplicationData.usableCounters.add((CounterFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedCounters.remove(variableDataContainer);
                }
            } else if (deleteOrRestoreIndex == 0) {
                if (sortIndex == 1) {
                    SimpleTaskFragmentDataContainer simpleTaskFragmentDataContainer = (SimpleTaskFragmentDataContainer) variableDataContainer;
                    if (simpleTaskFragmentDataContainer.photoPaths.size() > 0) {
                        for (int i = 0; i < simpleTaskFragmentDataContainer.photoPaths.size(); i++) {
                            new File(simpleTaskFragmentDataContainer.photoPaths.get(i)).delete();
                        }
                    }
                    if (simpleTaskFragmentDataContainer.sounds.size() > 0) {
                        for (int i = 0; i < simpleTaskFragmentDataContainer.sounds.size(); i++) {
                            new File((simpleTaskFragmentDataContainer.sounds.get(i)).path).delete();
                        }
                    }
                }
                if (sortIndex == 2) {
                    RepeatableTaskFragmentDataContainer repeatableTaskFragmentDataContainer = (RepeatableTaskFragmentDataContainer) variableDataContainer;
                    if (repeatableTaskFragmentDataContainer.photoPaths.size() > 0) {
                        for (int i = 0; i < repeatableTaskFragmentDataContainer.photoPaths.size(); i++) {
                            new File(repeatableTaskFragmentDataContainer.photoPaths.get(i)).delete();
                        }
                    }
                    if (repeatableTaskFragmentDataContainer.sounds.size() > 0) {
                        for (int i = 0; i < repeatableTaskFragmentDataContainer.sounds.size(); i++) {
                            new File((repeatableTaskFragmentDataContainer.sounds.get(i)).path).delete();
                        }
                    }
                }
                variableDataContainer.deleteFromRealm();
            }
            organiserApplicationData.getRealm().commitTransaction();
            updater.onRestoreDataContainer(null, null,  null, (byte) 2);
            executor.cancel();
            executor.purge();
            executor = null;
            variableDataContainer = null;
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitNow();
        }
        variableDataContainer = realmObject;
        variableFragment = fragment;
        sortIndex = index;
        deleteOrRestoreIndex = 0;
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                getActivity().runOnUiThread(() -> {
                    if (index == 1) {
                        SimpleTaskFragmentDataContainer simpleTaskFragmentDataContainer = (SimpleTaskFragmentDataContainer) variableDataContainer;
                        if (simpleTaskFragmentDataContainer.photoPaths.size() > 0) {
                            for (int i = 0; i < simpleTaskFragmentDataContainer.photoPaths.size(); i++) {
                                new File(simpleTaskFragmentDataContainer.photoPaths.get(i)).delete();
                            }
                        }
                        if (simpleTaskFragmentDataContainer.sounds.size() > 0) {
                            for (int i = 0; i < simpleTaskFragmentDataContainer.sounds.size(); i++) {
                                new File((simpleTaskFragmentDataContainer.sounds.get(i)).path).delete();
                            }
                        }
                    }
                    if (index == 2) {
                        RepeatableTaskFragmentDataContainer repeatableTaskFragmentDataContainer = (RepeatableTaskFragmentDataContainer) variableDataContainer;
                        if (repeatableTaskFragmentDataContainer.photoPaths.size() > 0) {
                            for (int i = 0; i < repeatableTaskFragmentDataContainer.photoPaths.size(); i++) {
                                new File(repeatableTaskFragmentDataContainer.photoPaths.get(i)).delete();
                            }
                        }
                        if (repeatableTaskFragmentDataContainer.sounds.size() > 0) {
                            for (int i = 0; i < repeatableTaskFragmentDataContainer.sounds.size(); i++) {
                                new File((repeatableTaskFragmentDataContainer.sounds.get(i)).path).delete();
                            }
                        }
                    }
                    organiserApplicationData.getRealm().beginTransaction();
                    realmObject.deleteFromRealm();
                    organiserApplicationData.getRealm().commitTransaction();
                    fragmentTransaction = fragmentManager.beginTransaction();
                    fragmentTransaction.remove(fragment);
                    fragmentTransaction.commitNow();
                    updater.onRestoreDataContainer(null, null, null, (byte) 2);
                });
                executor = null;
            }
        };
        snackbar = Snackbar.make(viewOfFragment, R.string.DELETEDCOMPLETELYstring, 5000).setAction(R.string.CANCELstring, v -> {
            Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
            try {
                executor.cancel();
                executor.purge();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            executor = null;
            viewOfFragment.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(viewOfFragment, getContext());
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        executor = new Timer();
        executor.schedule(timerTask, 5000);
    }


    @Override
    public void onRestoreDataContainer(RealmObject realmObject, Fragment fragment, View viewOfFragment, byte index) {
        if (executor != null) {
            organiserApplicationData.getRealm().beginTransaction();
            if (deleteOrRestoreIndex == 1) {
                if (sortIndex == 1) {
                    organiserApplicationData.usableSimpleTasks.add((SimpleTaskFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedSimpleTasks.remove(variableDataContainer);
                } else if (sortIndex == 2) {
                    organiserApplicationData.usableRepeatableTasks.add((RepeatableTaskFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedRepeatableTasks.remove(variableDataContainer);
                } else if (sortIndex == 3) {
                    organiserApplicationData.usableCounters.add((CounterFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedCounters.remove(variableDataContainer);
                }
            } else if (deleteOrRestoreIndex == 0) {
                if (sortIndex == 1) {
                    SimpleTaskFragmentDataContainer simpleTaskFragmentDataContainer;
                    simpleTaskFragmentDataContainer = (SimpleTaskFragmentDataContainer) variableDataContainer;
                    if (simpleTaskFragmentDataContainer.photoPaths.size() > 0) {
                        for (int i = 0; i < simpleTaskFragmentDataContainer.photoPaths.size(); i++) {
                            new File(simpleTaskFragmentDataContainer.photoPaths.get(i)).delete();
                        }
                    }
                    if (simpleTaskFragmentDataContainer.sounds.size() > 0) {
                        for (int i = 0; i < simpleTaskFragmentDataContainer.sounds.size(); i++) {
                            new File((simpleTaskFragmentDataContainer.sounds.get(i)).path).delete();
                        }
                    }
                }
                if (sortIndex == 2) {
                    RepeatableTaskFragmentDataContainer repeatableTaskFragmentDataContainer;
                    repeatableTaskFragmentDataContainer = (RepeatableTaskFragmentDataContainer) variableDataContainer;
                    if (repeatableTaskFragmentDataContainer.photoPaths.size() > 0) {
                        for (int i = 0; i < repeatableTaskFragmentDataContainer.photoPaths.size(); i++) {
                            new File(repeatableTaskFragmentDataContainer.photoPaths.get(i)).delete();
                        }
                    }
                    if (repeatableTaskFragmentDataContainer.sounds.size() > 0) {
                        for (int i = 0; i < repeatableTaskFragmentDataContainer.sounds.size(); i++) {
                            new File((repeatableTaskFragmentDataContainer.sounds.get(i)).path).delete();
                        }
                    }
                }
                variableDataContainer.deleteFromRealm();
            }
            organiserApplicationData.getRealm().commitTransaction();
            updater.onRestoreDataContainer(null, null, null, (byte) 2);
            executor.cancel();
            executor.purge();
            executor = null;
            variableDataContainer = null;
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitNow();
        }
        variableDataContainer = realmObject;
        variableFragment = fragment;
        sortIndex = index;
        deleteOrRestoreIndex = 1;
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                getActivity().runOnUiThread(() -> {
                    organiserApplicationData.getRealm().beginTransaction();
                    if (index == 1) {
                        organiserApplicationData.usableSimpleTasks.add((SimpleTaskFragmentDataContainer) realmObject);
                        organiserApplicationData.donedSimpleTasks.remove(realmObject);
                    } else if (index == 2) {
                        organiserApplicationData.usableRepeatableTasks.add((RepeatableTaskFragmentDataContainer) realmObject);
                        organiserApplicationData.donedRepeatableTasks.remove(realmObject);
                    } else if (index == 3) {
                        organiserApplicationData.usableCounters.add((CounterFragmentDataContainer) realmObject);
                        organiserApplicationData.donedCounters.remove(realmObject);
                    }
                    organiserApplicationData.getRealm().commitTransaction();
                    fragmentTransaction = fragmentManager.beginTransaction();
                    fragmentTransaction.remove(fragment);
                    fragmentTransaction.commitNow();
                    updater.onRestoreDataContainer(null, null, null, (byte) 2);
                });
                executor = null;
            }
        };
        snackbar = Snackbar.make(viewOfFragment, R.string.RESTOREDsrting, 5000).setAction(R.string.CANCELstring, v -> {
            Toast.makeText(getContext(), getString(R.string.CANCELEDstring), Toast.LENGTH_SHORT).show();
            try {
                executor.cancel();
                executor.purge();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            executor = null;
            viewOfFragment.setVisibility(View.VISIBLE);
            AnimsAndConsts.appear(viewOfFragment, getContext());
        }).setActionTextColor(colorSecondary);
        snackbar.show();
        executor = new Timer();
        executor.schedule(timerTask, 5000);
    }

    @Override
    public void onPause() {
        if (executor != null) {
            organiserApplicationData.getRealm().beginTransaction();
            if (deleteOrRestoreIndex == 1) {
                if (sortIndex == 1) {
                    organiserApplicationData.usableSimpleTasks.add((SimpleTaskFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedSimpleTasks.remove(variableDataContainer);
                } else if (sortIndex == 2) {
                    organiserApplicationData.usableRepeatableTasks.add((RepeatableTaskFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedRepeatableTasks.remove(variableDataContainer);
                } else if (sortIndex == 3) {
                    organiserApplicationData.usableCounters.add((CounterFragmentDataContainer) variableDataContainer);
                    organiserApplicationData.donedCounters.remove(variableDataContainer);
                }
            } else if (deleteOrRestoreIndex == 0) {
                if (sortIndex == 1) {
                    SimpleTaskFragmentDataContainer simpleTaskFragmentDataContainer;
                    simpleTaskFragmentDataContainer = (SimpleTaskFragmentDataContainer) variableDataContainer;
                    if (simpleTaskFragmentDataContainer.photoPaths.size() > 0) {
                        for (int i = 0; i < simpleTaskFragmentDataContainer.photoPaths.size(); i++) {
                            new File(simpleTaskFragmentDataContainer.photoPaths.get(i)).delete();
                        }
                    }
                    if (simpleTaskFragmentDataContainer.sounds.size() > 0) {
                        for (int i = 0; i < simpleTaskFragmentDataContainer.sounds.size(); i++) {
                            new File((simpleTaskFragmentDataContainer.sounds.get(i)).path).delete();
                        }
                    }
                }
                if (sortIndex == 2) {
                    RepeatableTaskFragmentDataContainer repeatableTaskFragmentDataContainer;
                    repeatableTaskFragmentDataContainer = (RepeatableTaskFragmentDataContainer) variableDataContainer;
                    if (repeatableTaskFragmentDataContainer.photoPaths.size() > 0) {
                        for (int i = 0; i < repeatableTaskFragmentDataContainer.photoPaths.size(); i++) {
                            new File(repeatableTaskFragmentDataContainer.photoPaths.get(i)).delete();
                        }
                    }
                    if (repeatableTaskFragmentDataContainer.sounds.size() > 0) {
                        for (int i = 0; i < repeatableTaskFragmentDataContainer.sounds.size(); i++) {
                            new File((repeatableTaskFragmentDataContainer.sounds.get(i)).path).delete();
                        }
                    }
                }
                variableDataContainer.deleteFromRealm();
            }
            organiserApplicationData.getRealm().commitTransaction();
            updater.onRestoreDataContainer(null, null, null, (byte) 2);
            executor.cancel();
            executor.purge();
            executor = null;
            variableDataContainer = null;
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(variableFragment);
            fragmentTransaction.commitNow();
            if (snackbar != null) {
                snackbar.dismiss();
            }
        }
        super.onPause();
    }
}