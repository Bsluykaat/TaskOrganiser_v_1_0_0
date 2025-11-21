package com.kerumitbsl.taskorganiser;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;

import com.github.florent37.viewtooltip.ViewTooltip;
import com.google.android.material.tabs.TabLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.pickers.AppSettingsRequest;
import com.kerumitbsl.taskorganiser.pickers.PrivacyPolicyActivity;
import com.kerumitbsl.taskorganiser.ui.main.MainSectionsPagerAdapter;

import io.realm.Realm;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MainSectionsPagerAdapter mainSectionsPagerAdapter = new MainSectionsPagerAdapter(getSupportFragmentManager(), FragmentPagerAdapter.POSITION_UNCHANGED);
        ViewPager viewPager = findViewById(R.id.view_pager_in_main_activity);
        viewPager.setAdapter(mainSectionsPagerAdapter);
        TabLayout tabs = findViewById(R.id.tabs_in_main_activity);
        tabs.setupWithViewPager(viewPager);
        Toolbar toolbar = findViewById(R.id.tool_bar_in_main_activity);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.main_activity_title);
        tabs.getTabAt(0).setIcon(getResources().getDrawable(R.drawable.ic_action_done_white));
        tabs.getTabAt(1).setIcon(getResources().getDrawable(R.drawable.ic_action_repeatable));
        tabs.getTabAt(2).setIcon(getResources().getDrawable(R.drawable.ic_action_counters));
        OrganiserApplicationData organiserApplicationData = Realm.getDefaultInstance().where(OrganiserApplicationData.class).findFirst();
        if (!organiserApplicationData.grantedRequests.contains("ApplicationSettings")) {
            Intent intent = new Intent(MainActivity.this, AppSettingsRequest.class);
            startActivity(intent);
        }
        if (ActivityCompat.checkSelfPermission(MainActivity.this, "android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{"android.permission.RECORD_AUDIO"}, 0);
            Toast.makeText(MainActivity.this, R.string.PERMISSIONNOTGRANTEDstring, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.statistics_item_in_main_menu:
                startActivity(new Intent(MainActivity.this, StatisticsActivity.class));
                break;
            case R.id.settings_item_in_main_menu:
                String packageName = "com.kerumitbsl.taskorganiser";
                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + packageName));
                startActivity(intent);
                break;
            case R.id.show_all_hints_item_in_main_menu:
                OrganiserApplicationData organiserApplicationData = Realm.getDefaultInstance().where(OrganiserApplicationData.class).findFirst();
                organiserApplicationData.getRealm().executeTransaction(realm -> organiserApplicationData.viewedTips.clear());
                Toast.makeText(MainActivity.this, R.string.HINTSRESTORED, Toast.LENGTH_SHORT).show();
                break;
        }
        return super.onOptionsItemSelected(item);
    }
}