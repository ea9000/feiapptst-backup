package waveshare.feng.nfctag.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;

import waveshare.feng.nfctag.R;

public class HelpActivity extends AppCompatActivity {
   private WebView webView;
   private String url;
    private ImageView iv_back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        webView=findViewById(R.id.webView);
        iv_back=findViewById(R.id.iv_back);
        iv_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        url= "";
         //"http://www.waveshare.net/wiki/4.2inch_NFC-Powered_e-Paper";
        //url= "http://anytag.fusens.com.cn/index.php/anytag-composer-user-guide/";
        webView.loadUrl(url);
    }
}
