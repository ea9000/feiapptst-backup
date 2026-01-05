package waveshare.feng.nfctag.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Environment;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import waveshare.feng.nfctag.R;

public class EditTextActivity extends AppCompatActivity implements View.OnClickListener,SeekBar.OnSeekBarChangeListener {
    Bitmap editBip;
    Canvas canvas;
    EditText et_input;
    TextView tv_save,tv_change_textSize,tv_textsize_num,tv_change_textcolor,tv_red_num,
            tv_green_num,tv_blue_num,tv_change_background,tv_change_typeface,tv_typeface1,
            tv_typeface2,tv_typeface3,tv_typeface4;
    ImageView iv_back,iv_dismis;
    PopupWindow changeTextPopupWindow,changeTextcolorPopupWindow,changebgPopuptWindow,changetypefacePopupWindow;
    LayoutInflater layoutInflater;
    RelativeLayout relayout;
    SeekBar seekbar_change_textsize,seekbar_red,seekbar_green,seekbar_blue;
    View choose_color_layout,custom_view;
    View[] views;
    int[] colors;
    String color="#000000";
    Typeface anpen,lanting,wangpen,yingpen;

    private static final int REQUEST_EXTERNAL_STORAGE = 1;
    private static String[] PERMISSIONS_STORAGE = {
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_text);
        verifyStoragePermissions(EditTextActivity.this);
        layoutInflater = LayoutInflater.from(this);
        choose_color_layout = layoutInflater.inflate(R.layout.choose_color_layout, null);
        tv_save=findViewById(R.id.tv_save);
        iv_back=findViewById(R.id.iv_back);
        tv_change_textSize=findViewById(R.id.tv_change_textSize);
        tv_change_textcolor=findViewById(R.id.tv_change_textcolor);
        tv_change_background=findViewById(R.id.tv_change_background);
        tv_change_typeface=findViewById(R.id.tv_change_typeface);

        iv_dismis=choose_color_layout.findViewById(R.id.iv_dismis);
        seekbar_red=choose_color_layout.findViewById(R.id.seekbar_red);
        seekbar_green=choose_color_layout.findViewById(R.id.seekbar_green);
        seekbar_blue=choose_color_layout.findViewById(R.id.seekbar_blue);
        tv_red_num=choose_color_layout.findViewById(R.id.tv_red_num);
        tv_green_num=choose_color_layout.findViewById(R.id.tv_green_num);
        tv_blue_num=choose_color_layout.findViewById(R.id.tv_blue_num);
        custom_view=choose_color_layout.findViewById(R.id.custom_view);

        tv_change_textSize.setOnClickListener(this);
        tv_change_textcolor.setOnClickListener(this);
        tv_change_background.setOnClickListener(this);
        tv_change_typeface.setOnClickListener(this);

        iv_back.setOnClickListener(this);
        et_input=findViewById(R.id.et_input);
        relayout=findViewById(R.id.relayout);
        tv_save.setOnClickListener(this);
        views=new View[]{choose_color_layout.findViewById(R.id.view0),choose_color_layout.findViewById(R.id.view1),choose_color_layout.findViewById(R.id.view2),
                choose_color_layout.findViewById(R.id.view3), choose_color_layout.findViewById(R.id.view4),choose_color_layout.findViewById(R.id.view5),
                choose_color_layout.findViewById(R.id.view6), choose_color_layout.findViewById(R.id.view7),choose_color_layout.findViewById(R.id.view8),
                choose_color_layout.findViewById(R.id.view9), choose_color_layout.findViewById(R.id.view10),choose_color_layout.findViewById(R.id.view11)};
        colors=new int[]{R.color.chooseColor0,R.color.chooseColor1,R.color.chooseColor2,R.color.chooseColor3,R.color.chooseColor4,R.color.chooseColor5,
                R.color.chooseColor6,R.color.chooseColor7,R.color.chooseColor8,R.color.chooseColor9,R.color.chooseColor10,R.color.chooseColor11};

