package com.kerumitbsl.taskorganiser.ui.main;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.kerumitbsl.taskorganiser.ui.main.listfragments.ListOfAllFragment;
import com.kerumitbsl.taskorganiser.ui.main.listfragments.ListOfDonedFragment;
import com.kerumitbsl.taskorganiser.ui.main.listfragments.ListOfUndonedFragment;

public class StatisticsSectionsPagerAdapter extends FragmentPagerAdapter {
    ListOfAllFragment allFragment;
    ListOfDonedFragment donedFragment;
    ListOfUndonedFragment undonedFragment;

    public StatisticsSectionsPagerAdapter(FragmentManager fm, int behaviour, ListOfDonedFragment listOfDonedFragment, ListOfUndonedFragment listOfUndonedFragment, ListOfAllFragment listOfAllFragment) {
        super(fm, behaviour);
        this.donedFragment = listOfDonedFragment;
        this.undonedFragment = listOfUndonedFragment;
        this.allFragment = listOfAllFragment;
    }

    @Override
    public Fragment getItem(int position) {
        if (position == 0) {
            return undonedFragment;
        }
        if (position == 1) {
            return donedFragment;
        }
        if (position == 2) {
            return allFragment;
        }
        return null;
    }

    @Override
    public int getCount() {
        return 3;
    }
}