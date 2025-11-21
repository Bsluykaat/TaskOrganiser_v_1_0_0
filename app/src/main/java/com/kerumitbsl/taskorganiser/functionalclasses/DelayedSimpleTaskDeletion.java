package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Activity;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.work.WorkManager;

import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.datacontainers.SimpleTaskFragmentDataContainer;

import java.util.TimerTask;

import io.realm.Realm;
import io.realm.RealmObject;

public class DelayedSimpleTaskDeletion extends TimerTask {
    Activity activity;
    OrganiserApplicationData organiserApplicationData;
    RealmObject dataContainer;
    byte donedOrUndoned;
    Fragment fragment;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    Realm realm;
    String tag;

    public DelayedSimpleTaskDeletion(Fragment fragment, Realm realm, RealmObject realmObject,
                                     Activity activity, FragmentManager fragmentManager,
                                     FragmentTransaction fragmentTransaction, String tag, byte index) {
        this.fragment = fragment;
        this.realm = realm;
        this.activity = activity;
        this.fragmentManager = fragmentManager;
        this.fragmentTransaction = fragmentTransaction;
        this.tag = tag;
        this.donedOrUndoned = index;
        this.dataContainer = realmObject;
    }

    @Override
    public void run() {
        activity.runOnUiThread((Runnable) () -> {
            organiserApplicationData = realm.where(OrganiserApplicationData.class).findFirst();
            try {
                realm.beginTransaction();
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            try {
                if (donedOrUndoned == 3) {
                    organiserApplicationData.donedSimpleTasks.add((SimpleTaskFragmentDataContainer) dataContainer);
                    organiserApplicationData.usableSimpleTasks.remove(dataContainer);
                } else if (donedOrUndoned == 2) {
                    organiserApplicationData.undonedSimpleTasks.add((SimpleTaskFragmentDataContainer) dataContainer);
                    organiserApplicationData.usableSimpleTasks.remove(dataContainer);
                } else if (donedOrUndoned == 1) {
                    organiserApplicationData.usableSimpleTasks.remove(dataContainer);
                }
                realm.commitTransaction();
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(fragment);
            fragmentTransaction.commitAllowingStateLoss();
            WorkManager.getInstance(activity).cancelAllWorkByTag(tag);
        });
    }
}
