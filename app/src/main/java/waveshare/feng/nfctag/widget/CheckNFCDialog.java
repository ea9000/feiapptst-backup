package waveshare.feng.nfctag.widget;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import waveshare.feng.nfctag.R;


public class CheckNFCDialog extends Dialog {
    private Button yes;//确定按钮
    private Button no;//取消按钮
    private TextView messageTv;//消息提示文本
    private String messageStr;//从外界设置的消息文本
    private ClickListener clickListener;//取消按钮被点击了的监听器


    public CheckNFCDialog(Context context) {
        super(context, R.style.CheckNFCDialog);
    }

    public void setMessageTv(TextView messageTv) {
        if(TextUtils.isEmpty(messageStr)){
            messageTv.setText(messageStr);
        }
    }

    public void setClickListener(ClickListener clickListener) {
        this.clickListener = clickListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.check_nfc_dialoglayout);
        initView();


    }
    private void initView(){
         messageTv=findViewById(R.id.message);

        yes=findViewById(R.id.yes);
        no=findViewById(R.id.no);
        yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(clickListener!=null){
                    clickListener.yesClick();
                }
            }
        });
        no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(clickListener!=null){
                    clickListener.noClick();
                }
            }
        });


    }

    public interface ClickListener {
        public void yesClick();

        public void noClick();
    }


}
