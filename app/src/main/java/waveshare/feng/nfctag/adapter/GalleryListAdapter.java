package waveshare.feng.nfctag.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;
import java.util.zip.Inflater;

import cn.forward.androids.views.RatioImageView;
import waveshare.feng.nfctag.R;

public class GalleryListAdapter extends BaseAdapter {
    List<Bitmap> bitmapList;
    Context context;
    public GalleryListAdapter(Context context ,List<Bitmap> bitmapList) {
        super();
        this.context=context;
        this.bitmapList=bitmapList;

    }

    @Override
    public int getCount() {
        return bitmapList.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }


    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder=null;
        if(convertView==null){
            viewHolder=new ViewHolder();
            convertView=View.inflate(context,R.layout.lv_gallery_item,null);

           viewHolder.imageView=convertView.findViewById(R.id.iv_picture);
            convertView.setTag(viewHolder);
        }else{
            viewHolder=(ViewHolder)convertView.getTag();
        }


        viewHolder.imageView.setImageBitmap(bitmapList.get(position));
        /*viewHolder.imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


               // context.getApplicationContext().

            }
        });*/


        return convertView;
    }

    private  class ViewHolder{
        RatioImageView imageView;
    }


}
