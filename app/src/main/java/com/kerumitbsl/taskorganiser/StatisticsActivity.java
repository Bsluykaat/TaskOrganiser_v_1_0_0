package com.kerumitbsl.taskorganiser;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.kerumitbsl.taskorganiser.interfaces.StatisticsChanger;
import com.kerumitbsl.taskorganiser.interfaces.TasksAndCountersReestablisher;
import com.kerumitbsl.taskorganiser.ui.main.StatisticsSectionsPagerAdapter;
import com.kerumitbsl.taskorganiser.ui.main.listfragments.ListOfAllFragment;
import com.kerumitbsl.taskorganiser.ui.main.listfragments.ListOfDonedFragment;
import com.kerumitbsl.taskorganiser.ui.main.listfragments.ListOfUndonedFragment;

import io.realm.RealmObject;

public class StatisticsActivity extends AppCompatActivity implements TasksAndCountersReestablisher {
    ListOfAllFragment allFragment;
    ListOfDonedFragment donedFragment;
    ListOfUndonedFragment undonedFragment;
    StatisticsChanger changerAll, changerDoned, changerUndoned;
    FragmentManager fragmentManager = this.getSupportFragmentManager();
    StatisticsSectionsPagerAdapter statisticsSectionsPagerAdapter;
    TabLayout tabs;
    ViewPager viewPager;
    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        toolbar = findViewById(R.id.tool_bar_in_statistics_activity);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        donedFragment = new ListOfDonedFragment();
        undonedFragment = new ListOfUndonedFragment();
        allFragment = new ListOfAllFragment();
        changerDoned = donedFragment;
        changerUndoned = undonedFragment;
        changerAll = allFragment;
        viewPager = findViewById(R.id.view_pager_in_statistics_activity);
        tabs = findViewById(R.id.tabs_in_statistics_activity);
        tabs.setupWithViewPager(viewPager);
        statisticsSectionsPagerAdapter = new StatisticsSectionsPagerAdapter(fragmentManager, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT, donedFragment, undonedFragment, allFragment);
        viewPager.setAdapter(statisticsSectionsPagerAdapter);
        tabs.getTabAt(0).setIcon(getResources().getDrawable(R.drawable.ic_action_undone_white));
        tabs.getTabAt(1).setIcon(getResources().getDrawable(R.drawable.ic_action_done_white));
        tabs.getTabAt(2).setIcon(getResources().getDrawable(R.drawable.ic_action_list_of_all));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        this.getMenuInflater().inflate(R.menu.statistics_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            default: {
                break;
            }
            case R.id.simple_task_item_in_statistics_menu: {
                changerDoned.ChangeState((byte)1);
                changerUndoned.ChangeState((byte)1);
                changerAll.ChangeState((byte)1);
                break;
            }
            case R.id.repeatable_task_item_in_statistics_menu: {
                changerDoned.ChangeState((byte)2);
                changerUndoned.ChangeState((byte)2);
                changerAll.ChangeState((byte)2);
                break;
            }
            case R.id.counters_item_in_statistics_menu: {
                changerDoned.ChangeState((byte)3);
                changerUndoned.ChangeState((byte)3);
                changerAll.ChangeState((byte)3);
                break;
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onFullDeleteDataContainer(RealmObject realmObject, Fragment fragment, View view, byte index) {}

    @Override
    public void onRestoreDataContainer(RealmObject realmObject, Fragment fragment, View view, byte index) {
        if (index == 1){
            changerDoned.applyChanges();
            changerAll.applyChanges();
        } else if (index == 2){
            changerUndoned.applyChanges();
            changerAll.applyChanges();
        } else if (index == 3){
            changerDoned.applyChanges();
            changerUndoned.applyChanges();
        }
    }
}