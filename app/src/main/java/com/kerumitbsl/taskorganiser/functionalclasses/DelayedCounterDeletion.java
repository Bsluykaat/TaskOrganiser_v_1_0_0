package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Activity;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.datacontainers.CounterFragmentDataContainer;

import java.util.TimerTask;

import io.realm.Realm;

public class DelayedCounterDeletion extends TimerTask {
    Activity activity;
    OrganiserApplicationData organiserApplicationData;
    CounterFragmentDataContainer dataContainer;
    byte donedOrUndoned;
    Fragment fragment;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    Realm realm;

    public DelayedCounterDeletion(Fragment fragment, Realm realm, Activity activity, FragmentManager fragmentManager,
                                  FragmentTransaction fragmentTransaction, byte donedOrUndoned, CounterFragmentDataContainer dataContainer) {
        this.activity = activity;
        this.dataContainer = dataContainer;
        this.donedOrUndoned = donedOrUndoned;
        this.fragment = fragment;
        this.fragmentManager = fragmentManager;
        this.fragmentTransaction = fragmentTransaction;
        this.realm = realm;
    }

    @Override
    public void run() {
        activity.runOnUiThread(() -> {
            organiserApplicationData = realm.where(OrganiserApplicationData.class).findFirst();
            try {
                realm.beginTransaction();
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            try {
                if (donedOrUndoned == 1) {
                    organiserApplicationData.donedCounters.add(dataContainer);
                    organiserApplicationData.usableCounters.remove(dataContainer);
                } else if (donedOrUndoned == 2) {
                    organiserApplicationData.undonedCounters.add(dataContainer);
                    organiserApplicationData.usableCounters.remove(dataContainer);
                } else if (donedOrUndoned == 3) {
                    organiserApplicationData.usableCounters.remove(dataContainer);
                }
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            try {
                realm.commitTransaction();
            } catch (IllegalStateException illegalStateException) {
                illegalStateException.printStackTrace();
            }
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(fragment);
            fragmentTransaction.commitAllowingStateLoss();
        });
    }
}
