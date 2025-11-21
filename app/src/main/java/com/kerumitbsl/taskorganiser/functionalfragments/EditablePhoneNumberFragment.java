package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.interfaces.PhoneNumberListener;

public class EditablePhoneNumberFragment extends Fragment {
    View v;
    public String number;
    public EditText numberEditText;
    ImageButton makeCallButton, deleteButton;
    View.OnClickListener onClickListener;
    PhoneNumberListener listener;
    public ConstraintLayout constraintLayout;
    public FrameLayout mainLayout;

    @Override
    public void onAttach(@NonNull Context context) {
        listener = (PhoneNumberListener) getActivity();
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_editable_phone_number, container, false);
        Initialisation();
        Valuation();
        return v;
    }

    void Initialisation() {
        numberEditText = v.findViewById(R.id.number_edit_text);
        makeCallButton = v.findViewById(R.id.make_call_button_in_editable);
        deleteButton = v.findViewById(R.id.delete_number_button);
        mainLayout = v.findViewById(R.id.editable_phone_number_fragment_main_layout);
        constraintLayout = v.findViewById(R.id.editable_phone_number_fragment_constraint_layout);
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.make_call_button_in_editable:
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + numberEditText.getText().toString()));
                    startActivity(intent);
                    break;
                case R.id.delete_number_button:
                    AnimsAndConsts.phoneNumberDisappear(mainLayout, listener, getContext(), EditablePhoneNumberFragment.this);
                    break;
            }
        };
    }

    void Valuation() {
        makeCallButton.setOnClickListener(onClickListener);
        deleteButton.setOnClickListener(onClickListener);
        numberEditText.setText(number);
        if ((getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES) {
            constraintLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_tomato_red_frame_transparent, null));
        }
    }
}