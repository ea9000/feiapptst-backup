package waveshare.feng.nfctag.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ImageView;

import waveshare.feng.nfctag.R;

public class ShowPicActivity extends AppCompatActivity {
    ImageView iv_show;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_pic);
        iv_show=findViewById(R.id.iv_show);
        Intent intent=getIntent();
        String path=intent.getStringExtra("path");
        Bitmap bmp= BitmapFactory.decodeFile(path);
        iv_show.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iv_show.setImageBitmap(bmp);


    }
}
