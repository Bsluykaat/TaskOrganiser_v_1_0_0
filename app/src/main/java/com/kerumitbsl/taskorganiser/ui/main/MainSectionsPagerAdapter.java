package com.kerumitbsl.taskorganiser.ui.main;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.mainfragments.CountersActivityFragment;
import com.kerumitbsl.taskorganiser.mainfragments.RepeatableTasksActivityFragment;
import com.kerumitbsl.taskorganiser.mainfragments.SimpleTasksActivityFragment;

/**
 * A [FragmentPagerAdapter] that returns a fragment corresponding to
 * one of the sections/tabs/pages.
 */
public class MainSectionsPagerAdapter extends FragmentPagerAdapter {

    public MainSectionsPagerAdapter(@NonNull FragmentManager fm, int behavior) {
        super(fm, behavior);
    }

    @Override
    public Fragment getItem(int position) {
        if (position == 0) {
            return new SimpleTasksActivityFragment();
        }
        if (position == 1) {
            return new RepeatableTasksActivityFragment();
        }
        if (position == 2) {
            return new CountersActivityFragment();
        }
        return null;
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        return null;
    }

    @Override
    public int getCount() {
        return 3;
    }
}