        seekbar_red.setOnSeekBarChangeListener(this);
        seekbar_green.setOnSeekBarChangeListener(this);
        seekbar_blue.setOnSeekBarChangeListener(this);


    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        String redStr="00",greStr="00",blueStr="00";
        if(seekBar.getId() == R.id.seekbar_red){
            tv_red_num.setText(progress+"");
            redStr=toHexString(seekbar_red.getProgress());
            greStr=toHexString(seekbar_green.getProgress());
            blueStr=toHexString(seekbar_blue.getProgress());
            color="#"+redStr+greStr+blueStr;
            custom_view.setBackgroundColor(Color.parseColor(color));
        }else if(seekBar.getId() == R.id.seekbar_green){
            tv_green_num.setText(progress+"");
            redStr=toHexString(seekbar_red.getProgress());
            greStr=toHexString(seekbar_green.getProgress());
            blueStr=toHexString(seekbar_blue.getProgress());
            color="#"+redStr+greStr+blueStr;
            custom_view.setBackgroundColor(Color.parseColor(color));
        }else if(seekBar.getId() == R.id.seekbar_blue){
            tv_blue_num.setText(progress+"");
            redStr=toHexString(seekbar_red.getProgress());
            greStr=toHexString(seekbar_green.getProgress());
            blueStr=toHexString(seekbar_blue.getProgress());
            color="#"+redStr+greStr+blueStr;
            custom_view.setBackgroundColor(Color.parseColor(color));
        }
        /*
        switch(seekBar.getId()){

            case R.id.seekbar_red:
                tv_red_num.setText(progress+"");
                redStr=toHexString(seekbar_red.getProgress());
                greStr=toHexString(seekbar_green.getProgress());
                blueStr=toHexString(seekbar_blue.getProgress());
                color="#"+redStr+greStr+blueStr;
                 custom_view.setBackgroundColor(Color.parseColor(color));
                break;
            case R.id.seekbar_green:
                tv_green_num.setText(progress+"");
                redStr=toHexString(seekbar_red.getProgress());
                greStr=toHexString(seekbar_green.getProgress());
                blueStr=toHexString(seekbar_blue.getProgress());
                color="#"+redStr+greStr+blueStr;
                custom_view.setBackgroundColor(Color.parseColor(color));

                break;
            case R.id.seekbar_blue:
                tv_blue_num.setText(progress+"");
                redStr=toHexString(seekbar_red.getProgress());
                greStr=toHexString(seekbar_green.getProgress());
                blueStr=toHexString(seekbar_blue.getProgress());
                color="#"+redStr+greStr+blueStr;
                custom_view.setBackgroundColor(Color.parseColor(color));
                break;



        }
         */
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.iv_back){
            finish();
        }else if(v.getId() == R.id.tv_save){
            String path=saveBitmap();
            if(path!=null){
                Intent intent = new Intent();
                intent.putExtra("galleryImagePath", path);
                setResult(RESULT_OK, intent);
            }
            Log.v("galleryImagePath","EditTextActivity="+path);
            finish();
        }else if(v.getId() == R.id.tv_change_textSize){
            //更改字体大小
            textSizePopuptWindow();
        }else if(v.getId() == R.id.tv_change_textcolor){
            //更改字体颜色
            textcolorPopuptWindow();
        }else if(v.getId() == R.id.tv_change_background){
            //更改背景颜色
            changebgPopuptWindow();
        }else if(v.getId() == R.id.tv_change_typeface){
            changetypefacePopupWindow();
        }
        /*
        switch(v.getId()){
            case R.id.iv_back:
                finish();
                break;
            case R.id.tv_save:
                String path=saveBitmap();
                if(path!=null){
                    Intent intent = new Intent();
                    intent.putExtra("galleryImagePath", path);
                    setResult(RESULT_OK, intent);
                }
                Log.v("galleryImagePath","EditTextActivity="+path);
                finish();
                break;
            case R.id.tv_change_textSize:
                //更改字体大小
                textSizePopuptWindow();
                break;
            case R.id.tv_change_textcolor:
                //更改字体颜色
                textcolorPopuptWindow();
                break;
            case R.id.tv_change_background:
                //更改背景颜色
                changebgPopuptWindow();
                break;
            case R.id.tv_change_typeface:
                changetypefacePopupWindow();
                break;
        }
         */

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

    //保存文字图片
    private String saveBitmap(){
         /* et_input.setWidth(et_input.getWidth());
                et_input.setHeight(et_input.getHeight());*/
        et_input.setFocusable(false);
        int height=et_input.getHeight();
        int width=et_input.getWidth();

        if(height<300&&width<400){
            editBip=Bitmap.createBitmap(400,300,Bitmap.Config.ARGB_8888);

        }else{
            editBip=Bitmap.createBitmap(et_input.getWidth(),et_input.getHeight(),Bitmap.Config.ARGB_8888);
        }

        canvas=new Canvas(editBip);
        canvas.drawColor(Color.WHITE);
        et_input.draw(canvas);
        // canvas.drawBitmap(editBip, 0,0, null);
        Log.v("et_input","width="+et_input.getWidth());
        Log.v("et_input","height="+et_input.getHeight());

       /* File temp= new File(Environment.getExternalStorageDirectory() .getAbsolutePath()+ "/Android/data/" + getPackageName()
                + "/" + System.currentTimeMillis() + ".png");*/

        File appDir = new File(getFileRoot(EditTextActivity.this));//new File(Environment.getExternalStorageDirectory() .getAbsolutePath() + "/Android/data/" +getPackageName() );

        if(!appDir.exists()){
            appDir.mkdirs();
        }
         File imagefile = new File(appDir.getAbsolutePath() + "/"+ System.currentTimeMillis() + ".png");
        if(!imagefile.exists()){
            try {
                imagefile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(imagefile);
            editBip.compress(Bitmap.CompressFormat.PNG, 95, fos);

            fos.flush();
            fos.close();
            Toast.makeText(EditTextActivity.this, this.getString(R.string.Already_saved),Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return imagefile.getAbsolutePath();

    }
    //更改字体大小的popwindow
    private void textSizePopuptWindow() {
        ImageView iv_dismis;

        View view = layoutInflater.inflate(R.layout.change_textsize_layout, null);
        changeTextPopupWindow = new PopupWindow(view, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        changeTextPopupWindow.setOutsideTouchable(true);
        int textsize=(int)et_input.getTextSize()/3;

        seekbar_change_textsize=view.findViewById(R.id.seekbar_change_textsize);
        tv_textsize_num=view.findViewById(R.id.tv_textsize_num);
        seekbar_change_textsize.setProgress(textsize);
        tv_textsize_num.setText(textsize+"");

        iv_dismis=view.findViewById(R.id.iv_dismis);
        iv_dismis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeTextPopupWindow.dismiss();
            }
        });

        seekbar_change_textsize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, final int progress, boolean fromUser) {

                et_input.setTextSize(progress);
                tv_textsize_num.setText(progress+"");

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        /*changeTextPopupWindow.setBackgroundDrawable(getResources().getColor(R.color.white));*/
        //这是设置popupwindow出现的动画
        changeTextPopupWindow.setAnimationStyle(R.style.popwin_anim_style);
        //ll_root是你要依赖哪个控件出现，这里是跟布局的控件id，Gravity是你要从哪里出来，这里是底部。然后后两位是x，y方向的偏移量。
        changeTextPopupWindow.showAtLocation(relayout, Gravity.BOTTOM, 0, 0);

    }
    private void textcolorPopuptWindow(){

        changeTextcolorPopupWindow = new PopupWindow(choose_color_layout, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        custom_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                et_input.setTextColor(Color.parseColor(color));
                changeTextcolorPopupWindow.dismiss();
            }
        });

        for( int i=0;i<12;i++){
            final int ii = i;
            views[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    et_input.setTextColor(getResources().getColor(colors[ii]));
                    changeTextcolorPopupWindow.dismiss();
                }
            });

        }
        iv_dismis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeTextcolorPopupWindow.dismiss();
            }
        });

        changeTextcolorPopupWindow.setOutsideTouchable(true);
        changeTextcolorPopupWindow.setAnimationStyle(R.style.popwin_anim_style);
        changeTextcolorPopupWindow.showAtLocation(relayout, Gravity.BOTTOM, 0, 0);

    }
    private void changebgPopuptWindow(){
        changebgPopuptWindow = new PopupWindow(choose_color_layout, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        custom_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                et_input.setBackgroundColor(Color.parseColor(color));
                changebgPopuptWindow.dismiss();
            }
        });

        for( int i=0;i<12;i++){
            final int ii = i;
            views[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    et_input.setBackgroundColor(getResources().getColor(colors[ii]));
                    changebgPopuptWindow.dismiss();
                }
            });

        }
        iv_dismis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changebgPopuptWindow.dismiss();
            }
        });

        changebgPopuptWindow.setOutsideTouchable(true);
        changebgPopuptWindow.setAnimationStyle(R.style.popwin_anim_style);
        changebgPopuptWindow.showAtLocation(relayout, Gravity.BOTTOM, 0, 0);

    }

    private String toHexString(int i){
        String str;
        if(i<=15){
            str="0"+Integer.toHexString(i);
        }else{
            str=Integer.toHexString(i);
        }
        return str;

    }
    private void changetypefacePopupWindow(){

        View view = layoutInflater.inflate(R.layout.change_typeface_layout, null);
        ImageView pop_dismis=view.findViewById(R.id.iv_dismis);
        tv_typeface1=view.findViewById(R.id.tv_typeface1);
        tv_typeface2=view.findViewById(R.id.tv_typeface2);
        tv_typeface3=view.findViewById(R.id.tv_typeface3);
        tv_typeface4=view.findViewById(R.id.tv_typeface4);
         anpen=Typeface.createFromAsset(getAssets(),"font/anpen.ttf");
         lanting=Typeface.createFromAsset(getAssets(),"font/lanting.ttf");
         wangpen=Typeface.createFromAsset(getAssets(),"font/wangpen.ttf");
         yingpen=Typeface.createFromAsset(getAssets(),"font/yingpen.ttf");
        tv_typeface1.setTypeface(anpen);
        tv_typeface2.setTypeface(lanting);
        tv_typeface3.setTypeface(wangpen);
        tv_typeface4.setTypeface(yingpen);
        tv_typeface1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                et_input.setTypeface(anpen);
            }
        });
        tv_typeface2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                et_input.setTypeface(lanting);
            }
        });
        tv_typeface3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                et_input.setTypeface(wangpen);
            }
        });
        tv_typeface4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                et_input.setTypeface(yingpen);
            }
        });
        changetypefacePopupWindow = new PopupWindow(view, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);

        pop_dismis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changetypefacePopupWindow.dismiss();
            }
        });

        changetypefacePopupWindow.setOutsideTouchable(true);
        changetypefacePopupWindow.setAnimationStyle(R.style.popwin_anim_style);
        changetypefacePopupWindow.showAtLocation(relayout, Gravity.BOTTOM, 0, 0);


    }
    public static void verifyStoragePermissions(Activity activity) {

        try {
            //检测是否有写的权限
            int permission = ActivityCompat.checkSelfPermission(activity,
                    "android.permission.WRITE_EXTERNAL_STORAGE");
            if (permission != PackageManager.PERMISSION_GRANTED) {
                // 没有写的权限，去申请写的权限，会弹出对话框
                ActivityCompat.requestPermissions(activity, PERMISSIONS_STORAGE,REQUEST_EXTERNAL_STORAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
