package waveshare.feng.nfctag.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import waveshare.feng.nfctag.R;

public class InputPasswordActivity extends AppCompatActivity{
    //上次按下返回键的系统时间
    private long lastBackTime = 0;
    //当前按下返回键的系统时间
    private long currentBackTime = 0;
    Bundle bundle=new Bundle();
    private ImageView iv_back;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_password);
        iv_back=findViewById(R.id.iv_back);
        iv_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    public void onSave(View view) {
        String password_str=((EditText)findViewById(R.id.password_edit)).getText().toString();
        if(!"".equals(password_str)&&password_str.length()>=4)
        {   int password_lenght=password_str.length();
            char[] password_char=password_str.toCharArray();
            bundle.putCharArray("password",password_char);
            bundle.putInt("password_lenght",password_lenght);
            Intent intent=getIntent();
            intent.putExtras(bundle);
            setResult(0x11,intent);
            finish();
        }
        else
        {
            Toast.makeText(InputPasswordActivity.this, R.string.password_check,Toast.LENGTH_LONG).show();
        }

    }
    public void onBack(View view) {
        finish();
    }
}
