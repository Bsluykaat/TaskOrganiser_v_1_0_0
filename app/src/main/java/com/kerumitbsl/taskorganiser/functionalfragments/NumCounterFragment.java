package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.NumCounterDataContainer;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.interfaces.NumCounterListener;
import com.kerumitbsl.taskorganiser.pickers.NumValuePicker;
import com.kerumitbsl.taskorganiser.pickers.StringValuePicker;

import io.realm.Realm;

import static android.app.Activity.RESULT_OK;

public class NumCounterFragment extends Fragment {
    ConstraintLayout controlPanel;
    TextView countTextView, nameTextView, valueGetterTextView;
    Button decreaseForFiveButton, decreaseForHundredButton, decreaseForOneButton,
            decreaseForTenButton, decreaseForThousandButton, increaseForFiveButton,
            increaseForHundredButton, increaseForOneButton, increaseForTenButton,
            increaseForThousandButton, mainDecreaseButton, mainIncreaseButton;
    public boolean deleted = false;
    ImageButton expandCollapseButton, deleteButton;
    boolean expandOrCollapse = true;
    public FrameLayout mainLayout;
    public NumCounterDataContainer numCounterDataContainer;
    NumCounterListener numCounterListener;
    View.OnClickListener onClickListener;
    Animation rotateAnim, rotateBackAnim;
    View v;
    ActivityResultContracts.StartActivityForResult forResult = new ActivityResultContracts.StartActivityForResult();
    ActivityResultLauncher<Intent> changeNameRequest = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                Realm.getDefaultInstance().beginTransaction();
                numCounterDataContainer.nameOfCounter = result.getData().getStringExtra("newStringValue");
                Realm.getDefaultInstance().commitTransaction();
                Valuation();
            }
        }
    }), newVariableRequest = registerForActivityResult(forResult, new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                Realm.getDefaultInstance().beginTransaction();
                numCounterDataContainer.variable = result.getData().getIntExtra("newNumValue", 0);
                numCounterDataContainer.anotherVariable = result.getData().getIntExtra("newNumValue", 0);
                Realm.getDefaultInstance().commitTransaction();
                valueGetterTextView.setText(String.valueOf(result.getData().getIntExtra("newNumValue", 0)));
                Valuation();
            }
        }
    });

    @Override
    public void onAttach(@NonNull Context context) {
        if (!deleted) {
            numCounterListener = (NumCounterListener) getParentFragment();
        }
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_num_counter, container, false);
        Initialisation();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    void Initialisation() {
        expandCollapseButton = v.findViewById(R.id.expand_button_in_num_counter);
        controlPanel = v.findViewById(R.id.control_panel_in_num_counter);
        rotateAnim = AnimationUtils.loadAnimation(getContext(), R.anim.rotating);
        deleteButton = v.findViewById(R.id.button_delete_in_num_counter);
        rotateBackAnim = AnimationUtils.loadAnimation(getContext(), R.anim.rotating_back);
        mainLayout = v.findViewById(R.id.num_counter_main_layout);
        countTextView = v.findViewById(R.id.main_count_text_view);
        nameTextView = v.findViewById(R.id.name_text_view_in_num_counter);
        valueGetterTextView = v.findViewById(R.id.another_variable_picker);
        mainDecreaseButton = v.findViewById(R.id.decrement_button_in_num_counter);
        mainIncreaseButton = v.findViewById(R.id.increment_button_in_num_counter);
        increaseForOneButton = v.findViewById(R.id.button_increase_for_1_in_num_counter);
        increaseForFiveButton = v.findViewById(R.id.button_increase_for_5_in_num_counter);
        increaseForTenButton = v.findViewById(R.id.button_increase_for_10_in_num_counter);
        increaseForHundredButton = v.findViewById(R.id.button_increase_for_100_in_num_counter);
        increaseForThousandButton = v.findViewById(R.id.button_increase_for_1000_in_num_counter);
        decreaseForOneButton = v.findViewById(R.id.button_decrease_for_1_in_num_counter);
        decreaseForFiveButton = v.findViewById(R.id.button_decrease_for_5_in_num_counter);
        decreaseForTenButton = v.findViewById(R.id.button_decrease_for_10_in_num_counter);
        decreaseForHundredButton = v.findViewById(R.id.button_decrease_for_100_in_num_counter);
        decreaseForThousandButton = v.findViewById(R.id.button_decrease_for_1000_in_num_counter);
        onClickListener = v -> {
            switch (v.getId()) {
                case R.id.name_text_view_in_num_counter:
                    Intent intent = new Intent(getContext(), StringValuePicker.class);
                    intent.putExtra("previousStringValue", nameTextView.getText().toString());
                    changeNameRequest.launch(intent);
                    break;
                case R.id.expand_button_in_num_counter: {
                    if (expandOrCollapse) {
                        AnimsAndConsts.expand(controlPanel);
                        expandCollapseButton.startAnimation(rotateAnim);
                    } else {
                        AnimsAndConsts.collapse(controlPanel);
                        expandCollapseButton.startAnimation(rotateBackAnim);
                    }
                    expandOrCollapse = !expandOrCollapse;
                    break;
                }
                case R.id.increment_button_in_num_counter: {
                    applyChanges(numCounterDataContainer.variable, true);
                    break;
                }
                case R.id.button_increase_for_1000_in_num_counter: {
                    applyChanges(1000, true);
                    break;
                }
                case R.id.button_increase_for_10_in_num_counter: {
                    applyChanges(10, true);
                    break;
                }
                case R.id.button_increase_for_1_in_num_counter: {
                    applyChanges(1, true);
                    break;
                }
                case R.id.button_increase_for_100_in_num_counter: {
                    applyChanges(100, true);
                    break;
                }
                case R.id.button_increase_for_5_in_num_counter: {
                    applyChanges(5, true);
                    break;
                }
                case R.id.button_delete_in_num_counter: {
                    AnimsAndConsts.numCounterDisappear(mainLayout, numCounterListener, getActivity(), NumCounterFragment.this);
                    break;
                }
                case R.id.decrement_button_in_num_counter: {
                    applyChanges(numCounterDataContainer.variable, false);
                    break;
                }
                case R.id.button_decrease_for_1000_in_num_counter: {
                    applyChanges(1000, false);
                    break;
                }
                case R.id.button_decrease_for_10_in_num_counter: {
                    applyChanges(10, false);
                    break;
                }
                case R.id.button_decrease_for_1_in_num_counter: {
                    applyChanges(1, false);
                    break;
                }
                case R.id.button_decrease_for_100_in_num_counter: {
                    applyChanges(100, false);
                    break;
                }
                case R.id.button_decrease_for_5_in_num_counter: {
                    applyChanges(5, false);
                    break;
                }
                case R.id.another_variable_picker:
                    Intent anotherValueIntent = new Intent(getContext(), NumValuePicker.class);
                    anotherValueIntent.putExtra("previousNumValue", numCounterDataContainer.anotherVariable);
                    newVariableRequest.launch(anotherValueIntent);
                    break;
            }
        };
    }

    void Valuation() {
        if (!deleted) {
            expandCollapseButton.setOnClickListener(onClickListener);
            deleteButton.setOnClickListener(onClickListener);
            mainDecreaseButton.setOnClickListener(onClickListener);
            mainIncreaseButton.setOnClickListener(onClickListener);
            increaseForOneButton.setOnClickListener(onClickListener);
            increaseForFiveButton.setOnClickListener(onClickListener);
            increaseForTenButton.setOnClickListener(onClickListener);
            increaseForHundredButton.setOnClickListener(onClickListener);
            increaseForThousandButton.setOnClickListener(onClickListener);
            decreaseForOneButton.setOnClickListener(onClickListener);
            decreaseForFiveButton.setOnClickListener(onClickListener);
            decreaseForTenButton.setOnClickListener(onClickListener);
            decreaseForHundredButton.setOnClickListener(onClickListener);
            decreaseForThousandButton.setOnClickListener(onClickListener);
            nameTextView.setOnClickListener(onClickListener);
            valueGetterTextView.setOnClickListener(onClickListener);
        } else {
            expandCollapseButton.setVisibility(View.GONE);
        }
        String string = "+".concat(String.valueOf(numCounterDataContainer.variable));
        String string2 = "-".concat(String.valueOf(numCounterDataContainer.variable));
        mainIncreaseButton.setText(string);
        mainDecreaseButton.setText(string2);
        countTextView.setText((CharSequence)String.valueOf(numCounterDataContainer.count));
        nameTextView.setText(numCounterDataContainer.nameOfCounter);
    }

    void applyChanges(int change, boolean bl) {
        Realm.getDefaultInstance().beginTransaction();
        if (bl) {
            numCounterDataContainer.count = numCounterDataContainer.count + change;
        } else {
            numCounterDataContainer.count = numCounterDataContainer.count - change;
        }
        numCounterDataContainer.variable = change;
        Realm.getDefaultInstance().commitTransaction();
        Valuation();
    }
}