package waveshare.feng.nfctag.widget;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import waveshare.feng.nfctag.R;


public class ShowUseNFCDialog extends Dialog {
    ImageView showPic;
    ImageView iv_phone;
    Context context;
    String url;






    public ShowUseNFCDialog(Context context, String url) {
        super(context, R.style.ShowPicDialog);
        this.url=url;
        this.context=context;
    }




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.show_usenfc_dialoglayout);
        initView();
        initData();


    }
    private void initView(){
        /*showPic=findViewById(R.id.showPic);*/
        iv_phone=findViewById(R.id.iv_phone);

    }
    private void initData(){
        /*Bitmap bmp= BitmapFactory.decodeFile(url);
        showPic.setImageBitmap(bmp);*/
        Animation translateAnimation = AnimationUtils.loadAnimation(context, R.anim.view_anim);
// 步骤2:创建 动画对象 并传入设置的动画效果xml文件
         iv_phone.startAnimation(translateAnimation);

    }




}
