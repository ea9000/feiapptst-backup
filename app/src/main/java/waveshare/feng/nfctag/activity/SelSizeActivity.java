package waveshare.feng.nfctag.activity;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.NfcAdapter;
import android.nfc.tech.NfcA;
import android.os.Bundle;
import android.os.Parcelable;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;

import waveshare.feng.nfctag.R;

public class SelSizeActivity extends AppCompatActivity{
    public int size_flag=0;
    //上次按下返回键的系统时间
    private long lastBackTime = 0;
    //当前按下返回键的系统时间
    private long currentBackTime = 0;
    Bundle bundle=new Bundle();

    NfcAdapter pNfcAdapter;
    PendingIntent pNfcPendingIntent;
    public static String[][] TECHLISTS; //NFC技术列表
    public static IntentFilter[] FILTERS; //过滤器
    Log log;
    static {

        System.loadLibrary("NativeImageProcessor");
        //System.loadLibrary("native-imlib");

        TECHLISTS = new String[][]{{NfcA.class.getName()}};
        FILTERS = new IntentFilter[]{new IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)};
    }
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sel_size);
        setTitle(R.string.select_size);

        pNfcAdapter = NfcAdapter.getDefaultAdapter(this);

        //pNfcPendingIntent = PendingIntent.getActivity(this, 0,
        //        new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), 0);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            pNfcPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            pNfcPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_ONE_SHOT);
        }


    }
    @Override
    protected void onResume() {
        super.onResume();
        pNfcAdapter.enableForegroundDispatch(this, pNfcPendingIntent, FILTERS, TECHLISTS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        pNfcAdapter.disableForegroundDispatch(this);
    }
    @Override
    protected void onNewIntent(final Intent intent) {
        super.onNewIntent(intent);
        Parcelable detectedTag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        //Looper.prepare();
        Toast.makeText(SelSizeActivity.this, R.string.Choose_e_Paper_model, Toast.LENGTH_SHORT).show();
        //Looper.loop();
    }


    public void onClick_btn213(View view) {
        size_flag=1;
        //finish();
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        startActivity(intent);
    }
    public void onClick_btn29(View view) {
        size_flag=2;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }
    public void onClick_btn42(View view) {
        size_flag=3;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }
    public void onClick_btn75(View view) {
        size_flag=4;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this, MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }
    public void onClick_btn75HD(View view) {
        size_flag=5;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }

    public void onClick_btn27(View view) {
        size_flag=6;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }

    public void onClick_btn29B(View view) {//2.9B
        size_flag=7;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }

    public void onClick_btn154B(View view) {//1.54B
        size_flag=8;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }

    public void onClick_btn154Y(View view) {//1.54Y
        size_flag=10;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }

    public void onClick_btn42B(View view) {//4.2B  V2  V1没有使用   直接V2
        size_flag=9;
        bundle.putInt("size",size_flag);
        Intent intent=new Intent(SelSizeActivity.this,MainActivity.class);
        intent.putExtras(bundle);
        //finish();
        startActivity(intent);
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        //捕获返回键按下的事件
        if(keyCode == KeyEvent.KEYCODE_BACK){
            //获取当前系统时间的毫秒数
            currentBackTime = System.currentTimeMillis();
            //比较上次按下返回键和当前按下返回键的时间差，如果大于2秒，则提示再按一次退出
            if(currentBackTime - lastBackTime > 2 * 1000){
                Toast.makeText(this, this.getText(R.string.Exit_presentation), Toast.LENGTH_SHORT).show();
                lastBackTime = currentBackTime;
            }else{ //如果两次按下的时间差小于2秒，则退出程序
                finish();
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
