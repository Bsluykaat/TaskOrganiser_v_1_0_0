package com.kerumitbsl.taskorganiser.functionalfragments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.kerumitbsl.taskorganiser.R;

import java.io.File;
import java.io.FileOutputStream;

public class PhotoFragment extends Fragment {
    File appropriateFile;
    RelativeLayout buttonLayout;
    TextView exceptionTextView;
    ImageView imageView;
    Bitmap appropriateBitmap;
    public String stringPath;
    View v;
    Thread thread = new Thread(new Runnable() {
        @Override
        public void run() {
            try {
                Matrix matrix = new Matrix();
                matrix.postScale(0.7f, 0.7f);
                Bitmap bitmap = Bitmap.createBitmap(appropriateBitmap, 0, 0, appropriateBitmap.getWidth(), appropriateBitmap.getHeight(), matrix, true);
                imageView = v.findViewById(R.id.image_view_in_photo_fragment);
                imageView.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_photo, container, false);
        Initialization();
        Valuation();
        v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.appearing));
        return v;
    }

    void Initialization() {
        buttonLayout = v.findViewById(R.id.photo_fragment_button_layout);
        exceptionTextView = v.findViewById(R.id.exception_text_view_in_photo_fragment);
    }

    void Valuation() {
        try {
            appropriateFile = new File(stringPath);
            if (appropriateFile.exists()) {
                appropriateBitmap = BitmapFactory.decodeFile(stringPath);
                thread.start();
                exceptionTextView.setVisibility(View.INVISIBLE);
            } else {
                exceptionTextView.setText(R.string.PHOTOISABSENTstring);
                throw new Exception("File of photo has been deleted or moved!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}