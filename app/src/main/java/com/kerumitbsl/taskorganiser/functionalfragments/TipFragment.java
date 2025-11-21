package com.kerumitbsl.taskorganiser.functionalfragments;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.Bundle;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;

import io.realm.Realm;
import io.realm.RealmObject;

public class TipFragment extends Fragment {
    TextView tipText;
    Button notedButton;
    ImageView endImageView, startImageView;
    ConstraintLayout mainLayout;
    Bitmap arrowBitmap;
    View v;
    String position, type;
    boolean leftOrRight;
    int textSourceId;
    OrganiserApplicationData organiserApplicationData;

    public TipFragment(String position, String type, OrganiserApplicationData organiserApplicationData, boolean leftOrRight, int textSourceId) {
        this.position = position;
        this.type = type;
        this.leftOrRight = leftOrRight;
        this.textSourceId = textSourceId;
        this.organiserApplicationData = organiserApplicationData;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_tip, container, false);
        Initialisation();
        Valuation();
        return v;
    }
    void Initialisation() {
        tipText = v.findViewById(R.id.tip_text_view);
        notedButton = v.findViewById(R.id.noted_button);
        endImageView = v.findViewById(R.id.end_tip_arrow);
        startImageView = v.findViewById(R.id.start_tip_arrow);
        mainLayout = v.findViewById(R.id.tip_fragment_main_layout);
    }
    void Valuation() {
        tipText.setText(textSourceId);
        arrowBitmap = AnimsAndConsts.getBitmapFromVectorDrawable(getContext(), R.drawable.ic_action_arrow);
        if (arrowBitmap != null) {
            Matrix matrix = new Matrix();
            switch (position) {
                case "top":
                    matrix.setRotate(-90);
                    Bitmap topBitmap = Bitmap.createBitmap(arrowBitmap, 0, 0, arrowBitmap.getWidth(), arrowBitmap.getHeight(), matrix, true);
                    if (leftOrRight) {
                        startImageView.setVisibility(View.GONE);
                        endImageView.setImageBitmap(topBitmap);
                    } else {
                        endImageView.setVisibility(View.GONE);
                        startImageView.setImageBitmap(topBitmap);
                    }
                    break;
                case "end":
                    if (leftOrRight) {
                        startImageView.setVisibility(View.GONE);
                        endImageView.setImageBitmap(arrowBitmap);
                    } else {
                        endImageView.setVisibility(View.GONE);
                        startImageView.setImageBitmap(arrowBitmap);
                    }
                    break;
                case "bottom":
                    matrix.setRotate(90);
                    Bitmap bottomBitmap = Bitmap.createBitmap(arrowBitmap, 0, 0, arrowBitmap.getWidth(), arrowBitmap.getHeight(), matrix, true);
                    if (leftOrRight) {
                        startImageView.setVisibility(View.GONE);
                        endImageView.setImageBitmap(bottomBitmap);
                    } else {
                        endImageView.setVisibility(View.GONE);
                        startImageView.setImageBitmap(bottomBitmap);
                    }
                    break;
                case "start":
                    matrix.setRotate(180);
                    Bitmap startBitmap = Bitmap.createBitmap(arrowBitmap, 0, 0, arrowBitmap.getWidth(), arrowBitmap.getHeight(), matrix, true);
                    if (leftOrRight) {
                        startImageView.setVisibility(View.GONE);
                        endImageView.setImageBitmap(startBitmap);
                    } else {
                        endImageView.setVisibility(View.GONE);
                        startImageView.setImageBitmap(startBitmap);
                    }
                    break;
                case "none":
                    startImageView.setVisibility(View.GONE);
                    endImageView.setVisibility(View.GONE);
                    break;
            }
        } else {
            startImageView.setVisibility(View.GONE);
            endImageView.setVisibility(View.GONE);
        }
        notedButton.setOnClickListener(view -> {
            FragmentManager fragmentManager = getParentFragmentManager();
            AnimsAndConsts.tipDisappear(mainLayout, getContext(), TipFragment.this, fragmentManager);
            organiserApplicationData.getRealm().executeTransaction(new Realm.Transaction() {
                @Override
                public void execute(Realm realm) {
                    organiserApplicationData.viewedTips.add(type);
                }
            });
        });
    }
}