package waveshare.feng.nfctag.activity;

import android.animation.Animator;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Environment;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cn.hzw.doodle.DoodleParams;
import cn.hzw.doodle.DoodleView;
import waveshare.feng.nfctag.R;
import waveshare.feng.nfctag.adapter.GalleryListAdapter;
import waveshare.feng.nfctag.widget.CommonDialog;

public class GalleryActivity extends AppCompatActivity  {
    ListView lv_gallery;
    List<Bitmap> bitmapList;
    File storageDir;
    String  path,galleryImagePath;
    List<String> nameList;
    List<String> list;
    Bitmap bmp;
    ImageView iv_back;
    GalleryListAdapter galleryListAdapter;
    Fragment fragment;;
    GridView grid_view;
    ImageView expandedImageView;
    RelativeLayout gallery_reLayoutLayout;
    private Animator mCurrentAnimator;
    private int mShortAnimationDuration;
    TextView tv_cancel,tv_sure,gallery, addText,tv_delete,tv_edit;
    RelativeLayout linearLayout;

    private final static int REQUEST_TO_EDIT_PIC=101;
    public static final String KEY_PARAMS = "key_doodle_params";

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);
        grid_view=findViewById(R.id.grid_view);
        expandedImageView = findViewById(
                R.id.expanded_image);
        gallery=findViewById(R.id.gallery);
        gallery_reLayoutLayout=findViewById(R.id.gallery_reLayoutLayout);
        iv_back=findViewById(R.id.iv_back);
        tv_cancel=findViewById(R.id.tv_cancel);
        tv_sure=findViewById(R.id.tv_sure);
        tv_edit=findViewById(R.id.tv_edit);
        tv_delete=findViewById(R.id.tv_delete);
        linearLayout=findViewById(R.id.linearLayout);
        tv_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                deletePic();
            }
        });
        //addText=findViewById(R.id.addText);

        iv_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                setResult(0);
            }
        });
        tv_edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 涂鸦参数
                DoodleParams params = new DoodleParams();
                params.mIsFullScreen = true;
                // 图片路径
                params.mImagePath =galleryImagePath;
                // 初始画笔大小
                params.mPaintUnitSize = DoodleView.DEFAULT_SIZE;
                // 画笔颜色
                params.mPaintColor = Color.RED;
                // 是否支持缩放item
                params.mSupportScaleItem = false;
                // 启动涂鸦页面
                Intent intent=new Intent(GalleryActivity.this,EditPicActivity.class);
                intent.putExtra(KEY_PARAMS, params);
                startActivityForResult(intent,REQUEST_TO_EDIT_PIC);
            }
        });
        /*addText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(GalleryActivity.this,EditTextActivity.class);
                startActivityForResult(intent,REQUEST_TO_ADD_TEXT);
               // startActivity(intent);
            }
        });*/

        /*fragment=getFragmentManager().findFragmentById(R.id.gallery_framentLayout);
        if (fragment == null) {
            fragment = new GalleryFragment();
            getFragmentManager().beginTransaction().replace(R.id.gallery_framentLayout, fragment, "gallery").commit();
        }*/

        //lv_gallery=findViewById(R.id.lv_gallery);
       // path=Environment.getExternalStorageDirectory().getAbsolutePath() + "/Android/data/" + getPackageName();
        path=getFileRoot(GalleryActivity.this);




        bitmapList=new ArrayList<Bitmap>();
        list=listName();
        if(list!=null){
            Log.v("GalleryActivity_list","list不为空");
            for(String path:list){
                Log.v("GalleryActivity_list","path为"+path);
                bmp= BitmapFactory.decodeFile(path);
                bitmapList.add(bmp);
            }
            galleryListAdapter=new GalleryListAdapter(this,bitmapList);
            grid_view.setAdapter(galleryListAdapter);
            grid_view.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                    grid_view.setVisibility(View.INVISIBLE);
                    ImageView imageView=new ImageView(GalleryActivity.this);
                    imageView.setImageBitmap(bitmapList.get(position));
                    int bitHeight=bitmapList.get(position).getHeight();
                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            bitHeight);
                    View item = grid_view.getChildAt(position-grid_view.getFirstVisiblePosition());
                    //item = getChildAt(position - getFirstVisiblePosition());
                    galleryImagePath=list.get(position);

                    Log.v("galleryImagePath","galleryImagePath"+galleryImagePath);
                    Log.v("galleryImagePath","bitmapList"+bitmapList.get(position));
                    zoomImageFromThumb(item,bitmapList.get(position));
                    linearLayout.setVisibility(View.VISIBLE);

                }
            });
          //  grid_view.setOnItemSelectedListener();
        }else{
            Log.v("GalleryActivity_list","list为空");
        }

    }

    private void deletePic() {
        final CommonDialog dialog=new CommonDialog(this);
        dialog.setTitle(getString(R.string.tips));
        dialog.setMessage(getString(R.string.confirm_delete));

        dialog.setOnClickBottomListener(new CommonDialog.OnClickBottomListener(){
            @Override
            public void onPositiveClick() {
                dialog.dismiss();
               File file=new File(galleryImagePath);
                file.delete();
                freshActivity();
            }

            @Override
            public void onNegtiveClick() {
                dialog.dismiss();
            }
        });
        dialog.show();

    }

    private List<String> listName() {
        /*storageDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Android/data/" + getPackageName()
                + "/");*/
        storageDir=new File(getFileRoot(GalleryActivity.this));
       File[] files = storageDir.listFiles();
         nameList = new ArrayList<String>();
        if(files==null){
            return null;
        }
        for (File file : files) {
            if (file.getName().endsWith(".png")) {
                String s = file.getPath();
                nameList.add(s);
                Log.v("file.getName()","file.getName()"+file.getName());
            }
        }
        Collections.reverse(nameList);
        return nameList;
    }
    private void zoomImageFromThumb(final View thumbView, final Bitmap imageResId) {
        // 如果有动画正在运行，取消这个动画
        if (mCurrentAnimator != null) {
            mCurrentAnimator.cancel();
        }

        // expandedImageView.setImageResource(imageResId);
        expandedImageView.setImageBitmap(imageResId);
        Log.v("imageResId","imageResId"+imageResId);
        // 计算初始小图的边界位置和最终大图的边界位置。
        final Rect startBounds = new Rect();
        final Rect finalBounds = new Rect();
        final Point globalOffset = new Point();

        // 小图的边界就是小ImageView的边界，大图的边界因为是铺满全屏的，所以就是整个布局的边界。
        // 然后根据偏移量得到正确的坐标。
        thumbView.getGlobalVisibleRect(startBounds);
        gallery_reLayoutLayout.getGlobalVisibleRect(finalBounds, globalOffset);
        startBounds.offset(-globalOffset.x, -globalOffset.y);
        Log.v("zoomImageFromThumb","startBounds.offset"+(-globalOffset.x)+","+(-globalOffset.y));
        finalBounds.offset(-globalOffset.x, -globalOffset.y);

        // 计算初始的缩放比例。最终的缩放比例为1。并调整缩放方向，使看着协调。
        float startScale=0;
        Log.v("zoomImageFromThumb","finalBounds.width()="+finalBounds.width());
        Log.v("zoomImageFromThumb","finalBounds.height()="+finalBounds.height());
        Log.v("zoomImageFromThumb","startBounds.width()="+startBounds.width());
        Log.v("zoomImageFromThumb","startBounds.height()="+startBounds.height());

        if ((float) finalBounds.width() / finalBounds.height()
                > (float) startBounds.width() / startBounds.height()) {
            // 横向缩放
            float startWidth = startScale * finalBounds.width();
            float deltaWidth = (startWidth - startBounds.width()) / 2;
            startBounds.left -= deltaWidth;
            startBounds.right += deltaWidth;
        } else {
            // 竖向缩放
            float startHeight = startScale * finalBounds.height();
            float deltaHeight = (startHeight - startBounds.height()) / 2;
            startBounds.top -= deltaHeight;
            startBounds.bottom += deltaHeight;
        }

        // 隐藏小图，并显示大图
        //expandedImageView.setAlpha(0f);
        expandedImageView.setVisibility(View.VISIBLE);

        // 将大图的缩放中心点移到左上角。默认是从中心缩放
        //expandedImageView.setPivotX(0f);
        //expandedImageView.setPivotY(0f);
        //对大图进行缩放动画
       /* AnimatorSet set = new AnimatorSet();
        set.play(ObjectAnimator.ofFloat(expandedImageView, View.X, startBounds.left, finalBounds.left))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.Y, startBounds.top, finalBounds.top))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.SCALE_X, startScale, 1f))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.SCALE_Y, startScale, 1f));
        set.setDuration(mShortAnimationDuration);
        set.setInterpolator(new DecelerateInterpolator());
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mCurrentAnimator = null;
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                mCurrentAnimator = null;
            }
        });
        set.start();
        mCurrentAnimator = set;*/
        // 点击大图时，反向缩放大图，然后隐藏大图，显示小图。
        tv_cancel.setVisibility(View.VISIBLE);
        tv_sure.setVisibility(View.VISIBLE);
        iv_back.setVisibility(View.INVISIBLE);
        gallery.setVisibility(View.INVISIBLE);
        tv_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expandedImageView.setVisibility(View.GONE);
                grid_view.setVisibility(View.VISIBLE);
                iv_back.setVisibility(View.VISIBLE);
                gallery.setVisibility(View.VISIBLE);
                tv_sure.setVisibility(View.INVISIBLE);
                tv_cancel.setVisibility(View.INVISIBLE);
                linearLayout.setVisibility(View.GONE);


            }
        });
        tv_sure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //数据是使用Intent返回
                Intent intent = new Intent();
                //把返回数据存入Intent
                intent.putExtra("galleryImagePath", galleryImagePath);
                //设置返回数据
                setResult(RESULT_OK, intent);
                //关闭Activity
                finish();

            }
        });

       /* expandedImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mCurrentAnimator != null) {
                    mCurrentAnimator.cancel();
                }
                expandedImageView.setVisibility(View.GONE);
                grid_view.setVisibility(View.VISIBLE);
                galleryListAdapter.notifyDataSetChanged();
            }
        });*/
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch(requestCode){
            case REQUEST_TO_EDIT_PIC:
                freshActivity();
               // grid_view.setAdapter(galleryListAdapter);
               // Log.v("REQUEST_TO_ADD_TEXT","list="+ list.toString());
                /*runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        galleryListAdapter.notifyDataSetChanged();
                    }
                });*/

                break;


        }

    }
    private  void freshActivity(){
        expandedImageView.setVisibility(View.GONE);
        grid_view.setVisibility(View.VISIBLE);
        iv_back.setVisibility(View.VISIBLE);
        gallery.setVisibility(View.VISIBLE);
        tv_sure.setVisibility(View.INVISIBLE);
        tv_cancel.setVisibility(View.INVISIBLE);
        linearLayout.setVisibility(View.GONE);

        list=listName();
        bitmapList.clear();
        if(list!=null) {
            Log.v("REQUEST_TO_ADD_TEXT", "list不为空");
            for (String path : list) {
                Log.v("REQUEST_TO_ADD_TEXT", "path为" + path);
                bmp = BitmapFactory.decodeFile(path);
                bitmapList.add(bmp);
            }
        }
        if(galleryListAdapter==null){
            galleryListAdapter = new GalleryListAdapter(this, bitmapList);
            grid_view.setAdapter(galleryListAdapter);
        }else{
            galleryListAdapter.notifyDataSetChanged();
        }

    }
}
