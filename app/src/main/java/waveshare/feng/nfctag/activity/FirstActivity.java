package waveshare.feng.nfctag.activity;

import android.content.Intent;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.WindowManager;

import waveshare.feng.nfctag.R;
import waveshare.feng.nfctag.application.SetOrGetInfo;

public class FirstActivity extends AppCompatActivity {
    boolean flag;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_first);
        flag=SetOrGetInfo.getInstance().getFirstOpen(this,"first1111");

        Handler handler = new Handler();

        if(flag){
            Intent intent=new Intent(FirstActivity.this,WelcomeActivity.class);
            startActivity(intent);
            SetOrGetInfo.getInstance().setFirstOpen(this,"first1111",false);

           finish();
        }else{
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent intent=new Intent(FirstActivity.this,SelSizeActivity.class);
                    startActivity(intent);
                    finish();
                }
            },3000);

        }

    }
}
