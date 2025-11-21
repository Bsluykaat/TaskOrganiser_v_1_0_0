package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.RelativeLayout;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.interfaces.SubtaskListener;

public class EditableSubtaskFragment extends Fragment {
    ImageButton deleteButton;
    SubtaskListener listener;
    public FrameLayout mainLayout;
    public String textValue;
    public EditText editText;
    RelativeLayout relativeLayout;
    View v;

    @Override
    public void onAttach(@NonNull Context context) {
        listener = (SubtaskListener) getActivity();
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_editable_subtask, container, false);
        Initialization();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    protected void Initialization() {
        deleteButton = v.findViewById(R.id.delete_button_in_editable_subtask_fragment);
        mainLayout = v.findViewById(R.id.editable_subtask_fragment_main_layout);
        editText = v.findViewById(R.id.editable_subtask_fragment_edit_text);
        relativeLayout = v.findViewById(R.id.editable_subtask_fragment_relative_layout);
    }

    protected void Valuation() {
        deleteButton.setOnClickListener(v -> AnimsAndConsts.subtaskDisappear(mainLayout, listener, getContext(), EditableSubtaskFragment.this));
        editText.setText(textValue);
        if ((getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES) {
            relativeLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_tomato_red_frame_transparent, null));
        }
    }
}