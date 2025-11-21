package com.kerumitbsl.taskorganiser.pickers;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.PictureDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.interfaces.CounterListener;
import com.kerumitbsl.taskorganiser.mainfragments.CounterFragment;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class PicturePicker extends AppCompatActivity implements CounterListener {
    RelativeLayout chooseFromGalleryButton, makePhotoButton;
    SimpleDateFormat dateFormatForNaming = new SimpleDateFormat("yyyyMMdd_kkmmss");
    String pathForPhoto;
    File photoStorage;
    View.OnClickListener listener = v -> {
        switch (v.getId()) {
            case R.id.button_choose_from_gallery:
                Intent intent = new Intent("android.intent.action.PICK");
                intent.setType("image/");
                startActivityForResult(intent, 23);
                break;
            case R.id.button_make_photo:
                try {
                    PhotoAdding();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
    };

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case 23:
                    galleryResolving(data);
                    break;
                case 25:
                    /*File appropriateFile = new File(pathForPhoto);
                    Bitmap appropriateBitmap = BitmapFactory.decodeFile(pathForPhoto);
                    Matrix matrix = new Matrix();
                    matrix.preRotate(90);
                    FileOutputStream fileOutputStream = null;
                    try {
                        fileOutputStream = new FileOutputStream(appropriateFile);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }
                    Bitmap bitmap = Bitmap.createBitmap(appropriateBitmap, 0, 0, appropriateBitmap.getWidth(), appropriateBitmap.getHeight(), matrix, true);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
                    try {
                        fileOutputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }*/
                    Intent intent = new Intent();
                    intent.putExtra("pathOfThePicture", pathForPhoto);
                    setResult(RESULT_OK, intent);
                    finish();
                    break;
            }
        } else {
            try {
                new File(pathForPhoto).delete();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_picture_picker);
        photoStorage = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        chooseFromGalleryButton = findViewById(R.id.button_choose_from_gallery);
        makePhotoButton = findViewById(R.id.button_make_photo);
        chooseFromGalleryButton.setOnClickListener(listener);
        makePhotoButton.setOnClickListener(listener);
    }

    @SuppressLint("QueryPermissionsNeeded")
    void PhotoAdding() throws IOException {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            File file = File.createTempFile("organiser_" + dateFormatForNaming.format(Calendar.getInstance().getTime()), ".jpg", photoStorage);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(this, "com.kerumitbsl.android.taskorganiser", file));
            pathForPhoto = file.getAbsolutePath();
            startActivityForResult(intent, 25);
        } else {
            Toast.makeText(this, R.string.CameraIsAbsent, Toast.LENGTH_LONG).show();
        }
    }

    void galleryResolving(Intent data) {
        Intent intent = new Intent();
        String string = "organiser_" + dateFormatForNaming.format(Calendar.getInstance().getTime());
        try {
            /*String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = managedQuery(data.getData(), projection, null, null, null);
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            File file1 = new File(data.getData().getPath());
            Toast.makeText(PicturePicker.this, String.valueOf(file1.length()), Toast.LENGTH_SHORT).show();*/

            File file = File.createTempFile(string, ".jpg", photoStorage);
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            InputStream inputStream = getContentResolver().openInputStream(data.getData());
            Bitmap appropriateBitmap = BitmapFactory.decodeStream(inputStream);
            Matrix matrix = new Matrix();
            matrix.preRotate(90);
            Bitmap bitmap = Bitmap.createBitmap(appropriateBitmap, 0, 0, appropriateBitmap.getWidth(), appropriateBitmap.getHeight(), matrix, true);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
            inputStream.close();
            fileOutputStream.close();
            try {
                fileOutputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            intent.putExtra("pathOfThePicture", file.getAbsolutePath());
        } catch (Exception iOException) {
            iOException.printStackTrace();
        }
        intent.setFlags(data.getFlags());
        setResult(RESULT_OK, intent);
        finish();
    }

    @Override
    public void onCounterDelete(CounterFragment counterFragment) {

    }

    @Override
    public void onCounterDone(CounterFragment counterFragment) {

    }

    @Override
    public void onCounterEdit(CounterFragment counterFragment) {

    }

    @Override
    public void onCounterUnDone(CounterFragment counterFragment) {

    }
}