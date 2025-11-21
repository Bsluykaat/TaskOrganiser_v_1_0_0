package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.SubtaskDataContainer;
import com.kerumitbsl.taskorganiser.interfaces.Switch;

public class SubtaskFragment extends Fragment {
    long interval;
    Switch aSwitch;
    boolean checkIfComplete, checkIfUncomplete;
    public boolean deleted = false;
    FrameLayout mainLayout;
    private View.OnClickListener onClickListener;
    private float rawStartOfEvent, startXOfEvent, startXofSubtask;
    public SubtaskDataContainer subtaskDataContainer;
    private View.OnTouchListener swipeListener;
    TextView text;
    View v;
    private Vibrator vibrator;
    RelativeLayout visibleLayout;

    @Override
    public void onAttach(@NonNull Context context) {
        if (!deleted) {
            aSwitch = (Switch) getParentFragment().getParentFragment();
        }
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_subtask, container, false);
        Initialization();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    protected void Initialization() {
        mainLayout = v.findViewById(R.id.subtask_main_layout);
        text = v.findViewById(R.id.subtask_text_view);
        visibleLayout = v.findViewById(R.id.subtask_visible_layout);
        vibrator = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
        swipeListener = (v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (!deleted) {
                        aSwitch.onUsing(false);
                    }
                    startXOfEvent = event.getX();
                    rawStartOfEvent = event.getRawX();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (event.getRawX() - rawStartOfEvent > 210) {
                        if (!checkIfComplete) {
                            makeVibrations(true);
                            checkIfComplete = true;
                        }
                    } else if (event.getRawX() - rawStartOfEvent < -210) {
                        if (!checkIfUncomplete) {
                            makeVibrations(false);
                            checkIfUncomplete = true;
                        }
                    } else {
                        checkIfComplete = false;
                        checkIfUncomplete = false;
                        v.setX(v.getX() + (event.getX() - startXOfEvent));
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    v.setX(startXofSubtask);
                    break;
            }
            return false;
        };
        onClickListener = v -> {
            if (210 + interval > System.currentTimeMillis()) {
                if (vibrator.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= 26) {
                        VibrationEffect vibrationEffect = VibrationEffect.createOneShot(160, -1);
                        vibrator.vibrate(vibrationEffect);
                    } else {
                        long[] pattern = new long[]{0, 160};
                        vibrator.vibrate(pattern, -1);
                    }
                }
                subtaskDataContainer.getRealm().executeTransaction(realm -> subtaskDataContainer.typeOfShape = (byte) 0);
                visibleLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_black_frame_transparent, null));
                text.setTextColor(getActivity().getResources().getColor(R.color.Accent));
                interval = 0;
            } else {
                interval = System.currentTimeMillis();
            }
        };
    }

    protected void Valuation() {
        startXofSubtask = mainLayout.getX();
        text.setText(subtaskDataContainer.textOfSubtask);
        if (!deleted) {
            mainLayout.setOnTouchListener(swipeListener);
            mainLayout.setOnClickListener(onClickListener);
        }
        if (subtaskDataContainer.typeOfShape == 0) {
            visibleLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_black_frame_transparent, null));
            text.setTextColor(getActivity().getResources().getColor(R.color.Accent));
        } else if (subtaskDataContainer.typeOfShape == 1) {
            visibleLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_green_frame_transparent, null));
            text.setTextColor(getActivity().getResources().getColor(R.color.green));
        } else if (subtaskDataContainer.typeOfShape == 2) {
            visibleLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_red_frame_transparent, null));
            text.setTextColor(getActivity().getResources().getColor(R.color.red));
        }
    }

    private void makeVibrations(boolean completeOrUncomplete) {
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 26) {
                VibrationEffect vibrationEffect;
                if (completeOrUncomplete) {
                    vibrationEffect = VibrationEffect.createOneShot(70, -1);
                } else {
                    vibrationEffect = VibrationEffect.createWaveform(new long[]{0, 70, 70, 50}, -1);
                }
                vibrator.vibrate(vibrationEffect);
            } else {
                long[] pattern;
                if (completeOrUncomplete) {
                    pattern = new long[]{0, 70};
                } else {
                    pattern = new long[]{0L, 70, 50, 70};
                }
                vibrator.vibrate(pattern, -1);
            }
        }
        if (completeOrUncomplete) {
            subtaskDataContainer.getRealm().executeTransaction(realm -> subtaskDataContainer.typeOfShape = (byte) 1);
            visibleLayout.setBackground(ResourcesCompat.getDrawable(getResources(),R.drawable.subtask_shape_green_frame_transparent, null));
            text.setTextColor(getActivity().getResources().getColor(R.color.green));
        } else {
            subtaskDataContainer.getRealm().executeTransaction(realm -> subtaskDataContainer.typeOfShape = (byte) 2);
            visibleLayout.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.subtask_shape_red_frame_transparent, null));
            text.setTextColor(getActivity().getResources().getColor(R.color.red));
        }
    }
}