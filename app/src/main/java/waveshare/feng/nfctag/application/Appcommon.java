package waveshare.feng.nfctag.application;

/**
 * Created by CD_Chen on 2018/9/25.
 */

import android.app.Application;
import android.content.Intent;
import android.graphics.Bitmap;

import waveshare.feng.nfctag.activity.WelcomeActivity;

public class Appcommon extends Application{
    public static final int REQUEST_GALLERY_CODE=1;


    private Bitmap mBitmap;
    public Bitmap getBitmap()
    {
        return  mBitmap;
    }
    public  void  setBitmap(Bitmap bitmap)
    {
        this.mBitmap  =  bitmap;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        SetOrGetInfo.init(getApplicationContext());

    }

}
