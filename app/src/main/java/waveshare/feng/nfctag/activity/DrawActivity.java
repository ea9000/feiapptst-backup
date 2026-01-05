package waveshare.feng.nfctag.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
//import android.widget.TextView;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;


import waveshare.feng.nfctag.application.Appcommon;
import waveshare.feng.nfctag.widget.DrawView;
import waveshare.feng.nfctag.R;


public class DrawActivity extends AppCompatActivity {
    private DrawView mDrawView;
    Bitmap bmp_edit;
    private static final int REQUEST_EXTERNAL_STORAGE = 1;
    private static String[] PERMISSIONS_STORAGE = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_draw);
        initView();
        verifyStoragePermissions(this);
    }

    public void initView() {
        mDrawView = (DrawView) findViewById(R.id.sketchpad);
        initbackground();
        initToolbar();
        //Intent sharebmp = new Intent();
        //String inbitmap = sharebmp.getStringExtra("inbmp");
    }

    private void initbackground() {
        Appcommon mappcommon = (Appcommon)getApplication();
        bmp_edit = mappcommon.getBitmap();
        bmp_edit = rotateBitmap(bmp_edit,270);
        Drawable drawable = new BitmapDrawable(getResources(),bmp_edit);
        mDrawView.setBackground(drawable);
    }

    private Bitmap rotateBitmap(Bitmap origin, float alpha) {
        if (origin == null) {
            return null;
        }
        int width = origin.getWidth();
        int height = origin.getHeight();
        Matrix matrix = new Matrix();
        matrix.setRotate(alpha);
        Bitmap newBM = Bitmap.createBitmap(origin, 0, 0, width, height, matrix, false);
        if (newBM.equals(origin)) {
            return newBM;
        }
        //origin.recycle();
        return newBM;
    }

    private void initToolbar() {
        findViewById(R.id.ll_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Intent intent=new Intent(DrawActivity.this, MainActivity.class);
                //startActivity(intent);
                finish();
            }
        });
        findViewById(R.id.ll_undo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mDrawView.undo();
            }
        });
        findViewById(R.id.ll_redo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mDrawView.redo();
            }
        });
        findViewById(R.id.ll_reset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mDrawView.clear();
            }
        });
        findViewById(R.id.ll_save).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Bitmap bm = mDrawView.buildBitmap();
                //Appcommon mappcommon = (Appcommon)getApplication();
                //mappcommon.setBitmap(bm);
            }
        });
        findViewById(R.id.ll_savetosd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Bitmap bm = mDrawView.buildBitmap();
                String savedFile = saveImage(bm, 100);
                if (savedFile != null) {
                    scanFile(DrawActivity.this, savedFile);
                    //mHandler.obtainMessage(MSG_SAVE_SUCCESS).sendToTarget();
                }else{
                    //mHandler.obtainMessage(MSG_SAVE_FAILED).sendToTarget();
                }
            }
        });
    }

    public static void verifyStoragePermissions(Activity activity) {
        // Check if we have write permission
        int permission = ActivityCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (permission != PackageManager.PERMISSION_GRANTED) {
            // We don't have permission so prompt the user
            ActivityCompat.requestPermissions(
                    activity,
                    PERMISSIONS_STORAGE,
                    REQUEST_EXTERNAL_STORAGE
            );
        }
    }

    private static void scanFile(Context context, String filePath) {
        Intent scanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        scanIntent.setData(Uri.fromFile(new File(filePath)));
        context.sendBroadcast(scanIntent);
    }

    private static String saveImage(Bitmap bmp, int quality) {
        if (bmp == null) {
            return null;
        }

        File appDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        if (appDir == null) {
            return null;
        }
        String fileName = System.currentTimeMillis() + ".jpg";
        File file = new File(appDir, fileName);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, fos);
            fos.flush();
            return file.getAbsolutePath();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }
}
