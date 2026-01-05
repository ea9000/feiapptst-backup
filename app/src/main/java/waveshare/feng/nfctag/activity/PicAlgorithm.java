package waveshare.feng.nfctag.activity;

import android.graphics.Bitmap;

public class PicAlgorithm {
    private Bitmap bitmap,newRedBmp,BlackWhiteBmp,RedBmp;
    private   int[] redBytes,greenBytes,blueBytes,greyBytes,pixels,red_Pixels,black_white_Pixels;
    private int width,height;

    public PicAlgorithm(Bitmap bitmap) {
        this.bitmap=bitmap;
        getColorBytes();
        getRedGrey();
    }
    //Gray = Red  单通道的红色
    public Bitmap getRed_Black_White_Bitmap() {
        newRedBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        newRedBmp.setPixels(pixels, 0, width, 0, 0, width, height);
        return newRedBmp;
    }
    //获取黑白图片
    public Bitmap getBlack_White_Bitmap() {
        BlackWhiteBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        BlackWhiteBmp.setPixels(black_white_Pixels, 0, width, 0, 0, width, height);
        return BlackWhiteBmp;
    }
    //获取红色图片
    public Bitmap getRed_Bitmap() {
        RedBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        RedBmp.setPixels(red_Pixels, 0, width, 0, 0, width, height);
        return RedBmp;
    }


    /*
     *利用通道限制红色部分的像素点，并取出红色的像素点
     * */
    public int[] getRedGrey() {
        for (int i = 1; i < height; i++) {
            for (int j = 1; j < (width-1); j++) {
                int alpha = 255;
                int red = redBytes[width * i + j];
                int green = greenBytes[width * i + j];
                int blue = blueBytes[width * i + j];
                if(red>150&green<150&blue<200){
                    red = redBytes[width * i + j+1];
                    green = greenBytes[width * i + j+1];
                    blue = blueBytes[width * i + j+1];
                    if(red>150&green<150&blue<200){
                        red = redBytes[width * (i-1) + j+1];
                        green = greenBytes[width * (i-1) + j+1];
                        blue = blueBytes[width * (i-1) + j+1];
                        if(red>150&green<150&blue<200){
                            red = redBytes[width * (i-1) + j];
                            green = greenBytes[width * (i-1) + j];
                            blue = blueBytes[width * (i-1) + j];
                            if(red>150&green<150&blue<200){
                                red = redBytes[width * (i-1) + j-1];
                                green = greenBytes[width * (i-1) + j-1];
                                blue = blueBytes[width * (i-1) + j-1];
                                if(red>150&green<150&blue<200){
                                    pixels[width * i + j] = alpha << 24 | red << 16 | 0 << 8
                                            | 0;
                                    //  Log.v("getRedGrey2","red="+red);
                                    black_white_Pixels[width * i + j]=alpha << 24 | 0 << 16 | 0 << 8
                                            | 0;
                                    red_Pixels[width * i + j]=pixels[width * i + j];
                                }
                            }
                        }
                    }
                }else {
                    //白色
                    red=255;
                    green=255;
                    blue=255;
                    pixels[width * i + j] = alpha << 24 | red << 16 | green << 8
                            | blue;
                    black_white_Pixels[width * i + j]=pixels[width * i + j];
                    red_Pixels[width * i + j]=255;
                }
                greyBytes[width * i + j] = red;
            }
        }
        return greyBytes;
    }



    /*
     *获取图片中的像素点和通道的数据
     * */
    private void getColorBytes() {
        width = bitmap.getWidth();
        height = bitmap.getHeight();
        pixels = new int[width * height];//图片的像素
        red_Pixels = new int[width * height];//红色数据
        black_white_Pixels = new int[width * height];
        redBytes = new int[width * height];//R通道
        greenBytes = new int[width * height];//G通道
        blueBytes = new int[width * height];//B通道
        greyBytes = new int[width * height];//灰阶数据

        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int grey = pixels[width * i + j];
                int alpha = ((grey & 0xFF000000) >> 24); //透明度
                int red = ((grey & 0x00FF0000) >> 16);//红
                int green = ((grey & 0x0000FF00) >> 8);//绿
                int blue = (grey & 0x000000FF);//蓝
                redBytes[width * i + j] = red;
                greenBytes[width * i + j] = green;
                blueBytes[width * i + j] = blue;
            }
        }
    }











}