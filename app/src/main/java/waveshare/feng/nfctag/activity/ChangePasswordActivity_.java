package waveshare.feng.nfctag.activity;


import androidx.appcompat.app.AppCompatActivity;


/**************************************************************************************************
 *
 *
 * 全部没有使用，请忽略，老版本的

public class ChangePasswordActivity_ extends AppCompatActivity implements View.OnClickListener {
    ImageView iv_back;
    TextView tv_change_pass;
    PassWordLayout passLayout, passLayout1, passLayout2;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    LinearLayout first_layout;
    TextView tv_InOrSure;
    Button bt_commit;
    String s0, s1, s2;
    int recevie_NO;
    NfcAdapter pNfcAdapter;
    PendingIntent pNfcPendingIntent;
    public static String[][] TECHLISTS; //NFC技术列表
    public static IntentFilter[] FILTERS; //过滤器
    NfcA tntag;
    Tag detectedTag;
    AlertDialog.Builder dialog;
    byte[] identifier;
    byte[] dynamic_respon;
    List<Map<String, byte[]>> listMaps;
    byte[] inputPassword, addOrChangePassword;
    boolean flag;
    boolean xx = false;

    static {

        TECHLISTS = new String[][]{{NfcA.class.getName()}};
        FILTERS = new IntentFilter[]{new IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)};
    }

    byte[] ResponseTrue = {(byte) 0x00, (byte) 0x00};
    byte[] AddORchangeResTrue = {(byte) 0x88, (byte) 0x88};
    byte[] AddORchangeResSame = {(byte) 0x55, (byte) 0x55};

    byte[] TAG_ID;
    byte[] pass;
    private static final int CHECK_PASS = 1;
    private static final int ADD_ORCHANGE_PASS = 2;
    CommonDialog  commonDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password_);
        TAG_ID = getResources().getString(R.string.TAG_ID).getBytes();
        pNfcAdapter = NfcAdapter.getDefaultAdapter(this);
        pNfcPendingIntent = PendingIntent.getActivity(this, 0,
                new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), 0);

        iv_back = findViewById(R.id.iv_back);
        tv_change_pass = findViewById(R.id.tv_change_pass);
        tv_InOrSure = findViewById(R.id.tv_InOrSure);
        first_layout = findViewById(R.id.first_layout);
        passLayout = findViewById(R.id.passLayout);
        passLayout1 = findViewById(R.id.passLayout1);
        passLayout2 = findViewById(R.id.passLayout2);
        bt_commit = findViewById(R.id.bt_commit);
        bt_commit.setOnClickListener(this);
        iv_back.setOnClickListener(this);
        dialog = new AlertDialog.Builder(this);
        SetOrGetInfo.init(this);
        Intent intent = getIntent();
        inputPassword = new byte[7];
        inputPassword[0] = (byte) 0xcd;
        inputPassword[1] = (byte) 0xff;
        inputPassword[2] = (byte) 0x02;
        addOrChangePassword = new byte[7];
        addOrChangePassword[0] = (byte) 0xcd;
        addOrChangePassword[1] = (byte) 0xff;
        addOrChangePassword[2] = (byte) 0x01;

        commonDialog = new CommonDialog(this);

        sharedPreferences = getSharedPreferences("user", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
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
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bt_commit:
                //checkPass();
                break;
            case R.id.iv_back:
                finish();
                break;

        }

    }

    private boolean sendPass(String p, int x) {
        pass = p.getBytes();
        for (int i = pass.length - 1; i >= 0; i--) {
            pass[i] -= (byte) '0';
        }
        try {
            byte[] dynamic_key = {(byte) (Math.random() * 256), (byte) (Math.random() * 256), (byte) (Math.random() * 256), (byte) (Math.random() * 256)};
            if(null==tntag){
                Toast.makeText(getApplicationContext(), R.string.reapproach, Toast.LENGTH_LONG).show();
                return false;
            }else{

                dynamic_respon = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0xff, 3, dynamic_key[0], dynamic_key[1], dynamic_key[2], dynamic_key[3]});
                if (Arrays.equals(ResponseTrue, dynamic_respon)) {
                    for (int i = 0; i < pass.length; i++) {
                        pass[i] ^= TAG_ID[i];
                        pass[i] ^= dynamic_key[i];
                    }
                    if (CHECK_PASS == x) {
                        System.arraycopy(pass, 0, inputPassword, 3, 4);
                        byte[] checkRes = tntag.transceive(inputPassword);
                        if (Arrays.equals(ResponseTrue, checkRes)) {
                            return true;
                        } else {
                            return false;
                        }
                    } else if (ADD_ORCHANGE_PASS == x) {
                        System.arraycopy(pass, 0, addOrChangePassword, 3, 4);
                        byte[] addORchangeRes = tntag.transceive(addOrChangePassword);
                        if (Arrays.equals(AddORchangeResTrue, addORchangeRes)||Arrays.equals(AddORchangeResSame,addORchangeRes)) {
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), R.string.txfail, Toast.LENGTH_LONG).show();
        }
        return false;
    }
    @Override
    protected void onNewIntent(final Intent intent) {
        super.onNewIntent(intent);
        detectedTag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);

    }

    private static String byte2hex(byte[] buffer) {
        String h = "";

        for (int i = 0; i < buffer.length; i++) {
            String temp = Integer.toHexString(buffer[i] & 0xFF);
            if (temp.length() == 1) {
                temp = "0" + temp;
            }
            h = h + " " + temp;
        }
        return h;
    }

    private void checkPass() {
        s0 = passLayout.getPassString();
        s1 = passLayout1.getPassString();
        s2 = passLayout2.getPassString();
        String ss = s1 + s2;
        String sss = s0 + s1 + s2;
        if ((s1 != null & s2 != null) && s1.equals(s2)) {
            if (detectedTag != null) {
                String[] tech = detectedTag.getTechList();
                if (tech[0].equals("android.nfc.tech.NfcA")) {
                    tntag = NfcA.get(detectedTag);
                    try {
                        tntag.connect();
                        tntag.setTimeout(100);
                        identifier = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0xff, (byte) 0x04});
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            if (flag && sss.length() == 12) {

                try {
                    xx = sendPass(s0, CHECK_PASS);
                    if (xx) {
                        //Toast.makeText(this, "旧密码验证成功", Toast.LENGTH_SHORT).show();
                        xx = sendPass(s1, ADD_ORCHANGE_PASS);
                        if (xx) {
                            // Toast.makeText(this, "密码修改成功", Toast.LENGTH_SHORT).show();
                            SetOrGetInfo.getInstance().setPass(this, Arrays.toString(identifier), s1);
                            successDialog(getResources().getString(R.string.change_success));
                        } else {
                            failDialog(getResources().getString(R.string.change_failed));
                        }
                    } else if(null!=tntag) {
                        failDialog(getResources().getString(R.string.change_failed));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (!flag && ss.length() == 8) {
                if (recevie_NO == 2 || recevie_NO == 0) {
                    xx = sendPass(s1, ADD_ORCHANGE_PASS);
                    if (xx) {
                        //Toast.makeText(this, "密码添加成功", Toast.LENGTH_SHORT).show();
                        SetOrGetInfo.getInstance().setPass(this, Arrays.toString(identifier), s1);
                        successDialog(getResources().getString(R.string.add_success));
                    } else {
                        //Toast.makeText(this, "密码添加失败", Toast.LENGTH_SHORT).show();
                        failDialog(getResources().getString(R.string.add_success));
                    }
                } else {
                    xx = sendPass(s1, CHECK_PASS);
                    if (xx) {
                        SetOrGetInfo.getInstance().setPass(this, Arrays.toString(identifier), s1);
                        successDialog(getResources().getString(R.string.check_success));
                        //finish();
                    } else if(null!=tntag){
                        failDialog(getResources().getString(R.string.check_failed));
                        //Toast.makeText(this, "密码验证失败", Toast.LENGTH_SHORT).show();
                    }

                }
            } else {
                Toast.makeText(this, "请重新输入密码", Toast.LENGTH_SHORT).show();
            }

        } else {
            Toast.makeText(this, "输入的密码不匹配", Toast.LENGTH_SHORT).show();
        }

    }

    private void inPutPass() {
        //Toast.makeText(this, "请输入密码", Toast.LENGTH_LONG).show();
        tv_change_pass.setText(R.string.input_pass);
        first_layout.setVisibility(View.INVISIBLE);
    }

    private void changePass() {
        // Toast.makeText(this, "请修改密码", Toast.LENGTH_LONG).show();
        tv_change_pass.setText(R.string.change_password_title);
        first_layout.setVisibility(View.VISIBLE);
    }

    private void addPass() {
        //Toast.makeText(this, "请添加密码", Toast.LENGTH_LONG).show();
        tv_change_pass.setText(R.string.add_password_title);
        first_layout.setVisibility(View.INVISIBLE);
    }
    private void  successDialog(String message){
        commonDialog.setMessage(message).setImageResId(R.drawable.ic_success64)
                .setTitle(getResources().getString(R.string.tips))
                .setSingle(true).setOnClickBottomListener(new CommonDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                commonDialog.dismiss();
                finish();
            }
            @Override
            public void onNegtiveClick() {
            }
        }).show();


    }
    private void  failDialog(String message){
        commonDialog.setMessage(message).setImageResId(R.drawable.ic_false64)
                .setTitle(getResources().getString(R.string.tips))
                .setSingle(true).setOnClickBottomListener(new CommonDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                commonDialog.dismiss();
                finish();
            }
            @Override
            public void onNegtiveClick() {
            }
        }).show();

    }




}
 *************************************************************************************************/