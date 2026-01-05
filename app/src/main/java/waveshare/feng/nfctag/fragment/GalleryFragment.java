package waveshare.feng.nfctag.fragment;

import android.animation.Animator;
import android.app.Fragment;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Environment;
import androidx.annotation.Nullable;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import waveshare.feng.nfctag.R;
import waveshare.feng.nfctag.adapter.GalleryListAdapter;

public class GalleryFragment extends Fragment implements View.OnClickListener {
    private ListView lv_gallery;
    List<Bitmap> bitmapList;
    File storageDir;
    List<String> nameList;
    List<String> list;
    Bitmap bmp;
    GalleryListAdapter galleryListAdapter;
    RelativeLayout gallery_reLayoutLayout;
    DisplayMetrics dm;
    int displayHeight;
    int displayWidth;
    private Animator mCurrentAnimator;
    ImageView expandedImageView;
    private int mShortAnimationDuration;



    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        return initView();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initData();
    }

    private View initView(){
        View view=View.inflate(getActivity(), R.layout.fragment_gallery, null);
        lv_gallery=view.findViewById(R.id.lv_gallery);
        gallery_reLayoutLayout=view.findViewById(R.id.gallery_reLayoutLayout);
        expandedImageView = view.findViewById(
                R.id.expanded_image);
        return view;
    }
    private void initData(){

        bitmapList=new ArrayList<>();
        dm=new DisplayMetrics();
        displayWidth=dm.widthPixels; //得到屏幕的宽度
        displayHeight=dm.heightPixels; //得到屏幕的高度
        // 系统默认的短动画执行时间 200
        mShortAnimationDuration = getResources().getInteger(
                android.R.integer.config_shortAnimTime);

        list=listName();
        if(list!=null){
            Log.v("GalleryActivity_list","list不为空");
            for(String path:list){
                Log.v("GalleryActivity_list","path为"+path);
                bmp= BitmapFactory.decodeFile(path);
                bitmapList.add(bmp);
            }
            galleryListAdapter=new GalleryListAdapter(getActivity(),bitmapList);
            lv_gallery.setAdapter(galleryListAdapter);
            lv_gallery.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


                   /* ShowUseNFCDialog showPicDialog=new ShowUseNFCDialog(getActivity(),list.get(position) );
                    showPicDialog.show();*/

                   /*Intent intent=new Intent(getActivity(),ShowPicActivity.class);
                   intent.putExtra("path",list.get(position));
                   startActivity(intent);*/
                    lv_gallery.setVisibility(View.INVISIBLE);
                    ImageView imageView=new ImageView(getActivity());
                    imageView.setImageBitmap(bitmapList.get(position));
                          //  gallery_reLayoutLayout
                    /*LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(400,
                            400);//两个400分别为添加图片的大小
                    imageView.setLayoutParams(params);*/
                    int bitWidth=bitmapList.get(position).getWidth();
                    int bitHeight=bitmapList.get(position).getHeight();
                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            bitHeight);

                   // ViewGroup.MarginLayoutParams margin = new ViewGroup.MarginLayoutParams(imageView.getLayoutParams());

                   // margin.topMargin=(displayHeight-bitHeight)/2;

                   /* imageView.setBackgroundColor(getResources().getColor(R.color.black));
                    imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);//使图片充满控件大小
                    gallery_reLayoutLayout.addView(imageView);*/
                    //Drawable drawable = new BitmapDrawable(bitmapList.get(position));
                    View item = lv_gallery.getChildAt(position);
                    zoomImageFromThumb(item,bitmapList.get(position));



                }
            });
        }else{
            Log.v("GalleryActivity_list","list为空");
        }



    }
    private List<String> listName() {
        storageDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Android/data/" + getActivity().getPackageName()
                + "/");

        File[] files = storageDir.listFiles();

        nameList = new ArrayList<String>();
        if(files==null){
            return null;
        }
        for (File file : files) {
            if (file.getName().endsWith(".png")) {
                String s = file.getPath();
                nameList.add(s);
            }
        }
        return nameList;
    }

    @Override
    public void onClick(View v) {

    }
    private void zoomImageFromThumb(final View thumbView, Bitmap imageResId) {
        // 如果有动画正在运行，取消这个动画
        if (mCurrentAnimator != null) {
            mCurrentAnimator.cancel();
        }

        // 加载显示大图的ImageView

       // expandedImageView.setImageResource(imageResId);
        expandedImageView.setImageBitmap(imageResId);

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
       // Log.v("zoomImageFromThumb",)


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
        //thumbView.setAlpha(0f);
        expandedImageView.setVisibility(View.VISIBLE);

        // 将大图的缩放中心点移到左上角。默认是从中心缩放
        //expandedImageView.setPivotX(0f);
        //expandedImageView.setPivotY(0f);

        /*//对大图进行缩放动画
        AnimatorSet set = new AnimatorSet();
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
        final float startScaleFinal = startScale;
        expandedImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mCurrentAnimator != null) {
                    mCurrentAnimator.cancel();
                }
                expandedImageView.setVisibility(View.GONE);
                lv_gallery.setVisibility(View.VISIBLE);
                galleryListAdapter.notifyDataSetChanged();




              /*  AnimatorSet set = new AnimatorSet();
                set.play(ObjectAnimator
                        .ofFloat(expandedImageView, View.X, startBounds.left))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.Y,startBounds.top))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.SCALE_X, startScaleFinal))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.SCALE_Y, startScaleFinal));
                set.setDuration(mShortAnimationDuration);
                set.setInterpolator(new DecelerateInterpolator());
                set.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        thumbView.setAlpha(1f);
                        expandedImageView.setVisibility(View.GONE);
                        mCurrentAnimator = null;
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        thumbView.setAlpha(1f);
                        expandedImageView.setVisibility(View.GONE);
                        mCurrentAnimator = null;
                    }
                });
                set.start();
                mCurrentAnimator = set;*/
            }
        });
    }
}
