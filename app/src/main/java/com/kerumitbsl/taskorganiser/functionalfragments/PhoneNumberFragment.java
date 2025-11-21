package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.kerumitbsl.taskorganiser.R;

public class PhoneNumberFragment extends Fragment {
    View v;
    TextView numberTextView;
    ImageButton makeCallButton, copyButton;
    public String numberItself;
    View.OnClickListener onClickListener;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_phone_number, container, false);
        Initialisation();
        Valuation();
        return v;
    }

    void Initialisation() {
        numberTextView = v.findViewById(R.id.number_text_view);
        makeCallButton = v.findViewById(R.id.make_call_button);
        copyButton = v.findViewById(R.id.copy_number_button);
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.make_call_button:
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + numberItself));
                    startActivity(intent);
                    break;
                case R.id.copy_number_button:
                    ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("copied number", numberItself);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(getContext(), R.string.COPIEDstring, Toast.LENGTH_SHORT).show();
                    break;
            }
        };
    }

    void Valuation() {
        numberTextView.setText(numberItself);
        makeCallButton.setOnClickListener(onClickListener);
        copyButton.setOnClickListener(onClickListener);
    }
}