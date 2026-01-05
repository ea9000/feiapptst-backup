package waveshare.feng.nfctag.activity;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.net.Uri;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.nfc.tech.NfcA;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.Settings;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.ActionMenuView;
import androidx.appcompat.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

//import com.askjeffreyliu.floydsteinbergdithering.Utils;
//import com.theartofdev.edmodo.cropper.CropImage;
//import com.theartofdev.edmodo.cropper.CropImageView;
//import com.zomato.photofilters.imageprocessors.Filter;
//import com.zomato.photofilters.imageprocessors.subfilters.BrightnessSubfilter;
//import com.zomato.photofilters.imageprocessors.subfilters.ContrastSubfilter;

//import net.alhazmy13.imagefilter.ImageFilter;

import com.askjeffreyliu.floydsteinbergdithering.Utils;
//import com.theartofdev.edmodo.cropper.CropImage;
//import com.theartofdev.edmodo.cropper.CropImageView;
import com.zomato.photofilters.imageprocessors.Filter;
import com.zomato.photofilters.imageprocessors.subfilters.BrightnessSubfilter;
import com.zomato.photofilters.imageprocessors.subfilters.ContrastSubfilter;

import net.alhazmy13.imagefilter.ImageFilter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import waveshare.feng.nfctag.R;
import waveshare.feng.nfctag.application.Appcommon;
import waveshare.feng.nfctag.application.SetOrGetInfo;
import waveshare.feng.nfctag.cropper.CropImage;
import waveshare.feng.nfctag.cropper.CropImageView;
import waveshare.feng.nfctag.utils.AllAngleExpandableButton;
import waveshare.feng.nfctag.utils.ButtonData;
import waveshare.feng.nfctag.utils.ButtonEventListener;
import waveshare.feng.nfctag.widget.CheckNFCDialog;
import com.YZR.nfcepdlibrary.CmdHandler;
//jar包依赖之后要编译一下才可以所引到这个包
//import waveshare.feng.nfctag.activity.i;
//import waveshare.feng.nfctag.activity.bq;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    SharedPreferences sharedPreferences;
    private boolean mWriteMode = false;
    NfcAdapter mNfcAdapter;
    PendingIntent mNfcPendingIntent;
    IntentFilter[] mWriteTagFilters;
    Tag detectedTag;
    Handler mHandler;
    TextView mStatus ,bright_tv_progress,contrast_tv_progress;
    private ListView mListView;
    LinearLayout linearLayout;
    LinearLayout LinearLayout_colours;
    RelativeLayout rl_bright,rl_contrast;
    ImageView iv_bright_contrast_yes,iv_bright_no,iv_contrast_yes,iv_contrast_no,image_menu_left,image_add_text;
    MyAdapter myAdapter;
    private List<Map<String, Object>> mData;
    CheckNFCDialog checkNFCDialog;
    String getP;
    Bitmap bmp_raw,bmp_send,bmp,bmp0,bmp1,bmp2,bmp3,bmp4;
    Appcommon mappcommon;
    SeekBar bar_bw,bar_contra,bar_colours;
    File storageDir;
    File[] files;
    String lastBipmapName;
    String resultBitmapPath=null;
    long timeStart;
    ActionMenuView menuview;

    RelativeLayout relayout;
    PopupWindow checkNFCpopwindow;

    //record the current checked radio number
  //  private int checkedIndex = 0;

    int bw_lvl ,contrast_NO=50,bright_NO=50,brightProgress, contrastProgress,contrastcolours,colours_t;
    float contra_lvl;
    boolean img_inv = false;
    boolean TagType=true;
    AlertDialog.Builder dialog1, dialog2;

    private MediaPlayer mediaPlayer;

    public int Size_Flag=0;
    Log log;
    //墨水屏宽
    int[] EPD_width =       {0, 250, 296, 400, 800, 880 ,264, 296, 200, 400,200};
    //墨水屏高
    int[] EPD_high  =       {0, 122, 128, 300, 480, 528 ,176, 128, 200, 300,200};

    int[] EPD_type        = {0, 0  , 0  , 0  , 0  , 0  , 0  ,  1,  1  , 1 , 1};
    int[] Initial_Graph_String = {
            0,
            R.string.E2_13inch,  //1
            R.string.E2_9inch,
            R.string.E4_2inch,  //3
            R.string.E7_5inch,
            R.string.E7_5inch_HD,//5
            R.string.E2_7inch,
            R.string.E2_9inchB, //7
            R.string.E1_54inchB,
            R.string.E4_2inchB,
            R.string.E1_54inchY//10
    };
    int[] Initial_Graph = {
            0,
            R.drawable.logo2in13,  //1
            R.drawable.logo2in9,
            R.drawable.logo4in2,  //3
            R.drawable.logo7in5,
            R.drawable.logo7in5hd,//5
            R.drawable.logo2in7,
            R.drawable.logo2in9, //7
            R.drawable.logo1in54,
            R.drawable.logo4in2, //9
            R.drawable.logo1in54 //10

    };


    public static final int REQUEST_INPUT_PASS = 0x11;
    public static final int REQUEST_CHANGE_PASS = 0x33;
    int Password_len;
    char[] Password = new char[15];

    //1.54B激活APP的变量
    int redrange_lvl = 60;


    EPD_send  EPD_send = null;

    //i   msp_send = null;


    int ceshi = 0;//1为测试  0 为正常
    int Version_switch = 0;//0使用ESP32 的算法
    static {
        System.loadLibrary("NativeImageProcessor");
      //  System.loadLibrary("native-imlib");
    }



    @Override
    //图片修改界面
    protected void onCreate(Bundle savedInstanceState) {
        ////log.e("onCreate ","xxxxxx ");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Intent intent=getIntent();
        Bundle bundle=intent.getExtras();
        Size_Flag=bundle.getInt("size");
        installButton90to180();
        //installButton0to90();

        if(ceshi == 0) {
            EPD_send = new EPD_send(MainActivity.this, Size_Flag);
        }else {
           // msp_send = new i(MainActivity.this, Size_Flag);
        }
        //无用
        //EPD_send.Algorithm_activation(MainActivity.this);//激活设备
        //EPD_send.Algorithm_activation_query();



        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle(this.getString(Initial_Graph_String[Size_Flag]));

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        toolbar.setLogo(R.mipmap.waveshare);
        setSupportActionBar(toolbar);
        myAdapter = new MyAdapter(this);
        initView();
        sharedPreferences = getSharedPreferences("user", Context.MODE_PRIVATE);
        dialog1 = new AlertDialog.Builder(this);
        dialog2 = new AlertDialog.Builder(this);
        rl_bright=findViewById(R.id.rl_bright);
        menuview=findViewById(R.id.menuview);
        rl_contrast=findViewById(R.id.rl_contrast);
        image_menu_left=findViewById(R.id.image_menu_left);
        bright_tv_progress=findViewById(R.id.bright_tv_progress);
        contrast_tv_progress=findViewById(R.id.contrast_tv_progress);
        linearLayout=findViewById(R.id.linearLayout);
        LinearLayout_colours = findViewById(R.id.colours);
        iv_bright_contrast_yes=findViewById(R.id.iv_bright_contrast_yes);
        iv_bright_no=findViewById(R.id.iv_bright_no);
        iv_contrast_yes=findViewById(R.id.iv_contrast_yes);
        iv_contrast_no=findViewById(R.id.iv_contrast_no);
        image_add_text=findViewById(R.id.image_add_text);
        relayout=findViewById(R.id.relayout);

        iv_bright_contrast_yes.setOnClickListener(this);
        image_add_text.setOnClickListener(this);
        iv_contrast_yes.setOnClickListener(this);
        iv_contrast_no.setOnClickListener(this);
        image_menu_left.setOnClickListener(this);
        String location=Environment.getExternalStorageDirectory().toString();
        //Log.v("location1111111111",location);
        //  firstOpen();


    }

    public void initView() {
        ////log.e("initView "," ");
        SetOrGetInfo.init(this);
        nfc_init();
        bitmap_init(null);
        listview_init();
        click_init();
        checkNFCpopwindow();
        set_image_change();
    }

    public void nfc_init() {

        mNfcAdapter = NfcAdapter.getDefaultAdapter(this);
        NfcCheck();
        mHandler = new Handler();
       
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            mNfcPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            
            mNfcPendingIntent = PendingIntent.getActivity(this, 0,
                          new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), 0);
        }
        // Intent filters for writing to a tag
        IntentFilter tagDetected = new IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED);
        mWriteTagFilters = new IntentFilter[]{tagDetected};
        mStatus = ((TextView) findViewById(R.id.sticker_StatusText));
    }
    private void NfcCheck() {

        if (mNfcAdapter == null) {
            return;
        } else {
            if (!mNfcAdapter.isEnabled()) {
                Log.v("NfcCheck","NFC未打开");
                checkNFCDialog=new CheckNFCDialog(MainActivity.this);
                checkNFCDialog.show();
                checkNFCDialog.setClickListener(new CheckNFCDialog.ClickListener() {
                    @Override
                    public void yesClick() {
                        Intent setNfc = new Intent(Settings.ACTION_NFC_SETTINGS);
                        startActivity(setNfc);
                    }
                    @Override
                    public void noClick() {
                        checkNFCDialog.dismiss();
                    }
                });

            }else{
                timeStart=SetOrGetInfo.getInstance().getLongTime(this,"timeStart");
                long timeNow=System.currentTimeMillis();

                if(timeStart==0){
                    //第一次打开app
                    SetOrGetInfo.getInstance().setLongTime(this,"timeStart",timeNow);
                    Log.v("LongtimeTest","第一次打开"+timeStart);
                    return;
                }else {
                    String versionCode=getVersonCode();
                    Log.v("LongtimeTest","本地获取版本号="+versionCode);
                }
            }
        }
    }
    private static String getFileRoot(Context context) {
        if (Environment.getExternalStorageState().equals(
                Environment.MEDIA_MOUNTED)) {
            File external = context.getExternalFilesDir(null);
            if (external != null) {
                return external.getAbsolutePath();
            }
        }
        return context.getFilesDir().getAbsolutePath();
    }
    public void bitmap_init(String bitmapPath) {
        ////log.e("bitmap_init "," ");
        if(bitmapPath!=null){
            //有选择图片
            //log.e("BipmapName=bitmapPa"," ");
            lastBipmapName=bitmapPath;
            SetOrGetInfo.getInstance().setLastPicName(this,"lastBipmapName",bitmapPath);
            
            String path =getFileRoot(MainActivity.this)+ "/" + lastBipmapName;
            bmp_raw = BitmapFactory.decodeFile(path);


        }else{
            lastBipmapName=SetOrGetInfo.getInstance().getLastPicName(this,"lastBipmapName");
            //最后一次拍照或者选择的照片
            
            String path =getFileRoot(MainActivity.this)+ "/" + lastBipmapName;
            Bitmap bmp = BitmapFactory.decodeFile(path);
            String bipname = maxName();

            if(lastBipmapName!=null&&bmp!=null){
                bmp_raw=bmp;
            }else if(bmp==null&&bipname!=null){


               
                String maxPath =getFileRoot(MainActivity.this)+ "/" + bipname;
                Bitmap Maxbmp = BitmapFactory.decodeFile(maxPath);
                lastBipmapName=bipname;
                bmp_raw=Maxbmp;


            } else{
                //E/BitmapFactory: Unable to decode stream: java.io.FileNotFoundException: /storage/emulated/0/Android/data/waveshare.feng.nfctag/null: open failed: ENOENT (No such file or directory)
                //出现这个错误是因为没有之前没有选择过图  从而调不到图  然后调用默认的图片  这个错误请无视
                lastBipmapName="logo";
                bmp_raw = BitmapFactory.decodeResource(getResources(), Initial_Graph[Size_Flag]);
            }
        }

        if(Size_Flag==1) {
            bmp_raw = Bitmap.createScaledBitmap(bmp_raw, 250, 128, false);
        } else {
            bmp_raw = Bitmap.createScaledBitmap(bmp_raw, EPD_width[Size_Flag], EPD_high[Size_Flag], false);
        }

        bmp = bmp_raw.copy(Bitmap.Config.ARGB_8888, true);
        brightProgress=SetOrGetInfo.getInstance().getProgress(this,lastBipmapName+"brightProgress");
        contrastProgress=SetOrGetInfo.getInstance().getProgress(this,lastBipmapName+"contrastProgress");
        contrastcolours=SetOrGetInfo.getInstance().getProgress(this,lastBipmapName+"contrastcolours");
        bw_lvl=brightProgress;
        contra_lvl = (float) (contrastProgress  / 25.0);
        colours_t = contrastcolours;
        Log.v("bitmap_init","brightProgress="+brightProgress);
        Log.v("bitmap_init","contrastProgress="+contrastProgress);
        Apply_filer();
        bmp_send = bmp.copy(Bitmap.Config.ARGB_8888, true);
        mappcommon = (Appcommon) getApplication();
        mappcommon.setBitmap(bmp0);
    }
    //莲都  对比度   彩色  进度条处理，关联函数
    public void click_init() {
        ////log.e("click_init"," ");
        mData = getData();
        bright_NO=brightProgress;
        contrast_NO=contrastProgress;

        Log.v("click_init","brightProgress"+brightProgress);
        Log.v("click_init","contrastProgress"+contrastProgress);
        Log.v("click_init","contrastProgress"+contrastcolours);
        //亮度
        bar_bw = (SeekBar) findViewById(R.id.seekbar_brightness);
        bar_bw.setProgress(brightProgress);
        Log.v("click_init","brightProgressAAA"+brightProgress);

        // perform seek bar change listener event used for getting the progress value
        bar_bw.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                bw_lvl = progress;
                bright_NO=progress;
                // bright_tv_progress.setText(progress+"");

                Apply_filer();
                mData = getData();
                switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
                    case 0:
                        bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp0);
                        break;
                    case 1:
                        bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp1);
                        break;
                    case 2:
                        bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp2);
                        break;
                    case 3:
                        bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp3);
                        break;
                    case 4:
                        bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp4);
                        break;
                }
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
                // TODO Auto-generated method stub
            }

            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });//亮度END
        //对比度
        bar_contra = (SeekBar) findViewById(R.id.seekbar_contrast);
        bar_contra.setProgress(contrastProgress);
        Log.v("click_init","contrastProgressAAA"+contrastProgress);
        // perform seek bar change listener event used for getting the progress value
        bar_contra.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                contra_lvl = (float) (progress  / 25.0);
                contrast_NO=progress;
                //contrast_tv_progress.setText(progress+"");
                Apply_filer();
                mData = getData();
                switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
                    case 0:
                        bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp0);
                        break;
                    case 1:
                        bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp1);
                        break;
                    case 2:
                        bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp2);
                        break;
                    case 3:
                        bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp3);
                        break;
                    case 4:
                        bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp4);
                        break;
                }
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
                // TODO Auto-generated method stub
            }

            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });//对比度 END
        //彩色
        bar_colours = findViewById(R.id.seekbar_colours);
        bar_colours.setProgress(contrastcolours);
        Log.v("click_init","contrastProgressAAA"+contrastcolours);
        // perform seek bar change listener event used for getting the progress value
        bar_colours.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                //log.e("progress:",""+progress);
                redrange_lvl = progress;
                Apply_filer();
                mData = getData();
                switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
                    case 0:
                        bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp0);
                        break;
                    case 1:
                        bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp1);
                        break;
                    case 2:
                        bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp2);
                        break;
                    case 3:
                        bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp3);
                        break;
                    case 4:
                        bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                        mappcommon.setBitmap(bmp4);
                        break;
                }
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
                // TODO Auto-generated method stub
            }

            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });//彩色 END


        // mData = getData();
        Apply_filer();
        findViewById(R.id.imagechoose).setOnClickListener(v -> showPictureDialog());
    }

    public void listview_init() {
        ////log.e("listview_init "," ");
        mData = getData();
        mListView = findViewById(R.id.list_view);

        mListView.setAdapter(myAdapter);
        //Utility.setListViewHeightBasedOnChildren(mListView);
        mListView.getChildAt(0);
        mListView.setOnItemClickListener((arg0, arg1, arg2, arg3) -> {
            //System.out.println("取position和id的值:"+arg2+"--"+arg3);
        });
    }

    private List<Map<String, Object>> getData() {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        String[] info = getResources().getStringArray(R.array.filters);
        if(Size_Flag !=10)
        {
        map.put("title", "G1");

        map.put("info", info[0]);
        map.put("img", bmp0);
        list.add(map);

        map = new HashMap<>();
        map.put("title", "G2");
        map.put("info", info[1]);
        map.put("img", bmp1);
        list.add(map);

        map = new HashMap<>();
        map.put("title", "G3");
        map.put("info", info[2]);
        map.put("img", bmp2);
        list.add(map);

        if (EPD_type[Size_Flag] != 1) {
            map = new HashMap<>();
            map.put("title", "G4");
            map.put("info", info[3]);
            map.put("img", bmp3);
            list.add(map);
        } else if (EPD_type[Size_Flag] == 1) {
            map = new HashMap<>();
            map.put("title", "G4");
            map.put("info", info[5]);
            map.put("img", bmp3);
            list.add(map);
        }
    }
        else
        {
            map.put("title", "G1");

            map.put("info", info[6]);
            map.put("img", bmp0);
            list.add(map);

            map = new HashMap<>();
            map.put("title", "G2");
            map.put("info", info[7]);
            map.put("img", bmp1);
            list.add(map);
        }
        return list;
    }

    public static class ViewHolder {
        TextView title;
        TextView info;
        ImageView img;
        RadioButton viewBtn;
    }

    public class MyAdapter extends BaseAdapter {
        private LayoutInflater mInflater;
        private int temp = -1;
        MyAdapter(Context context) {
            this.mInflater = LayoutInflater.from(context);
        }

        @Override
        public int getCount() {
            // TODO Auto-generated method stub
            return mData.size();
        }
        @Override
        public Object getItem(int arg0) {
            // TODO Auto-generated method stub
            return arg0;
        }

        @Override
        public long getItemId(int arg0) {
            // TODO Auto-generated method stub
            return arg0;
        }

        @SuppressLint("InflateParams")
        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            ////log.e("getView "," ");

            ViewHolder holder;

            if (convertView == null) {//convertView
                holder = new ViewHolder();
                convertView = mInflater.inflate(R.layout.listview, null);
                holder.img = convertView.findViewById(R.id.img2);
                holder.title = convertView.findViewById(R.id.title2);
                holder.info = convertView.findViewById(R.id.info2);
                holder.viewBtn = convertView.findViewById(R.id.listview2_radiobutton);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            holder.title.setText((String) mData.get(position).get("title"));
            holder.img.setImageBitmap((Bitmap) mData.get(position).get("img"));


            holder.info.setText((String) mData.get(position).get("info"));
            // holder.viewBtn.setFocusable(false);
            holder.viewBtn.setId(position);
            // holder.viewBtn.setChecked(position == checkedIndex);

            holder.viewBtn.setOnCheckedChangeListener((buttonView, isChecked) -> {

                if (isChecked) {//如果是选中状态.
                    temp = buttonView.getId();
                    notifyDataSetChanged();
                    // Log.d("RadioButton","RadioButton点击"+temp);
                }
            });

            if (position == temp) {
                holder.viewBtn.setChecked(true);
                EPD_send.checkedIndex=position;// checkedIndex=position;
            } else {
                if(temp==-1&position==0){
                    holder.viewBtn.setChecked(true);
                    EPD_send.checkedIndex=position;//checkedIndex=position;

                }else{
                    holder.viewBtn.setChecked(false);
                }
            }

            switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
                case 0:
                    bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                    mappcommon.setBitmap(bmp0);
                    break;
                case 1:
                    bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                    mappcommon.setBitmap(bmp1);
                    break;
                case 2:
                    bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                    mappcommon.setBitmap(bmp2);
                    break;
                case 3:
                    bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                    mappcommon.setBitmap(bmp3);
                    break;
                case 4:
                    bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                    mappcommon.setBitmap(bmp4);
                    break;
            }
            return convertView;
        }
    }


    @Override
    public boolean onCreateOptionsMenu(final Menu menu) {
        ////log.e("onCreateOptionsMenu "," ");
        // Inflate the menu; this adds items to the action bar if it is present.
        super.onCreateOptionsMenu(menu);

        //getMenuInflater().inflate(R.menu.menu_main, menuview.getMenu());
        menuview.setOnMenuItemClickListener(this::onOptionsItemSelected);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        ////log.e("onPrepareOptionsMenu "," ");
        super.onPrepareOptionsMenu(menu);
        menuview.getMenu().clear();
        String [] ptionsMenu= getResources().getStringArray(R.array.ptionsMenu);
        //设置右上角的选项卡
        menuview.getMenu().add(0, 1, 1, ptionsMenu[0]);
        menuview.getMenu().add(0, 2, 2, ptionsMenu[1]);
        menuview.getMenu().add(0, 3, 3, ptionsMenu[2]);
        menuview.getMenu().add(0, 4, 4, ptionsMenu[3]);
        menuview.getMenu().add(0, 5, 5, ptionsMenu[4]);
      //  menuview.getMenu().add(0, 6, 6, ptionsMenu[5]);//把相册拿掉，就少一个选项
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        Intent intent = new Intent(this, ChangePasswordActivity.class);
        switch (item.getItemId()) {
            /*去掉相册
            case 1:
                Intent intent1 = new Intent(this, GalleryActivity.class);
                //startActivityForResult(intent, REQUEST_INPUT_PASS);
                //startActivity(intent1);
                startActivityForResult(intent1, Appcommon.REQUEST_GALLERY_CODE);
                break;*/
            case 1:

                Intent intent4 = new Intent(this, SwitchPasswordActivity.class);
                startActivity(intent4);
                break;
            case 2:
              /*  intent.putExtra("Num", 1);
                startActivityForResult(intent, REQUEST_INPUT_PASS);
                break;*/
                Intent intent2 = new Intent(this, InputPasswordActivity.class);
                startActivityForResult(intent2, REQUEST_INPUT_PASS);
                break;
            case 3:
                intent.putExtra("Num", 3);
                startActivityForResult(intent, REQUEST_CHANGE_PASS);
                break;
            case 4:
                Intent intent3 = new Intent(this, HelpActivity.class);
                startActivity(intent3);
                break;
            case 5:
                Intent intent5 = new Intent(this, Activity_uid.class);
                startActivity(intent5);
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    public void setStatusBody(final String body) {
        ////log.e("setStatusBody "," ");
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mStatus.setText(body);

            }
        });
    }

    private void enableTagWriteMode() {
        ////log.e("enableTagWriteMode "," ");
        mWriteMode = true;
        IntentFilter tagDetected = new IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED);
        mWriteTagFilters = new IntentFilter[]{
                tagDetected
        };
        mNfcAdapter.enableForegroundDispatch(this, mNfcPendingIntent, mWriteTagFilters, null);
    }


    @Override
    protected void onResume() {
        ////log.e("onResume "," ");
        super.onResume();
        mNfcAdapter = NfcAdapter.getDefaultAdapter(this);
        if(checkNFCDialog!=null){

            if (mNfcAdapter.isEnabled()) {

                checkNFCDialog.dismiss();
            }else{
                checkNFCDialog.show();
            }
        }
        mNfcAdapter.enableForegroundDispatch(this, mNfcPendingIntent, mWriteTagFilters, null);
        enableTagWriteMode();
    }

    @Override
    protected void onPause() {
        ////log.e("onPause "," ");
        super.onPause();
        mNfcAdapter.disableForegroundDispatch(this);
    }

    private void Success_Sound_Effects() {
        ////log.e("Success_Sound_Effects "," ");
        mediaPlayer = new MediaPlayer();
        mediaPlayer = MediaPlayer.create(this, R.raw.test2);
        mediaPlayer.start();

        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            public void onCompletion(MediaPlayer mMediaPlayer) {
                mediaPlayer.release();
            }
        });
        SystemClock.sleep(50);
        //setStatusBody(getString(R.string.txsuccess));

    }

    @Override
    protected void onNewIntent(Intent intent) {
        // Tag writing mode
        final int[] EPD_total_progress = {-1};//   当前进度    -1 上次没有终止的需要终止
        final int[] Password_validation = {0};
        final byte[] Password_s  = new byte[15];
        for(int i=0;i<Password_len;i++) {
            Password_s[i]=(byte) Password[i];//得到密码
        }
        final int[] Algorithm_activation_query = {0};
        final int[] whether_succeed = {1}; //1  发送函数调用成功  0发送函数调用失败
        if (mWriteMode && NfcAdapter.ACTION_TAG_DISCOVERED.equals(intent.getAction())) {
            detectedTag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            String[] tech = detectedTag.getTechList();//得到描述符
            if (detectedTag != null) {
                if (tech[0].equals("android.nfc.tech.IsoDep")) {
                    TagType = true;
                    Thread t = new Thread() {
                        @Override
                        public void run() {
                            Boolean success = false;
                            IsoDep tntag;
                            tntag = IsoDep.get(detectedTag);//NfcA.get(detectedTag);
                            final String UID;
                            if (ceshi == 0) {
                                EPD_send.Init_EPD(tntag);//初始化
                                //UID = EPD_send.Get_UID(detectedTag);
                            } else {
                                // msp_send.a(tntag);//初始化
                                // UID = msp_send.a(detectedTag);
                            }
                            //log.e(" UID"," "+UID);
                            if (false) {//不执行
                                Thread thread2 = new Thread(new Runnable() {
                                    public void run() {
                                        Looper.prepare();
                                        // Toast.makeText(MainActivity.this, UID, Toast.LENGTH_LONG).show();
                                        Toast toast = Toast.makeText(MainActivity.this, UID, Toast.LENGTH_LONG);
                                        toast.setGravity(Gravity.TOP | Gravity.CENTER, 0, 100);
                                        toast.show();
                                        Looper.loop();
                                    }
                                });
                                thread2.start();
                            }

                            if (ceshi == 0) {
                                Password_validation[0] = EPD_send.Password_validation(Password_s);
                            } else {
                                //Password_validation[0]  = msp_send.a(Password_s);

                            }

                            if (Password_validation[0] == -1) {//IO错误
                                Looper.prepare();
                                Toast.makeText(MainActivity.this, R.string.IO_error, Toast.LENGTH_LONG).show();
                                Looper.loop();
                            } else if (Password_validation[0] == 1 || Password_validation[0] == 0 || Password_validation[0] == 3) { //验证密码通过 或 者没有设置密码
                                if (Password_validation[0] == 0) {//0 没有设置密码   3无密码固件
                                    //无密码提示
                                    Thread thread1 = new Thread(() -> {
                                        Looper.prepare();
                                        //log.e("无密码固件 "," " );
                                        Toast.makeText(MainActivity.this, R.string.nopassword, Toast.LENGTH_SHORT).show();
                                        Looper.loop();
                                    });
                                    thread1.start();
                                }

                            try {
                                if (ceshi == 0) {
                                    if (true) {
                                        Thread thread = new Thread(new Runnable() {//进度显示进程
                                            @Override
                                            public void run() {
                                                EPD_total_progress[0] = 0;
                                                while (true) {
                                                    EPD_total_progress[0] = EPD_send.Get_EPD_total_progress();
                                                    if (EPD_total_progress[0] == -1 || whether_succeed[0] == 0) {//如果返回-1 或者
                                                        break;
                                                    }
                                                    setStatusBody(getString(R.string.txing) + EPD_total_progress[0] + "%");//显示当前进度
                                                    if (EPD_total_progress[0] == 100) { //发送成功
                                                        break;
                                                    }
                                                    SystemClock.sleep(10);
                                                }
                                                if (EPD_total_progress[0] == -1 || whether_succeed[0] != 1) {
                                                    setStatusBody(getString(R.string.txfail)); //显示 失败 字符串
                                                } else {
                                                    setStatusBody(getString(R.string.txsuccess));//显示 成功 字符串
                                                }
                                            }
                                        });//进度显示进程 END
                                        thread.start();//进度显示进程 开启线程

                                        //NFC异常中断
                                        whether_succeed[0] = EPD_send.writeTag(Size_Flag, bmp_send);//发送函数
                                        if (whether_succeed[0] == 1) {//发送成功
                                            success = true;

                                            runOnUiThread(() -> checkNFCpopwindow.dismiss());
                                            Success_Sound_Effects();

                                        } else {//发送失败
                                            if (whether_succeed[0] == 2) {
                                                //log.e(" E ", " 图片大小错误");
                                            }
                                            Looper.prepare();
                                            Toast.makeText(MainActivity.this, R.string.txfail, Toast.LENGTH_LONG).show();
                                            Looper.loop();
                                        }
                                    }
                                } else {//测试使用 ///////////////////////////////////////////

                                }
                            } finally {
                                try {
                                    if (!success) {
                                        runOnUiThread(() -> checkNFCpopwindow.dismiss());
                                    }
                                    tntag.close();
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }//NFC异常中断END
                            // 验证密码通过 或 者没有设置密码END
                            } else if(Password_validation[0] == 2){//密码错误
                                Looper.prepare();
                               Toast.makeText(MainActivity.this, R.string.password_error,Toast.LENGTH_LONG).show();
                                Looper.loop();
                            log.e(" NFC"," 密码错误");
                            }
                        }
                    };
                    t.start();


                }
                else
                {
                    //如果描述符正确则发送函数
                    TagType = false;
                        Thread t = new Thread() {
                            @Override
                            public void run() {
                                Boolean success = false;
                                NfcA tntagQ;
                                tntagQ = NfcA.get(detectedTag);
                                final String UID;
                                if (ceshi == 0) {
                                    EPD_send.Init_EPD_Q(tntagQ);//初始化
                                    UID = EPD_send.Get_UID(detectedTag);
                                } else {
                                    // msp_send.a(tntag);//初始化
                                    // UID = msp_send.a(detectedTag);
                                }
                                //log.e(" UID"," "+UID);
                                if (false) {//不执行
                                    Thread thread2 = new Thread(new Runnable() {
                                        public void run() {
                                            Looper.prepare();
                                            // Toast.makeText(MainActivity.this, UID, Toast.LENGTH_LONG).show();
                                            Toast toast = Toast.makeText(MainActivity.this, UID, Toast.LENGTH_LONG);
                                            toast.setGravity(Gravity.TOP | Gravity.CENTER, 0, 100);
                                            toast.show();
                                            Looper.loop();
                                        }
                                    });
                                    thread2.start();
                                }

                                if (ceshi == 0) {
                                    Password_validation[0] = EPD_send.Password_validation_Q(Password_s);
                                } else {
                                    //Password_validation[0]  = msp_send.a(Password_s);

                                }
                                if (Password_validation[0] == -1) {//IO错误
                                    Looper.prepare();
                                    Toast.makeText(MainActivity.this, R.string.IO_error, Toast.LENGTH_LONG).show();
                                    Looper.loop();
                                } else if (Password_validation[0] == 1 || Password_validation[0] == 0 || Password_validation[0] == 3) { //验证密码通过 或 者没有设置密码
                                    if (Password_validation[0] == 0) {//0 没有设置密码   3无密码固件
                                        //无密码提示
                                        Thread thread1 = new Thread(() -> {
                                            Looper.prepare();
                                            //log.e("无密码固件 "," " );
                                            Toast.makeText(MainActivity.this, R.string.nopassword, Toast.LENGTH_SHORT).show();
                                            Looper.loop();
                                        });
                                        thread1.start();
                                    }

                                    try {
                                        if (ceshi == 0) {
                                            if (true) {
                                                Thread thread = new Thread(new Runnable() {//进度显示进程
                                                    @Override
                                                    public void run() {
                                                        EPD_total_progress[0] = 0;
                                                        while (true) {
                                                            EPD_total_progress[0] = EPD_send.Get_EPD_total_progress();
                                                            if (EPD_total_progress[0] == -1 || whether_succeed[0] == 0) {//如果返回-1 或者
                                                                break;
                                                            }
                                                            setStatusBody(getString(R.string.txing) + EPD_total_progress[0] + "%");//显示当前进度
                                                            if (EPD_total_progress[0] == 100) { //发送成功
                                                                break;
                                                            }
                                                            SystemClock.sleep(10);
                                                        }
                                                        if (EPD_total_progress[0] == -1 || whether_succeed[0] != 1) {
                                                            setStatusBody(getString(R.string.txfail)); //显示 失败 字符串
                                                        } else {
                                                            setStatusBody(getString(R.string.txsuccess));//显示 成功 字符串
                                                        }
                                                    }
                                                });//进度显示进程 END
                                                thread.start();//进度显示进程 开启线程

                                                //NFC异常中断
                                                whether_succeed[0] = EPD_send.writeTag(Size_Flag, bmp_send);//发送函数
                                                if (whether_succeed[0] == 1) {//发送成功
                                                    success = true;

                                                    runOnUiThread(() -> checkNFCpopwindow.dismiss());
                                                    Success_Sound_Effects();

                                                } else {//发送失败
                                                    if (whether_succeed[0] == 2) {
                                                        //log.e(" E ", " 图片大小错误");
                                                    }
                                                    Looper.prepare();
                                                    Toast.makeText(MainActivity.this, R.string.txfail, Toast.LENGTH_LONG).show();
                                                    Looper.loop();
                                                }
                                            }
                                        } else {//测试使用 ///////////////////////////////////////////
                                    /*
                                    if (true) {
                                        Thread thread = new Thread(new Runnable() {//进度显示进程
                                            @Override
                                            public void run() {
                                                EPD_total_progress[0] = 0;
                                                while (true) {
                                                    EPD_total_progress[0] = msp_send.a();
                                                    if (EPD_total_progress[0] == -1 || whether_succeed[0] == 0) {//如果返回-1 或者
                                                        break;
                                                    }
                                                    setStatusBody(getString(R.string.txing) + EPD_total_progress[0] + "%");//显示当前进度
                                                    if (EPD_total_progress[0] == 100) { //发送成功
                                                        break;
                                                    }
                                                    SystemClock.sleep(10);
                                                }
                                                if (EPD_total_progress[0] == -1 || whether_succeed[0] != 1) {
                                                    setStatusBody(getString(R.string.txfail)); //显示 失败 字符串
                                                } else {
                                                    setStatusBody(getString(R.string.txsuccess));//显示 成功 字符串
                                                }
                                            }
                                        });//进度显示进程 END
                                        thread.start();//进度显示进程 开启线程

                                        //NFC异常中断
                                        whether_succeed[0] = msp_send.a(Size_Flag, bmp_send);//发送函数
                                        if (whether_succeed[0] == 1) {//发送成功
                                            success = true;

                                            runOnUiThread(() -> checkNFCpopwindow.dismiss());
                                            Success_Sound_Effects();

                                        } else {//发送失败
                                            if (whether_succeed[0] == 2) {
                                                //log.e(" E ", " 图片大小错误");
                                            }
                                            Looper.prepare();
                                            Toast.makeText(MainActivity.this, R.string.txfail, Toast.LENGTH_LONG).show();
                                            Looper.loop();
                                        }
                                    }
                                    */
                                        }
                                    } finally {
                                        try {
                                            if (!success) {
                                                runOnUiThread(() -> checkNFCpopwindow.dismiss());
                                            }
                                            tntagQ.close();
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        }
                                    }//NFC异常中断END
                                    // 验证密码通过 或 者没有设置密码END
                                } else if (Password_validation[0] == 2) {//密码错误
                                    Looper.prepare();
                                    Toast.makeText(MainActivity.this, R.string.password_error, Toast.LENGTH_LONG).show();
                                    Looper.loop();
                                    //log.e(" NFC"," 密码错误");
                                }
                            }
                        };
                        t.start();
                }

            }
        }

    }


    private void showPictureDialog() {
        //log.e("showPictureDialog "," ");
        if(Size_Flag==1) {
            CropImage.activity()
                    .setGuidelines(CropImageView.Guidelines.ON)
                    .setFixAspectRatio(true)
                    .setAspectRatio(250, 128)
                    .start(this);
        } else {
            CropImage.activity()
                    .setGuidelines(CropImageView.Guidelines.ON)
                    .setFixAspectRatio(true)
                    .setAspectRatio(EPD_width[Size_Flag], EPD_high[Size_Flag])
                    .start(this);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        ////log.e("onActivityResult "," requestCode");
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==0x11&&resultCode==0x11)
        {
            Bundle bundle=data.getExtras();
            Password_len=bundle.getInt("password_lenght");
            char[] password=bundle.getCharArray("password");
            for(int i=0;i<Password_len;i++)
            {
                Password[i]=password[i];
            }
        }
        switch(requestCode){
            case CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE:
                ////log.e("CROP_IMAGE_ACTIVITY_REQUEST_CODE "," ");
                CropImage.ActivityResult result = CropImage.getActivityResult(data);
                //File temp = new File(Environment.getExternalStorageDirectory() .getAbsolutePath()+ "/Android/data/" + getPackageName()
                 //       + "/" + System.currentTimeMillis() + ".png");
                File temp = new File(getFileRoot(MainActivity.this)+ "/" + System.currentTimeMillis() + ".png");



                lastBipmapName=temp.getName();
                SetOrGetInfo.getInstance().setLastPicName(this,"lastBipmapName",lastBipmapName);

                if (resultCode == RESULT_OK) {
                    Uri contentURI = result.getUri();
                    try {
                        bmp_raw = MediaStore.Images.Media.getBitmap(this.getContentResolver(), contentURI);
                        FileOutputStream fos = new FileOutputStream(temp);
                        bmp_raw.compress(Bitmap.CompressFormat.PNG, 30, fos);
                        fos.flush();
                        fos.close();
                        Matrix matrix = new Matrix();
                        //matrix.postRotate(90);
                        if(Size_Flag==1)
                        {bmp_raw = Bitmap.createScaledBitmap(bmp_raw, 250, 128, false);}
                        else
                        {bmp_raw = Bitmap.createScaledBitmap(bmp_raw, EPD_width[Size_Flag], EPD_high[Size_Flag], false);}
                        //{bmp_raw = Bitmap.createScaledBitmap(bmp_raw, EPD_width[Size_Flag], EPD_width[Size_Flag], false);}
                        bmp0 = bmp_raw;
                        bmp_raw = Bitmap.createBitmap(bmp_raw, 0, 0, bmp_raw.getWidth(), bmp_raw.getHeight(), matrix, true);
                        Apply_filer();
                        listview_init();
                        //Appcommon mappcommon = (Appcommon)getApplication();
                        switch (EPD_send.checkedIndex){//switch (checkedIndex){
                            case 0:
                                bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                                mappcommon.setBitmap(bmp0);
                                break;
                            case 1:
                                bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                                mappcommon.setBitmap(bmp1);
                                break;
                            case 2:
                                bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                                mappcommon.setBitmap(bmp2);
                                break;
                            case 3:
                                bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                                mappcommon.setBitmap(bmp3);
                                break;
                            case 4:
                                bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                                mappcommon.setBitmap(bmp4);
                                break;
                        }

                        //setStatusBody(getString(R.string.txready));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE) {
                    Exception error = result.getError();
                }
                break;
            case Appcommon.REQUEST_GALLERY_CODE:
                if(resultCode==0){
                    // Log.v("REQUEST_GALLERY_CODE","未选择数据");
                    break;
                }else {
                    resultBitmapPath = data.getStringExtra("galleryImagePath");
                    Log.v("galleryImagePath","MainActivity="+resultBitmapPath);
                    if (resultBitmapPath != null) {

                        String fName = resultBitmapPath.trim();
                        String fileName = fName.substring(fName.lastIndexOf("/")+1);
                        //log.e("resultBitmapPath","fileName="+fileName);

                        bmp_raw = BitmapFactory.decodeFile(resultBitmapPath);
                        Log.v("resultBitmapPath","Width="+bmp_raw.getWidth());
                        Log.v("resultBitmapPath","Height="+bmp_raw.getHeight());


                        bitmap_init(fileName);
                        Apply_filer();
                        click_init();
                        listview_init();
                        //设置对比度和亮度的数值
                    }
                }
                //Log.v("galleryImagePath",bitmapPath);
                break;
        }
    }
    //黑白
    public Bitmap IMG_inv(Bitmap bmptemp) {
        int[] intArray = new int[bmptemp.getWidth() * bmptemp.getHeight()];
        //copy pixel data from the Bitmap into the 'intArray' array
        bmptemp.getPixels(intArray, 0, bmptemp.getWidth(), 0, 0, bmptemp.getWidth(), bmptemp.getHeight());
        int length = bmptemp.getWidth() * bmptemp.getHeight();
        for (int i = 0; i < length; i++) {
            // If the bitmap is in ARGB_8888 format
            if ((intArray[i] & 0x000000ff) < 128) {
                intArray[i] = img_inv ? 0xffffffff : 0xff000000;
            } else intArray[i] = img_inv ? 0xff000000 : 0xffffffff;
        }
        if(Size_Flag==1)
        {bmptemp.setPixels(intArray, 0, 250, 0, 0, 250, 128);}
        else
        {bmptemp.setPixels(intArray, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);}
        //{bmp_raw = Bitmap.createScaledBitmap(bmp_raw, EPD_width[Size_Flag], EPD_width[Size_Flag], false);}
        bmptemp = bmptemp.copy(Bitmap.Config.ARGB_8888, true);
        return bmptemp;
    }

    /************************************************************************************
     * 剔出出图片黑色部分
     ************************************************************************************/
    Bitmap BMP_extract_black(Bitmap src_bmp){
        Bitmap bmp_black_white;
        src_bmp = Bitmap.createScaledBitmap(src_bmp, bmp.getWidth(), bmp.getHeight(), false);

        bmp_black_white = IMG_inv(src_bmp.copy(Bitmap.Config.ARGB_8888, true));
        return bmp_black_white;
    }
    /************************************************************************************
     * 剔出出图片红色部分
     ************************************************************************************/
    Bitmap  BMP_extract_red(Bitmap src_bmp){
        Bitmap bmp_red;
        src_bmp = Bitmap.createScaledBitmap(src_bmp, bmp.getWidth(), bmp.getHeight(), false);
        PicAlgorithm picAlgorithm = new PicAlgorithm(src_bmp);

        bmp_red = picAlgorithm.getRed_Black_White_Bitmap();
        return bmp_red;
    }
    /************************************************************************************
     * 将两张图片合并  参数2图片的数据优先，白色忽略  复制图片进来  不然会将图片数据清除
     ************************************************************************************/
    private Bitmap mergeThumbnailBitmap(Bitmap firstBitmap, Bitmap secondBitmap) {
        Bitmap firstBitmap_t = firstBitmap.copy(firstBitmap.getConfig(),true);
        Canvas canvas = new Canvas(firstBitmap_t);
        Paint paint2 = new Paint();
        ColorMatrix cm;
        cm = new ColorMatrix(new float[]{
                1, 0, 0, 0, 255,//保证红色为绝对红
                0, 1, 0, 0, 0,
                0, 0, 1, 0, 0,
                -1,-1,-1, 0, 765 //白色区域透明度为0
        });
        paint2.setColorFilter(new ColorMatrixColorFilter(cm));//将白色区域转换为透明度0
        canvas.drawBitmap(firstBitmap_t, 0, 0, null);
        canvas.drawBitmap(secondBitmap, 0,0,paint2);//将红色像素画到黑白图上
        return firstBitmap_t;
    }


    //1.54 nfc 供应商提供的算法  耗时比较大  大分辨率的屏幕建议不要使用
    //思路  先抖动黑色  然后抖动红色   二合一  红色优先
    /*
    Bitmap Dithering_algorithm_1_54B(Bitmap bmp_T) {
        Bitmap Bit_T1 = bmp_T.copy(Bitmap.Config.ARGB_8888, true);//先传值
        int[] RedDithPixels = new int[EPD_width[Size_Flag] * EPD_high[Size_Flag]];
        Bit_T1.getPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);
        RedDithPixels = EPD_send.GetRBWC(RedDithPixels, redrange_lvl);
        Bit_T1.setPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);

        Bit_T1.getPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);
        RedDithPixels = EPD_send.GetDitherRedC(RedDithPixels, 0);

        Bitmap bmp_T2;
        bmp_T2 = Bitmap.createBitmap(Bit_T1.getWidth(), Bit_T1.getHeight(),  Bitmap.Config.ARGB_8888);
        bmp_T2.setPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0,  EPD_width[Size_Flag], EPD_high[Size_Flag]);
        return bmp_T2;
    }
     */





    void set_image_change()
    {
        Filter myFilter = new com.zomato.photofilters.imageprocessors.Filter();
        //myFilter.clearSubFilters();
        myFilter.addSubFilter(new BrightnessSubfilter(bw_lvl - 50));
        myFilter.addSubFilter(new ContrastSubfilter(contra_lvl));
        Utils utils = new Utils();
        if(EPD_type[Size_Flag] == 1) {

            //if(Size_Flag == 7) {
            //initListBitmap_2(bmp);
            bmp = bmp_raw.copy(Bitmap.Config.ARGB_8888, true);//先传值
            bmp = myFilter.processFilter(bmp);

            Bitmap bmp_T1 = bmp.copy(Bitmap.Config.ARGB_8888, true);
            Bitmap bmp_T2 = bmp.copy(Bitmap.Config.ARGB_8888, true);
            if(Size_Flag !=10) {
                bmp0 = mergeThumbnailBitmap(IMG_inv(bmp_T1), IMG_inv(BMP_extract_red(bmp_T2)));


                bmp_T1 = utils.floydSteinbergDithering(bmp.copy(Bitmap.Config.ARGB_8888, true));
                bmp_T2 = utils.floydSteinbergDithering(BMP_extract_red(bmp.copy(Bitmap.Config.ARGB_8888, true)));
                //先将图片复制  再将图片提取红色   再抖动  在二合一 mergeThumbnailBitmap后面参数是除了白色之外的 所有其他颜色都是红色

                bmp1 = mergeThumbnailBitmap(bmp_T1, bmp_T2);

                bmp2 = bmp.copy(Bitmap.Config.ARGB_8888, true);//先传值

                bmp_T1 = ImageFilter.applyFilter(bmp, ImageFilter.Filter.BLOCK);
                bmp_T2 = ImageFilter.applyFilter(BMP_extract_red(bmp), ImageFilter.Filter.BLOCK);
                bmp2 = mergeThumbnailBitmap(bmp_T1, bmp_T2);


                //提供的算法
                if(Version_switch == 1){
                    //bmp3 = Dithering_algorithm_1_54B(bmp);
                }else {
                    if(Size_Flag !=8) {
                        ESP32_dithering_algorithm Aithering_algorithm = new ESP32_dithering_algorithm();
                        bmp3 = Aithering_algorithm.createIndexedImage(bmp.copy(Bitmap.Config.ARGB_8888, true), 1);
                    }
                    else {
                        bmp3 = CmdHandler.Picture_Dither154(bmp.copy(Bitmap.Config.ARGB_8888, true), 1);
                    }
                }
            }
            else
            {
                //ESP32_dithering_algorithm Aithering_algorithm = new  ESP32_dithering_algorithm();
                //bmp0= Aithering_algorithm.IMG_Block(bmp.copy(Bitmap.Config.ARGB_8888, true));
                //bmp1 = Aithering_algorithm.createIndexedImage(bmp.copy(Bitmap.Config.ARGB_8888, true),2);
                bmp0= CmdHandler.Picture_Block154(bmp.copy(Bitmap.Config.ARGB_8888, true),2);
                bmp1 = CmdHandler.Picture_Dither154(bmp.copy(Bitmap.Config.ARGB_8888, true),2);
            }




/*
            bmp_T1 = ImageFilter.applyFilter(bmp, ImageFilter.Filter.SKETCH);
            bmp_T2 = ImageFilter.applyFilter(BMP_extract_red(bmp), ImageFilter.Filter.SKETCH);
            bmp3 = mergeThumbnailBitmap(bmp_T1, bmp_T2);

            bmp_T1 = ImageFilter.applyFilter(bmp, ImageFilter.Filter.NEON, 255, 255, 255);
            bmp_T2 = ImageFilter.applyFilter(BMP_extract_red(bmp), ImageFilter.Filter.NEON, 255, 255, 255);
            bmp4 = mergeThumbnailBitmap(bmp_T1, bmp_T2);
*/

        }else {
            bmp = bmp_raw.copy(Bitmap.Config.ARGB_8888, true);
            bmp = myFilter.processFilter(bmp);

            bmp0 = bmp.copy(Bitmap.Config.ARGB_8888, true);
            bmp0 = IMG_inv(bmp0);

            bmp1 = bmp.copy(Bitmap.Config.ARGB_8888, true);
            bmp1 = utils.floydSteinbergDithering(bmp1);

            bmp2 = ImageFilter.applyFilter(bmp, ImageFilter.Filter.BLOCK);
            bmp2 = bmp2.copy(Bitmap.Config.ARGB_8888, true);

            bmp3 = ImageFilter.applyFilter(bmp, ImageFilter.Filter.SKETCH);
            bmp3 = bmp3.copy(Bitmap.Config.ARGB_8888, true);

/*
            Bitmap Bit_T1 = bmp.copy(Bitmap.Config.ARGB_8888, true);//先传值
            int[] RedDithPixels = new int[EPD_width[Size_Flag] * EPD_high[Size_Flag]];
            Bit_T1.getPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag],  EPD_high[Size_Flag]);
            RedDithPixels = GetRBWC(RedDithPixels);
            Bit_T1.setPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag],  EPD_high[Size_Flag]);

            Bitmap bmp_red_dith0;
            bmp_red_dith0 = Bit_T1.copy(Bitmap.Config.ARGB_8888, true);

            Bit_T1.getPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);
            RedDithPixels = GetDitherRedC(RedDithPixels, 0);
            bmp_red_dith0.setPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);
            bmp3 = bmp.copy(Bitmap.Config.ARGB_8888, true);
            bmp3.setPixels(RedDithPixels, 0, EPD_width[Size_Flag], 0, 0,  EPD_width[Size_Flag], EPD_high[Size_Flag]);

            bmp4 = ImageFilter.applyFilter(bmp, ImageFilter.Filter.NEON, 255, 255, 255);
            bmp4 = bmp4.copy(Bitmap.Config.ARGB_8888, true);
 */

        }
    }


    void Apply_filer() {
        ////log.e(" Apply_filer","1");
        Filter myFilter = new com.zomato.photofilters.imageprocessors.Filter();
        //myFilter.clearSubFilters();
        myFilter.addSubFilter(new BrightnessSubfilter(bw_lvl - 50));
        myFilter.addSubFilter(new ContrastSubfilter(contra_lvl));

        set_image_change();

        myAdapter.notifyDataSetChanged();
    }

    //180度
    void imagerotate() {
        int[] intArray = new int[bmp.getWidth() * bmp.getHeight()];
        //copy pixel data from the Bitmap into the 'intArray' array
        bmp.getPixels(intArray, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        int length = bmp.getWidth() * bmp.getHeight();
        int[] newintArray = new int[length];
        for (int i = 0; i < length; i++) {
            newintArray[i] = intArray[length - i - 1];
        }
        if(Size_Flag==1)
        {bmp.setPixels(newintArray, 0, 250, 0, 0, 250, 128);}
        else
        {bmp.setPixels(newintArray, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);}
        //{bmp_raw = Bitmap.createScaledBitmap(bmp_raw, EPD_width[Size_Flag], EPD_width[Size_Flag], false);}
        bmp = bmp.copy(Bitmap.Config.ARGB_8888, true);

        bmp_raw = bmp.copy(Bitmap.Config.ARGB_8888, true);

        set_image_change();
        mData = getData();
        myAdapter.notifyDataSetChanged();


    }

    //镜像
    void imagecontrast() {
        ////log.e("imagecontrast "," imagecontrast");
        int[] intArray = new int[bmp.getWidth() * bmp.getHeight()];
        //copy pixel data from the Bitmap into the 'intArray' array
        bmp.getPixels(intArray, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        int length = bmp.getWidth() * bmp.getHeight();
        int[] newintArray = new int[length];
        for (int i = 0; i < length; i++) {
            newintArray[i] = (~intArray[i]) | 0xff000000;
        }
        if(Size_Flag==1)
        {bmp.setPixels(newintArray, 0, 250, 0, 0, 250, 128);}
        else
        {bmp.setPixels(newintArray, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);}
        //{bmp_raw = Bitmap.createScaledBitmap(bmp_raw, EPD_width[Size_Flag], EPD_width[Size_Flag], false);}
        bmp = bmp.copy(Bitmap.Config.ARGB_8888, true);

        bmp_raw = bmp.copy(Bitmap.Config.ARGB_8888, true);

        bmp0 = bmp0.copy(Bitmap.Config.ARGB_8888, true);
        bmp0 = img_inverse(bmp0);

        bmp1 = bmp1.copy(Bitmap.Config.ARGB_8888, true);
        bmp1 = img_inverse(bmp1);

        bmp2 = bmp2.copy(Bitmap.Config.ARGB_8888, true);
        bmp2 = img_inverse(bmp2);

        bmp3 = bmp3.copy(Bitmap.Config.ARGB_8888, true);
        bmp3 = img_inverse(bmp3);
//这里注释引起的异常
        bmp4 = bmp4.copy(Bitmap.Config.ARGB_8888, true);
        bmp4 = img_inverse(bmp4);





        mData = getData();
        myAdapter.notifyDataSetChanged();
        switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
            case 0:
                bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp0);
                break;
            case 1:
                bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp1);
                break;
            case 2:
                bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp2);
                break;
            case 3:
                bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp3);
                break;
            case 4:
                bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp4);
                break;
        }

    }
    //图片反色
    public  Bitmap img_inverse(Bitmap imgsrc) {
        ////log.e("img_inverse "," img_inverse");
        int[] intArray = new int[imgsrc.getWidth() * imgsrc.getHeight()];
        //copy pixel data from the Bitmap into the 'intArray' array
        imgsrc.getPixels(intArray, 0, imgsrc.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        int length = imgsrc.getWidth() * imgsrc.getHeight();
        int[] newintArray = new int[length];
        for (int i = 0; i < length; i++) {
            if(intArray[i] == 0xffff0000){
                newintArray[i] = 0xffff0000;
            }else {
                newintArray[i] = (~intArray[i]) | 0xff000000;
            }
        }
        if(Size_Flag==1)
        {imgsrc.setPixels(newintArray, 0, 250, 0, 0, 250, 128);}
        else
        {imgsrc.setPixels(newintArray, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);}
        return imgsrc.copy(Bitmap.Config.ARGB_8888, true);
    }




    //镜像
    void imagexmirror() {
        ////log.e("imagexmirror "," imagexmirror");
        int[] intArray = new int[bmp.getWidth() * bmp.getHeight()];
        //copy pixel data from the Bitmap into the 'intArray' array
        bmp.getPixels(intArray, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        int length = bmp.getWidth() * bmp.getHeight();
        int lengthW = bmp.getWidth();
        int lengthH = bmp.getHeight();
        int[] newintArray = new int[length];
        for (int i = 0; i < lengthH; i++) {
            for (int j = 0; j < lengthW; j++) {
                if(Size_Flag==1)
                {newintArray[i * 250 + j] = intArray[250 * (i + 1) - j - 1];}
                else
                {newintArray[i * EPD_width[Size_Flag] + j] = intArray[EPD_width[Size_Flag] * (i + 1) - j - 1];}
            }
        }
        if(Size_Flag==1)
        {bmp.setPixels(newintArray, 0, 250, 0, 0, 250, 128);}
        else
        {bmp.setPixels(newintArray, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);}

        bmp = bmp.copy(Bitmap.Config.ARGB_8888, true);
        bmp_raw = bmp.copy(Bitmap.Config.ARGB_8888, true);
        set_image_change();

        mData = getData();
        myAdapter.notifyDataSetChanged();

        //Appcommon mappcommon = (Appcommon)getApplication();
        switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
            case 0:
                bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp0);
                break;
            case 1:
                bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp1);
                break;
            case 2:
                bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp2);
                break;
            case 3:
                bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp3);
                break;
            case 4:
                bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp4);
                break;
        }
    }
    //上下颠倒
    void imageymirror() {
        ////log.e("imageymirror "," imageymirror");
        int[] intArray = new int[bmp.getWidth() * bmp.getHeight()];
        //copy pixel data from the Bitmap into the 'intArray' array
        bmp.getPixels(intArray, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        int length = bmp.getWidth() * bmp.getHeight();
        int lengthW = bmp.getWidth();
        int lengthH = bmp.getHeight();
        int[] newintArray = new int[length];
        for (int i = 0; i < lengthH; i++) {
            for (int j = 0; j < lengthW; j++) {
                if(Size_Flag==1)
                {newintArray[i * 250 + j] = intArray[250 * (127 - i) + j];}
                else
                {newintArray[i * EPD_width[Size_Flag] + j] = intArray[EPD_width[Size_Flag] * (EPD_high[Size_Flag] - 1 - i) + j];}
                //BMP数据位置颠倒，总数据 = 长 * （宽 - 1）
            }
        }
        if(Size_Flag==1)
        {bmp.setPixels(newintArray, 0, 250, 0, 0, 250, 128);}
        else
        {bmp.setPixels(newintArray, 0, EPD_width[Size_Flag], 0, 0, EPD_width[Size_Flag], EPD_high[Size_Flag]);}

        bmp = bmp.copy(Bitmap.Config.ARGB_8888, true);
        bmp_raw = bmp.copy(Bitmap.Config.ARGB_8888, true);
        set_image_change();

        mData = getData();
        myAdapter.notifyDataSetChanged();

        //Appcommon mappcommon = (Appcommon)getApplication();
        switch (EPD_send.checkedIndex) {//switch (checkedIndex) {
            case 0:
                bmp_send = bmp0.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp0);
                break;
            case 1:
                bmp_send = bmp1.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp1);
                break;
            case 2:
                bmp_send = bmp2.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp2);
                break;
            case 3:
                bmp_send = bmp3.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp3);
                break;
            case 4:
                bmp_send = bmp4.copy(Bitmap.Config.ARGB_8888, true);
                mappcommon.setBitmap(bmp4);
                break;
        }
    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.iv_bright_contrast_yes){
            linearLayout.setVisibility(View.VISIBLE);
            rl_bright.setVisibility(View.INVISIBLE);
            //rl_colour.setVisibility(View.INVISIBLE);
            SetOrGetInfo.getInstance().setProgress(this,lastBipmapName+"brightProgress",bright_NO);
            SetOrGetInfo.getInstance().setProgress(this,lastBipmapName+"contrastProgress",contrast_NO);
            SetOrGetInfo.getInstance().setProgress(this,lastBipmapName+"contrastcolours",contrast_NO);
        }else if(v.getId() == R.id.image_menu_left){
            linearLayout.setVisibility(View.GONE);
            rl_contrast.setVisibility(View.GONE);
            rl_bright.setVisibility(View.VISIBLE);

            if(EPD_type[Size_Flag] == 1){
                LinearLayout_colours.setVisibility(View.VISIBLE);
            }else {

                LinearLayout_colours.setVisibility(View.GONE);
            }


            //rl_colour.setVisibility(View.VISIBLE);
        }else if(v.getId() == R.id.image_add_text){
            //输入文字界面
            Intent intent=new Intent(MainActivity.this,EditTextActivity.class);
            startActivityForResult(intent,Appcommon.REQUEST_GALLERY_CODE);
        }
    }

    private void installButton90to180() {
        final AllAngleExpandableButton button = (AllAngleExpandableButton) findViewById(R.id.button_expandable_90_180);
        final List<ButtonData> buttonDatas = new ArrayList<>();
        int[] drawable = {R.drawable.plus,R.drawable.ic_rotate,R.drawable.ic_vertical, R.drawable.ic_horizontal,R.drawable.ic_contrast};
        int[] color = {R.color.bt_bg, R.color.bt_bg, R.color.bt_bg, R.color.bt_bg,R.color.bt_bg};
        for (int i = 0; i < 5; i++) {
            ButtonData buttonData;
            if (i == 0) {
                buttonData = ButtonData.buildIconButton(this, drawable[i], 15);
            } else {
                buttonData = ButtonData.buildIconButton(this, drawable[i], 0);
            }
            buttonData.setBackgroundColorId(this, color[i]);
            buttonDatas.add(buttonData);
        }
        button.setButtonDatas(buttonDatas);
        button.setButtonEventListener(new ButtonEventListener() {
            @Override
            public void onButtonClicked(int index) {
                //showToast("clicked index:" + index);

                if(1==index){
                    imagerotate();

                } else if(2==index){

                    imageymirror();

                }else if(3==index){
                    imagexmirror();

                }else if(4==index){
                    imagecontrast();

                }
            }
            @Override
            public void onExpand() {
                // toast("onExpand");
            }

            @Override
            public void onCollapse() {
                // toast("onCollapse");
            }
        });
    }
    private String maxName() {
       //storageDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Android/data/" + getPackageName()
       //         + "/");
        storageDir = new File(getFileRoot(MainActivity.this)+ "/");

        files = storageDir.listFiles();

        List<Long> nameList = new ArrayList<>();
        if(files==null){
            return null;
        }

        for (File file : files) {
            if (file.getName().endsWith(".png")) {
                String s = file.getName().substring(0, file.getName().lastIndexOf("."));
                long l = Long.parseLong(s);
                nameList.add(l);
            }
        }
        if(nameList.size()==0){
            return null;
        }
        Long i = Collections.max(nameList);
        return i+".png";
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }










    //获取版本号
    public String getVersonCode(){
        String versionName=null;
        try {
            PackageInfo packageInfo= getPackageManager().getPackageInfo(getPackageName(), 0);

            versionName= packageInfo.versionName;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return versionName;
    }
    public void updateApp(String appPkg, String marketPkg) {
        //final String appPackageName = "fusens.cdchen.sticker";
        try {
            if (TextUtils.isEmpty(appPkg)) return;

            Uri uri = Uri.parse("market://details?id=" + appPkg);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            if (!TextUtils.isEmpty(marketPkg)) {
                intent.setPackage(marketPkg);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            Log.v("launchAppDetail","launchAppDetail异常");
            Intent intent=new Intent(this,WebViewActivity.class);
            startActivity(intent);
        }
    }

    private void checkNFCpopwindow(){
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        //user_icon替换成你自己的layout
        @SuppressLint("InflateParams") View popupWindow = layoutInflater.inflate(R.layout.check_nfc_info, null);

        checkNFCpopwindow = new PopupWindow(popupWindow, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        checkNFCpopwindow.setOutsideTouchable(true);

        //这是设置popupwindow出现的动画
        checkNFCpopwindow.setAnimationStyle(R.style.check_popwin);
        //ll_root是你要依赖哪个控件出现，这里是跟布局的控件id，Gravity是你要从哪里出来，这里是底部。然后后两位是x，y方向的偏移量。

    }
}
