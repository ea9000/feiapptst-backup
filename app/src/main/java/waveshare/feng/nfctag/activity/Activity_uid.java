package waveshare.feng.nfctag.activity;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.nfc.tech.NfcA;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import waveshare.feng.nfctag.R;
public class Activity_uid extends AppCompatActivity {

    private ImageView iv_uid_back;

    NfcAdapter pNfcAdapter;
    PendingIntent pNfcPendingIntent;
    public static String[][] TECHLISTS; //NFC技术列表
    public static IntentFilter[] FILTERS; //过滤器
    Tag detectedTag;
    IsoDep tntag;
    NfcA tntagQ;
    Log log;

    TextView lblTitle;
    String UID = " ";

    private LinearLayout linearlayout;
    public int textView_number = 0;

    static {
        TECHLISTS = new String[][]{{NfcA.class.getName()}};
        FILTERS = new IntentFilter[]{new IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)};
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uid);

        iv_uid_back = findViewById(R.id.iv_uid_back);
        iv_uid_back.setOnClickListener(new View.OnClickListener() {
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

        lblTitle = findViewById(R.id.text_UID_View);
        textView_number = 0;
    }
    //NFC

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
        detectedTag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        Get_nfc_uid();
    }
    protected void Get_nfc_uid(){
        Log.e("xxxx","Get_nfc_uid ");

        final EPD_send  EPD_send = new EPD_send();
        String[] tech = detectedTag.getTechList();

        if (detectedTag !=null) {//
            if (tech[0].equals("android.nfc.tech.IsoDep")) {
                tntag = IsoDep.get(detectedTag);
                EPD_send.Init_EPD(tntag);//初始化
            }
            else
            {
                tntagQ = NfcA.get(detectedTag);
                EPD_send.Init_EPD_Q(tntagQ);//初始化
            }
            //tntag = IsoDep.get(detectedTag);//tntag = NfcA.get(detectedTag);
            //EPD_send.Init_EPD(tntag);//初始化

            UID = EPD_send.Get_UID(detectedTag);

            lblTitle.setText(UID);
            if(textView_number>10){
                textView_number = 10;
            }else{
                Generate_TextView(textView_number);//0-9
                UID_history_record();
            }
            textView_number++;
        }
    }

    private  void UID_history_record(){
        TextView TextView_t,TextView_t1;
        for(int i=0;i<textView_number;i++){
            int imageId1 = getResources().getIdentifier("text_view_uid"+(textView_number -i), "id", getPackageName());
            int imageId = getResources().getIdentifier("text_view_uid"+(textView_number -i -1), "id", getPackageName());
            TextView_t1 = findViewById(imageId1);
            TextView_t = findViewById(imageId);
            TextView_t1.setText(TextView_t.getText());
        }

        int imageId = getResources().getIdentifier("text_view_uid"+0, "id", getPackageName());
        TextView_t = findViewById(imageId);
        TextView_t.setText(UID);


    }


    private void Generate_TextView(int id){
        linearlayout=(LinearLayout)findViewById(R.id.linearlayout);
        TextView textView = new TextView(this);
        textView.setPadding(10, 10, 10, 10);
        textView.setText(" x");
        textView.setWidth(80);
        int imageId = getResources().getIdentifier("text_view_uid"+id, "id", getPackageName());
        textView.setId(imageId);
        linearlayout.addView(textView);
    }


}
