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
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import waveshare.feng.nfctag.R;

public class SwitchPasswordActivity extends AppCompatActivity{
    //上次按下返回键的系统时间
    private long lastBackTime = 0;
    //当前按下返回键的系统时间
    private long currentBackTime = 0;
    Bundle bundle=new Bundle();
    private ImageView iv_back;
    AlertDialog.Builder dialog;
    IsoDep tntag;
    NfcA tntagQ;
    Tag detectedTag;
    byte[] TAG_ID;
    NfcAdapter pNfcAdapter;
    byte[] response;
    PendingIntent pNfcPendingIntent;
    private Switch mSwitch;
    public static String[][] TECHLISTS; //NFC技术列表
    public static IntentFilter[] FILTERS; //过滤器
    int Switch_flag=0;
    Log log;
    static {

        TECHLISTS = new String[][]{{NfcA.class.getName()}};
        FILTERS = new IntentFilter[]{new IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)};
    }
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_switch_password);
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
        mSwitch=(Switch)findViewById(R.id.password_switch);
        mSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if(isChecked)
                {
                    Switch_flag=1;
                }
                else
                {
                    Switch_flag=0;
                }
            }
        });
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
        SwitchPass();
    }

    private void SwitchPass() {
        final EPD_send  EPD_send = new EPD_send();
        String password_str=((EditText)findViewById(R.id.password_edit)).getText().toString();

        if(!"".equals(password_str)&&password_str.length()>=4)
        {
            int password_lenght = password_str.length();
            char[] password_char = password_str.toCharArray();
            if(detectedTag != null) {
                byte[] password = new byte[password_lenght];
                for(int i=0;i<password_lenght;i++)
                {
                    password[i]=(byte) password_char[i];
                }
                String[] tech = detectedTag.getTechList();
                if(detectedTag != null) {
                    if (tech[0].equals("android.nfc.tech.IsoDep")) {
                        tntag = IsoDep.get(detectedTag);
                        EPD_send.Init_EPD(tntag);//初始化
                        if (Switch_flag == 1) {
                            // System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte) 0xfc, (byte) password_lenght}, 0, cmd, 0, 4); //开启加密
                            switch(EPD_send.EPD_Enable_Password(password) ){
                                case 1: Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on, Toast.LENGTH_LONG).show(); break;
                                case 2: Toast.makeText(SwitchPasswordActivity.this, R.string.old_password_error_prompt, Toast.LENGTH_LONG).show(); break;
                                case 3: Toast.makeText(SwitchPasswordActivity.this, R.string.Passwordless_firmware, Toast.LENGTH_LONG).show();   log.e("prompt"," 无密码版本"); break;
                                case -1: log.e("NFC "," IO错误"); break;
                                case 0 : Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on, Toast.LENGTH_LONG).show(); log.e("prompt "," 未设置密码");  break;

                            }
                        } else if (Switch_flag == 0) {
                            //System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte) 0xfd, (byte) password_lenght}, 0, cmd, 0, 4); //关闭加密
                            switch(EPD_send.EPD_Disabile_Password(password) ){
                                case 1: Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_off, Toast.LENGTH_LONG).show(); break;
                                case 2: Toast.makeText(SwitchPasswordActivity.this, R.string.old_password_error_prompt, Toast.LENGTH_LONG).show(); break;
                                case 3: Toast.makeText(SwitchPasswordActivity.this, R.string.Passwordless_firmware, Toast.LENGTH_LONG).show();  log.e("prompt"," 无密码版本"); break;
                                case -1: log.e("NFC "," IO错误"); break;
                                case 0 : Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on, Toast.LENGTH_LONG).show();  log.e("prompt "," 未设置密码");  break;
                            }
                        }

                    }
                    else
                    {
                        tntagQ= NfcA.get(detectedTag);
                        EPD_send.Init_EPD_Q(tntagQ);//初始化
                        if (Switch_flag == 1) {
                            // System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte) 0xfc, (byte) password_lenght}, 0, cmd, 0, 4); //开启加密
                            switch(EPD_send.EPD_Enable_Password_Q(password) ){
                                case 1: Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on, Toast.LENGTH_LONG).show(); break;
                                case 2: Toast.makeText(SwitchPasswordActivity.this, R.string.old_password_error_prompt, Toast.LENGTH_LONG).show(); break;
                                case 3: Toast.makeText(SwitchPasswordActivity.this, R.string.Passwordless_firmware, Toast.LENGTH_LONG).show();   log.e("prompt"," 无密码版本"); break;
                                case -1: log.e("NFC "," IO错误"); break;
                                case 0 : Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on, Toast.LENGTH_LONG).show(); log.e("prompt "," 未设置密码");  break;

                            }
                        } else if (Switch_flag == 0) {
                            //System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte) 0xfd, (byte) password_lenght}, 0, cmd, 0, 4); //关闭加密
                            switch(EPD_send.EPD_Disabile_Password_Q(password) ){
                                case 1: Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_off, Toast.LENGTH_LONG).show(); break;
                                case 2: Toast.makeText(SwitchPasswordActivity.this, R.string.old_password_error_prompt, Toast.LENGTH_LONG).show(); break;
                                case 3: Toast.makeText(SwitchPasswordActivity.this, R.string.Passwordless_firmware, Toast.LENGTH_LONG).show();  log.e("prompt"," 无密码版本"); break;
                                case -1: log.e("NFC "," IO错误"); break;
                                case 0 : Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on, Toast.LENGTH_LONG).show();  log.e("prompt "," 未设置密码");  break;
                            }
                        }
                    }
                    //tntag = IsoDep.get(detectedTag);//NfcA.get(detectedTag);
                    //EPD_send.Init_EPD(tntag);//初始化

                }
            }


            if (detectedTag != null) {
                /*
                String[] tech = detectedTag.getTechList();
                if (tech[0].equals("android.nfc.tech.NfcA")) {
                    tntag = NfcA.get(detectedTag);
                    EPD_send.Init_EPD(tntag);//初始化
                    try {
                        response=tntag.transceive(cmd);
                        if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                            if(Switch_flag==1)
                                Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_on,Toast.LENGTH_LONG).show();//提示成功
                            else if(Switch_flag==0)
                                Toast.makeText(SwitchPasswordActivity.this, R.string.encryption_off,Toast.LENGTH_LONG).show();//提示成功
                        }
                        else
                        {
                            Toast.makeText(SwitchPasswordActivity.this, R.string.password_error,Toast.LENGTH_LONG).show();//提示密码错误
                        }


                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                */
            }
        }
        else
        {
            Toast.makeText(SwitchPasswordActivity.this, R.string.password_check,Toast.LENGTH_LONG).show();
        }

    }
}
