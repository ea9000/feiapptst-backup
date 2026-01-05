package waveshare.feng.nfctag.activity;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.nfc.tech.NfcA;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import waveshare.feng.nfctag.R;

public class ChangePasswordActivity extends AppCompatActivity{
    //上次按下返回键的系统时间
    private long lastBackTime = 0;
    //当前按下返回键的系统时间
    private long currentBackTime = 0;
    Bundle bundle=new Bundle();
    private ImageView iv_back;
    AlertDialog.Builder dialog;
    IsoDep tntag;NfcA tntagQ;
    Tag detectedTag;
    byte[] TAG_ID;
    NfcAdapter pNfcAdapter;
    byte[] response;
    PendingIntent pNfcPendingIntent;
    public static String[][] TECHLISTS; //NFC技术列表
    public static IntentFilter[] FILTERS; //过滤器
    Log log;
    static {

        TECHLISTS = new String[][]{{NfcA.class.getName()}};
        FILTERS = new IntentFilter[]{new IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)};
    }
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
        iv_back=findViewById(R.id.iv_back);
        iv_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        pNfcAdapter = NfcAdapter.getDefaultAdapter(this);
        //pNfcPendingIntent = PendingIntent.getActivity(this, 0,
        //        new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), 0);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            pNfcPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            //pNfcPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_ONE_SHOT);
            pNfcPendingIntent = PendingIntent.getActivity(this, 0,
                            new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), 0);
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
    /*public void onSave(View view) {
        checkPass();
    }*/
    public void onBack(View view) {
        finish();
    }
    @Override
    protected void onNewIntent(final Intent intent) {
        super.onNewIntent(intent);
        detectedTag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        ChangePass();
    }

    private void ChangePass() {
        String password_str_old=((EditText)findViewById(R.id.password_old_edit)).getText().toString();
        String password_str_new=((EditText)findViewById(R.id.password_new_edit)).getText().toString();
        String password_str_match=((EditText)findViewById(R.id.password_new_again_edit)).getText().toString();
        if(!"".equals(password_str_old)&&!"".equals(password_str_new)&&!"".equals(password_str_match)&&password_str_old.length()>=4&&password_str_new.length()>=4&&password_str_match.length()>=4)
        {
            if(password_str_new.equals(password_str_match)) {
                int password_old_lenght = password_str_old.length();
                int password_new_lenght = password_str_new.length();
                char[] password_old_char = password_str_old.toCharArray();
                char[] password_new_char = password_str_new.toCharArray();
                byte[] password_old_byte = new byte[password_old_lenght];
                byte[] password_new_byte = new byte[password_new_lenght];
                for(int i=0;i<password_old_lenght;i++) {
                    password_old_byte[i] = (byte) password_old_char[i];
                }
                for(int i=0;i<password_new_lenght;i++) {
                    password_new_byte[i] = (byte) password_new_char[i];
                }

                if (detectedTag != null) {
                    String[] tech = detectedTag.getTechList();
                    if (detectedTag != null) {
                        final EPD_send  EPD_send = new EPD_send();
                        if (tech[0].equals("android.nfc.tech.IsoDep")) {
                            tntag = IsoDep.get(detectedTag);
                            //final EPD_send  EPD_send = new EPD_send();
                            EPD_send.Init_EPD(tntag);//初始化
                            switch (EPD_send.EPD_change_Password(password_old_byte,password_new_byte)){
                                case 1: Toast.makeText(ChangePasswordActivity.this, R.string.change_success,Toast.LENGTH_LONG).show(); break;
                                case 2: Toast.makeText(ChangePasswordActivity.this, R.string.old_password_error,Toast.LENGTH_LONG).show();break;
                                case 3: Toast.makeText(ChangePasswordActivity.this, R.string.Passwordless_firmware,Toast.LENGTH_LONG).show();break;
                                case -1: log.e("NFC "," IO错误"); break;
                            }
                        }
                        else
                        {
                            tntagQ = NfcA.get(detectedTag);
                            //final EPD_send  EPD_send = new EPD_send();
                            EPD_send.Init_EPD_Q(tntagQ);//初始化
                            switch (EPD_send.EPD_change_Password_Q(password_old_byte,password_new_byte)){
                                case 1: Toast.makeText(ChangePasswordActivity.this, R.string.change_success,Toast.LENGTH_LONG).show(); break;
                                case 2: Toast.makeText(ChangePasswordActivity.this, R.string.old_password_error,Toast.LENGTH_LONG).show();break;
                                case 3: Toast.makeText(ChangePasswordActivity.this, R.string.Passwordless_firmware,Toast.LENGTH_LONG).show();break;
                                case -1: log.e("NFC "," IO错误"); break;
                            }
                        }
                        //tntag = IsoDep.get(detectedTag);//NfcA.get(detectedTag);
                        //final EPD_send  EPD_send = new EPD_send();
                        //EPD_send.Init_EPD(tntag);//初始化


                    }
                }
            }
            else
            {
                Toast.makeText(ChangePasswordActivity.this, R.string.password_no_match,Toast.LENGTH_LONG).show();
            }
        }
        else
        {
            Toast.makeText(ChangePasswordActivity.this, R.string.password_check,Toast.LENGTH_LONG).show();
        }

    }
}
