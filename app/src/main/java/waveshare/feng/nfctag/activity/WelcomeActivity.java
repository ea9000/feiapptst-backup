package waveshare.feng.nfctag.activity;

import android.content.Intent;
import android.os.Handler;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import waveshare.feng.nfctag.R;
import waveshare.feng.nfctag.adapter.ViewPagerAdapter;

public class WelcomeActivity extends AppCompatActivity {
    ViewPager vp_welcome;
    List<Integer> vp_list;
    Button bt_toMainActivity;
    private List<View>dots;

    private int oldPosition = 0;// 记录上一次点的位置
    private int currentItem; // 当前页面
    private int recLen = 5;//跳过倒计时提示5秒
    Timer timer = new Timer();
    TextView tv_time;
    boolean flag;
    private static int TOMAINACTIVITY=101;
    Handler handler;
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_welcome);

        //flag=SetOrGetInfo.getInstance().getFirstOpen(WelcomeActivity.this,"first");

        flag=false;
        if(flag){
            Intent intent=new Intent(WelcomeActivity.this,SelSizeActivity.class);
            startActivityForResult(intent,TOMAINACTIVITY);
            //startActivity(intent);
        }
        dots = new ArrayList<View>();
        vp_welcome=findViewById(R.id.vp_welcome);
        bt_toMainActivity=findViewById(R.id.bt_toMainActivity);
        bt_toMainActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(WelcomeActivity.this,SelSizeActivity.class);
                startActivityForResult(intent,TOMAINACTIVITY);
                finish();
                if (runnable != null) {
                    handler.removeCallbacks(runnable);
                    Log.v("TOMAINACTIVITY","执行了");
                }
            }
        });
        tv_time=findViewById(R.id.tv_time);
        vp_list=new ArrayList<>();
       // vp_list.add(R.drawable.welcome1en);
       // vp_list.add(R.drawable.welcome2en);
       // vp_list.add(R.drawable.welcome3en);
       // vp_list.add(R.drawable.welcome4en);
        vp_list.add(R.drawable.welcomeen);
        vp_list.add(R.drawable.welcome2en);
        vp_list.add(R.drawable.welcome3en);
        vp_list.add(R.drawable.welcome4en) ;
        dots.add(findViewById(R.id.dot_1));
        dots.add(findViewById(R.id.dot_2));
        dots.add(findViewById(R.id.dot_3));
       dots.add(findViewById(R.id.dot_4));
        dots.get(0).setBackgroundResource(R.drawable.bgpoint1);

        handler = new Handler();

        ViewPagerAdapter vpaddpter=new ViewPagerAdapter(this,vp_list);
        vp_welcome.setAdapter(vpaddpter);
        vp_welcome.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {


            }

            @Override
            public void onPageSelected(int position) {
                dots.get(oldPosition).setBackgroundResource(R.drawable.bgpoint0);
                dots.get(position).setBackgroundResource(R.drawable.bgpoint1);
                oldPosition = position;
                currentItem = position;
                if(position==3){
                    bt_toMainActivity.setVisibility(View.VISIBLE);
                    tv_time.setVisibility(View.VISIBLE);
                    handler.postDelayed(runnable=new Runnable() {
                        @Override
                        public void run() {
                            Intent intent=new Intent(WelcomeActivity.this,SelSizeActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    }, 5000);//延迟5S后发送handler信息
                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            runOnUiThread(new Runnable() { // UI thread
                                @Override
                                public void run() {
                                    recLen--;
                                    tv_time.setText(recLen+"");
                                    if (recLen < 0) {
                                        //timer.cancel();
                                        timer.purge();
                                        tv_time.setVisibility(View.GONE);//倒计时到0隐藏字体
                                    }
                                }
                            });

                        }
                    }, 1000, 1000);//等待时间一秒，停顿时间一秒


                }else{
                    bt_toMainActivity.setVisibility(View.INVISIBLE);
                }

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });


    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==TOMAINACTIVITY){

            Log.v("TOMAINACTIVITY","返回");
            finish();
        }
    }
}
