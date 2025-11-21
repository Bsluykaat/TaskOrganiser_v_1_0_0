package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Activity;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.kerumitbsl.taskorganiser.datacontainers.CounterFragmentDataContainer;
import com.kerumitbsl.taskorganiser.functionalfragments.NumCounterFragment;
import com.kerumitbsl.taskorganiser.functionalfragments.TimeCounterFragment;
import com.kerumitbsl.taskorganiser.mainfragments.CounterFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.TimerTask;

public class DelayedTimeAndNumCounterDeletion extends TimerTask {
    Activity activity;
    CounterFragmentDataContainer dataContainer;
    Fragment fragment;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    CounterFragment parentFragment;

    public DelayedTimeAndNumCounterDeletion(Activity activity, CounterFragmentDataContainer dataContainer,
                                            Fragment fragment, FragmentManager fragmentManager,
                                            FragmentTransaction fragmentTransaction, CounterFragment parentFragment) {
        this.activity = activity;
        this.dataContainer = dataContainer;
        this.fragment = fragment;
        this.fragmentManager = fragmentManager;
        this.fragmentTransaction = fragmentTransaction;
        this.parentFragment = parentFragment;
    }

    @Override
    public void run() {
        activity.runOnUiThread(() -> {
            fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.remove(fragment);
            fragmentTransaction.commitNowAllowingStateLoss();
            List listOfFragments = fragmentManager.getFragments();
            ArrayList timeCounterFragments = new ArrayList();
            ArrayList numCounterFragments = new ArrayList();
            for (int i = 0; i < listOfFragments.size(); i++) {
                if (listOfFragments.get(i).getClass() == TimeCounterFragment.class) {
                    timeCounterFragments.add(listOfFragments.get(i));
                } else if (listOfFragments.get(i).getClass() != NumCounterFragment.class)
                    numCounterFragments.add(  listOfFragments.get(i));
            }
            dataContainer.getRealm().beginTransaction();
            dataContainer.dates.clear();
            for (int i = 0; i < timeCounterFragments.size(); i++) {
                dataContainer.dates.add(((TimeCounterFragment)timeCounterFragments.get(i)).timeCounterDataContainer);
            }
            dataContainer.nums.clear();
            for (int i = 0; i < numCounterFragments.size(); i++) {
                dataContainer.nums.add(((NumCounterFragment)numCounterFragments.get(i)).numCounterDataContainer);
            }
            dataContainer.getRealm().commitTransaction();
            parentFragment.execute = null;
        });
    }
}
