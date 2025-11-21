package com.kerumitbsl.taskorganiser.functionalfragments;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.functionalclasses.AnimsAndConsts;
import com.kerumitbsl.taskorganiser.interfaces.PhotoListener;

import java.io.File;
import java.io.FileOutputStream;

public class EditablePhotoFragment extends Fragment {
    Bitmap appropriateBitmap;
    File appropriateFile;
    public RelativeLayout buttonLayout;
    ImageButton deleteButton, rotateButton;
    TextView exceptionTextView;
    ImageView imageView;
    View.OnClickListener listener;
    public FrameLayout mainLayout;
    PhotoListener photoListener;
    public String stringPath;
    View view;
    Thread thread = new Thread(new Runnable() {
        @Override
        public void run() {
            try {
                Matrix matrix = new Matrix();
                matrix.postScale(0.7f, 0.7f);
                Bitmap bitmap = Bitmap.createBitmap(appropriateBitmap, 0, 0, appropriateBitmap.getWidth(), appropriateBitmap.getHeight(), matrix, true);
                /*Matrix secondMatrix = new Matrix();
                secondMatrix.postScale(5.0f, 5.0f);
                Bitmap secondBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), secondMatrix, true);*/
                imageView = view.findViewById(R.id.image_view_in_editable_photo_fragment);
                imageView.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    });

    @Override
    public void onAttach(@NonNull Context context) {
        photoListener = (PhotoListener) getActivity();
        super.onAttach(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_editable_photo, container, false);
        Initialization();
        Valuation();
        return view;
    }

    void Initialization() {
        imageView = view.findViewById(R.id.image_view_in_editable_photo_fragment);
        mainLayout = view.findViewById(R.id.editable_photo_fragment_main_layout);
        buttonLayout = view.findViewById(R.id.editable_photo_fragment_button_layout);
        deleteButton = view.findViewById(R.id.delete_button_in_editable_photo_fragment);
        exceptionTextView = view.findViewById(R.id.exception_text_view_in_editable_photo_fragment);
        rotateButton = view.findViewById(R.id.rotate_button_in_editable_photo_fragment);
        listener = v -> {
            switch (v.getId()) {
                case R.id.delete_button_in_editable_photo_fragment:
                    AnimsAndConsts.photoDisappear(mainLayout, photoListener, getContext(), EditablePhotoFragment.this);
                    break;
                case R.id.rotate_button_in_editable_photo_fragment:
                    try {
                        Matrix matrix = new Matrix();
                        matrix.preRotate(90);
                        FileOutputStream fileOutputStream = new FileOutputStream(appropriateFile);
                        appropriateBitmap = Bitmap.createBitmap(appropriateBitmap, 0, 0, appropriateBitmap.getWidth(), appropriateBitmap.getHeight(), matrix, true);
                        appropriateBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
                        imageView = view.findViewById(R.id.image_view_in_editable_photo_fragment);
                        imageView.setImageBitmap(appropriateBitmap);
                        fileOutputStream.close();
                    } catch (Exception iOException) {
                        iOException.printStackTrace();
                        Toast.makeText(getContext(), "oops", Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        };
    }

    void Valuation() {
        try {
            appropriateFile = new File(stringPath);
            if (appropriateFile.exists()) {
                appropriateBitmap = BitmapFactory.decodeFile(stringPath);
                thread.start();
                Toast.makeText(getContext(), String.valueOf(appropriateBitmap.getHeight()), Toast.LENGTH_SHORT).show();
                Toast.makeText(getContext(), String.valueOf(appropriateBitmap.getWidth()), Toast.LENGTH_SHORT).show();
                exceptionTextView.setVisibility(View.INVISIBLE);
            } else {
                exceptionTextView.setText(R.string.PHOTOISABSENTstring);
                throw new Exception("File of photo has been deleted or moved!");
            }
            deleteButton.setOnClickListener(listener);
            rotateButton.setOnClickListener(listener);
        } catch (Exception e) {
            e.printStackTrace();
            deleteButton.setOnClickListener(listener);
            rotateButton.setVisibility(View.INVISIBLE);
        }

    }
}