package waveshare.feng.nfctag.adapter;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.List;

import waveshare.feng.nfctag.R;

public class ViewPagerAdapter extends PagerAdapter {
    List<Integer> list;
    Context context;
    public ViewPagerAdapter(Context context, List<Integer> list) {
        this.context=context;
        this.list=list;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        View view=View.inflate(context,R.layout.vp_item,null);
        ImageView imageView=view.findViewById(R.id.imageView);
        imageView.setImageResource(list.get(position));
        container.addView(view);
        return view;

    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View)object);
    }


    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view==object;
    }
}
