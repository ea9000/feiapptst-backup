package waveshare.feng.nfctag.activity;


import android.graphics.Bitmap;
import android.graphics.Color;

public class ESP32_dithering_algorithm {
    /************************************************************************************
     * ESP32图像算法
     ************************************************************************************/
    private static int[] curPal; // Current palette
    // Return the square error of {r, g, b},
    // that means how far them are from standard color stdCol
    //---------------------------------------------------------
    private static double getErr(double r, double g, double b, int stdCol) {
        r -= Color.red  (stdCol);
        g -= Color.green(stdCol);
        b -= Color.blue (stdCol);

        return r*r + g*g + b*b;
    }

    // Return the index of current palette color which is
    // nearest to the {r, g, b}
    //---------------------------------------------------------
    private static int getNear(double r, double g, double b) {
        int ind = 0;
        double err = getErr(r, g, b, curPal[0]);

        for (int i = 1; i < curPal.length; i++)
        {
            double cur = getErr(r, g, b, curPal[i]);
            if (cur < err) { err = cur; ind = i; }
        }

        return ind;
    }

    // Return the index of current palette color which is
    // nearest to the color clr
    //---------------------------------------------------------
    private static int getNear(int clr) {
        return getNear(Color.red(clr), Color.green(clr), Color.blue(clr));
    }

    // Adding of color {r, g, b} into e color array with
    // weight k. Here every r, g or b channel takes one cell
    // in e color array and can have any integer value.
    //---------------------------------------------------------
    private static void addVal(double[] e, int i, double r, double g, double b, double k) {
        int index = i * 3;
        e[index    ] = (r * k) / 16 + e[index    ];
        e[index + 1] = (g * k) / 16 + e[index + 1];
        e[index + 2] = (b * k) / 16 + e[index + 2];
    }




    public Bitmap createIndexedImage(Bitmap originalImage,int mode) {
        Bitmap srcBmp = originalImage;
        Bitmap  dstBmp = Bitmap.createBitmap(srcBmp.getWidth(), srcBmp.getHeight(), srcBmp.getConfig());
        if(mode == 1) {
            curPal = new int[]{Color.BLACK, Color.WHITE, Color.RED};
        }
        else
        {
            curPal = new int[]{Color.BLACK, Color.WHITE, Color.RED,Color.YELLOW};
        }

        int dstW = dstBmp.getWidth();
        int  dstH = dstBmp.getHeight();

        int  srcW = srcBmp.getWidth();
        int  srcH = srcBmp.getHeight();

        int[] srcArr = new int[srcW * srcH];
        int[] dstArr = new int[dstW * dstH];

        int index = 0;
        srcBmp.getPixels(srcArr, 0, srcW, 0, 0, srcW, srcH);

        int aInd = 0;
        int bInd = 1;

        double[][] errArr = new double[2][];

        errArr[0] = new double[3 * dstW];
        errArr[1] = new double[3 * dstW];

        for (int i = 0; i < dstW; i++) {
            errArr[bInd][3 * i] = 0;
            errArr[bInd][3 * i + 1] = 0;
            errArr[bInd][3 * i + 2] = 0;
        }

        for (int j = 0; j < dstH; j++) {

            if (j >= srcH) {
                for (int i = 0; i < dstW; i++, index++)
                    dstArr[index] = curPal[(i + j) % 2 == 0 ? 1 : 0];
                continue;
            }

            aInd = ((bInd = aInd) + 1) & 1;

            for (int i = 0; i < dstW; i++) {
                errArr[bInd][3 * i] = 0;
                errArr[bInd][3 * i + 1] = 0;
                errArr[bInd][3 * i + 2] = 0;
            }

            for (int i = 0; i < dstW; i++) {
                if (i >= srcW) {
                    dstArr[index++] = curPal[(i + j) % 2 == 0 ? 1 : 0];
                    continue;
                }

                int srcPix = srcArr[j * srcW + i];

                double r = Color.red(srcPix) + errArr[aInd][3 * i];
                double g = Color.green(srcPix) + errArr[aInd][3 * i + 1];
                double b = Color.blue(srcPix) + errArr[aInd][3 * i + 2];

                int colVal = curPal[getNear(r, g, b)];
                dstArr[index++] = colVal;

                r -= Color.red(colVal);
                g -= Color.green(colVal);
                b -= Color.blue(colVal);
                if (i == 0) {
                    addVal(errArr[bInd], (i), r, g, b, 7.0);
                    addVal(errArr[bInd], (i + 1), r, g, b, 2.0);
                    addVal(errArr[aInd], (i + 1), r, g, b, 7.0);
                } else if (i == dstW - 1) {
                    addVal(errArr[bInd], (i - 1), r, g, b, 7.0);
                    addVal(errArr[bInd], (i), r, g, b, 9.0);
                } else {
                    addVal(errArr[bInd], (i - 1), r, g, b, 2.0);//
                    addVal(errArr[bInd], (i), r, g, b, 5.0);
                    addVal(errArr[bInd], (i + 1), r, g, b, 1.0);
                    addVal(errArr[aInd], (i + 1), r, g, b, 7.0);
                }
            }
        }


        // Put converted pixels into destination image bitmap
        //-----------------------------------------------------
        dstBmp.setPixels(dstArr, 0, dstW, 0, 0, dstW, dstH);
        return dstBmp;
    }

}



