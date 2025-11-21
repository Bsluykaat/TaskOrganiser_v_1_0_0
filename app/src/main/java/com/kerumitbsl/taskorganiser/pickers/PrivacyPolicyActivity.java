package com.kerumitbsl.taskorganiser.pickers;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.kerumitbsl.taskorganiser.MainActivity;
import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.functionalclasses.PrivacyPolicyWebViewClient;

import io.realm.Realm;

public class PrivacyPolicyActivity extends AppCompatActivity {
    Button continueButton, cancelButton;
    WebView webView;
    ImageButton retryButton;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()){
            case R.id.continue_button:
                Realm.getDefaultInstance().executeTransaction(realm -> realm.where(OrganiserApplicationData.class).findFirst().grantedRequests.add("PrivacyPolicy"));
                Intent intent = new Intent(PrivacyPolicyActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
                break;
            case R.id.cancel_continue_button:
                finish();
                break;
            case R.id.retry_button_in_privacy_policy:
                if (isConnectedToInternet()) {
                    retryButton.setVisibility(View.INVISIBLE);
                    continueButton.setVisibility(View.VISIBLE);
                    webView.setWebViewClient(new PrivacyPolicyWebViewClient());
                    webView.getSettings().setJavaScriptEnabled(true);
                    webView.loadUrl("https://sites.google.com/view/organiser-privacy-policy/%D0%B3%D0%BB%D0%B0%D0%B2%D0%BD%D0%B0%D1%8F-%D1%81%D1%82%D1%80%D0%B0%D0%BD%D0%B8%D1%86%D0%B0");
                } else {
                    Toast.makeText(this, R.string.NoInnternetConnectionString, Toast.LENGTH_LONG).show();
                    Toast.makeText(this, R.string.ConnectToInternetAndTryAgain, Toast.LENGTH_LONG).show();
                }
                break;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);
        cancelButton = findViewById(R.id.cancel_continue_button);
        continueButton = findViewById(R.id.continue_button);
        webView = findViewById(R.id.web_view_in_privacy_policy);
        retryButton = findViewById(R.id.retry_button_in_privacy_policy);
        cancelButton.setOnClickListener(onClickListener);
        continueButton.setOnClickListener(onClickListener);
        retryButton.setOnClickListener(onClickListener);
        if (isConnectedToInternet()) {
            retryButton.setVisibility(View.INVISIBLE);
            webView.setWebViewClient(new PrivacyPolicyWebViewClient());
            webView.getSettings().setJavaScriptEnabled(true);
            webView.loadUrl("https://sites.google.com/view/organiser-privacy-policy/%D0%B3%D0%BB%D0%B0%D0%B2%D0%BD%D0%B0%D1%8F-%D1%81%D1%82%D1%80%D0%B0%D0%BD%D0%B8%D1%86%D0%B0");
        } else {
            continueButton.setVisibility(View.INVISIBLE);
            retryButton.setVisibility(View.VISIBLE);
            Toast.makeText(this, R.string.NoInnternetConnectionString, Toast.LENGTH_LONG).show();
            Toast.makeText(this, R.string.ConnectToInternetAndTryAgain, Toast.LENGTH_LONG).show();
        }
    }

    public boolean isConnectedToInternet () {
        ConnectivityManager cm = (ConnectivityManager) PrivacyPolicyActivity.this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()) {
            return true;
        }
        netInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if (netInfo != null && netInfo.isConnected()) {
            return true;
        }
        netInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        if (netInfo != null && netInfo.isConnected()) {
            return true;
        }
        return false;
    }
}