package waveshare.feng.nfctag.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.nfc.tech.NfcA;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;

import com.YZR.nfcepdlibrary.CmdHandler;

import java.io.IOException;
import java.util.Arrays;


public class EPD_send {
    public  int checkedIndex=0;
    private byte[] pic_send = new byte[58080];//最大图片内存
    private byte[] pic_send_r = new byte[58080];//最大图片内存
    private byte[] Cdata = new byte[58080];//最大图片内存
    private int EPD_total_progress;
    //墨水屏宽
    private int[] EPD_width = {0, 250, 296, 400, 800, 880, 264, 296, 200, 400,200};
    //墨水屏高
    private int[] EPD_high = {0, 122, 128, 300, 480, 528, 176, 128, 200, 300,200};
    //一个数据包的大小   图像数据+3个字节
    private byte[] Packet_size = {0, 19, 19, 103, 123, 123, 124, 77, 103, 103};
    //数据包总数量
    private int[] Packet_number = {0, 250, 296, 150, 400, 484, 48, 64, 50, 150};
    //底板驱动墨水屏对应的编码  127是不存在的。 1.54底板独立不需要编码
    private byte[] EPD_Numbering = {0, 4, 7, 10, 14, 17, 16, 8, 127, 11};

    private int[] EPD_type = {0, 0, 0, 0, 0, 0, 0, 1, 1, 1,1};

    private int[] EPD_image_high = {0, 128, 128, 300, 480, 528, 176, 128, 200, 300,200};
    private int EPD_model = 127;
    //159字节
    private byte[] WF_FULL=new byte[]{(byte)0x90,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L0	1.00S
            0x60,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L1
            (byte)0x90,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L2
            0x60,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L3
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L4
            0x19,	0x19,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group0
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group1
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group2
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group3
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group4
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group5
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group6
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group7
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group8
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group9
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group10
            0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group11
            0x24,	0x42,	0x22,	0x22,	0x23,	0x32,	0x00,	0x00,	0x00,				//FR, XON
            0x22,	0x17,	0x41,	(byte)0xAE,	0x32,	0x38,							//EOPT VGH VSH1 VSH2 VSL VCOM
     };
    /*
        0  之前没有写 后面没有改
        1   2.13
        2   2.9
        3   4.2
        4   7.5
        5   7.5HD
        6   2.7
        7   2.9B
        8   1.54B
        9   4.2B V2  没有V1 版本了  直接V2版本
    */
    private IsoDep Tntag;NfcA TntagQ;
    private boolean TagType=true;
    private Log log;



    private Context context = null;


    byte[] auth_veri = new byte[20];
    byte[] auth_msg = new byte[20];

    /***********************************************************************************
     *      *构造函数 1
     *      *参数：  context_t  Activity.this  调用的Activity.this
     *      *返回:   无
     ***********************************************************************************/
     EPD_send(Context context_t , int EPD_model){
        this.EPD_model = EPD_model;
        //key = new Entrance();//加载1.54BV2的
        context = context_t;
        EPD_total_progress = 0;
    }
    /***********************************************************************************
     *      *构造函数 2
     *      *参数：  空
     *      *返回:   无
     ***********************************************************************************/
    public EPD_send(){
        //key = new Entrance();//加载1.54BV2的
        EPD_total_progress = 0;
    }


    /***********************************************************************************
     *      *初始化
     *      *参数：  tntag NFC实例NfcA
     *      *返回: 1 初始化成功
     *      *      -1: 初始化失败
     ***********************************************************************************/
    public int  Init_EPD(IsoDep tntag) {
        Tntag = tntag;
        EPD_total_progress = 0;
        try {
            Tntag.connect();
            TagType=true;
            Tntag.setTimeout(1700);
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
        return 1;
    }

    public int  Init_EPD_Q(NfcA tntag) {
        TntagQ = tntag;
        EPD_total_progress = 0;
        try {
            TntagQ.connect();
            TagType=false;
            TntagQ.setTimeout(700);
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
        return 1;
    }

    /***********************************************************************************
     *      *返回当前进度
     *      *返回:
     *      *      -1: 出现错误。或者异常
     *      *      0-99 进度
     *      *      100  刷新成功
     ***********************************************************************************/
    public int Get_EPD_total_progress() {
        return EPD_total_progress;
    }

    /*************************************************************************************
     *      *  发送函数调用
     *      *  参数： Size_Flag：选择对应的墨水屏型号
     *               bmp_send:  需要刷新的图片
     *      *  返回：  -1 IO错误     NFC IO异常错误
     *      *          0: 失败
     *      *          1: 成功
     *      *          2: 图片尺寸不对
     **************************************************************************************/
    public int writeTag(int Size_Flag, Bitmap bmp_send) {
        int result = Integer.MIN_VALUE;
        EPD_model = Size_Flag;
        Boolean success;
        //如果高和宽不相等
        if (bmp_send.getHeight() != EPD_image_high[Size_Flag] || bmp_send.getWidth() != EPD_width[Size_Flag]) {
            if (bmp_send.getHeight() != EPD_width[Size_Flag] || bmp_send.getWidth() != EPD_image_high[Size_Flag]) {
                result = 2;
            }
        }

        if (result == Integer.MIN_VALUE) {

            try {
                EPD_total_progress = 0;
                if (Size_Flag == 8) {//1.54B
                    if(TagType == true) {
                        success = EPD_1in54B_send(Tntag, Size_Flag, bmp_send); // 1.54B特殊处理
                    }
                    else
                    {
                        success = EPD_1in54B_send_Q(TntagQ, Size_Flag, bmp_send); // 1.54B特殊处理
                    }
                }else if(Size_Flag == 10){
                    success =success = EPD_1in54Y_send(Tntag, Size_Flag, bmp_send); // 1.54Y 四色
                }
                else {
                    //launch_app(Tntag);
                    //调用发送函数
                    if(TagType == true) {
                        success = canSendPic(Tntag, Size_Flag, bmp_send);
                    }
                    else
                    {
                        success = canSendPic_Q(TntagQ, Size_Flag, bmp_send);
                    }
                }
                if (success) {
                    EPD_total_progress = 100;
                    result = 1;//成功
                } else {
                    EPD_total_progress = -1;
                    result = 0;
                }
            } catch (IOException e) {
                e.printStackTrace();
                EPD_total_progress = -1;
                result = -1;

            }
        }
        return result;
    }
    /*************************************************************************************
     *      *  发送函数调用
     *      *  参数： Size_Flag：选择对应的墨水屏型号
     *               Red_image_Byte:  红色图像数据
     *               Black_image_Byte：黑色图像数据
     *      *  返回：  -1 IO错误     NFC IO异常错误
     *      *          0: 失败
     *      *          1: 成功
     *      *          2: 图片尺寸不对
     ***************************************************************************************/

    public int writeTag(int Size_Flag, byte[] Red_image_Byte , byte[] Black_image_Byte) {
        int result = Integer.MIN_VALUE;
        EPD_model = Size_Flag;
        //log.e("writeTag " , " 宽 "+bmp_send.getWidth()+" 高"+bmp_send.getHeight() );
        Boolean success = false;

        //如果高和宽不相等
        /*
        if (bmp_send.getHeight() != EPD_image_high[Size_Flag] || bmp_send.getWidth() != EPD_width[Size_Flag]) {
            if (bmp_send.getHeight() != EPD_width[Size_Flag] || bmp_send.getWidth() != EPD_image_high[Size_Flag]) {
                result = 2;
            }
        }

         */
        if (result == Integer.MIN_VALUE) {

            byte[] response;
            try {
                EPD_total_progress = 0;
                final byte[] id;
                if (Size_Flag == 8) {//1.54B
                    //log.e("EPD_1in54B_send " , " " );
                    success = EPD_1in54B_send(Tntag, Red_image_Byte, Black_image_Byte); // 1.54B特殊处理
                    //log.e("success", " " + success);
                } else {
                    //launch_app(Tntag);
                    //调用发送函数
                    success = canSendPic(Tntag, Size_Flag, Red_image_Byte, Black_image_Byte);
                }
                if (success == true) {
                    EPD_total_progress = 100;
                    result = 1;//成功
                } else {
                    EPD_total_progress = -1;
                    result = 0;
                }
            } catch (IOException e) {
                e.printStackTrace();
                EPD_total_progress = -1;
                result = -1;

            }
        }
        return result;
    }
    /***************************************************************************'
     *NFC初始 数据处理 函数 不给外部使用
     ****************************************************************************/
    public void launch_app(NfcA tntag){
        byte[] launch = new byte[48];
        try {
            byte[] response4 = tntag.transceive(new byte[]{0x30, 4});
            System.arraycopy(response4, 0, launch, 0, 16);
            byte[] response8 = tntag.transceive(new byte[]{0x30,8});
            System.arraycopy(response8, 0, launch, 16, 16);
            byte[] response11 = tntag.transceive(new byte[]{0x30, 12});
            System.arraycopy(response11, 0, launch, 32, 16);
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] Launch_APP=new byte[]{
                0x03, 0x27, (byte)0xd4, 0x0f, 0x15, 0x61, 0x6e, 0x64,
                0x72, 0x6f, 0x69, 0x64, 0x2e, 0x63, 0x6f, 0x6d,
                0x3a, 0x70, 0x6b, 0x67, 0x77, 0x61, 0x76, 0x65,
                0x73, 0x68, 0x61, 0x72, 0x65, 0x2E, 0x66, 0x65,
                0x6e, 0x67, 0x2E, 0x6E, 0x66, 0x63, 0x74, 0x61,
                0x67, (byte)0xfe, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        if(!Arrays.equals(Launch_APP, launch)){
            for (int i=0; i < 11; i++) {
                try {
                    byte[]  response = tntag.transceive (new byte[] {(byte)0xa2, (byte)(i+4), Launch_APP[i*4], Launch_APP[i*4+1], Launch_APP[i*4+2], Launch_APP[i*4+3]});
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
    }
    /***************************************************************************'
     *带入函数
     ****************************************************************************/
    /*************************************************************************************
     *      *  墨水屏驱动函数
     *      *  返回：  false：失败
     *      *          true: 成功
     **************************************************************************************/
    public boolean canSendPic(IsoDep tntag,int EPD, Bitmap Need_bmp) {//NfcA tntag,int EPD, Bitmap Need_bmp) {
        byte[] response;
        //reset eink
        log.e("EPD = "," "+EPD);
        try {


            response = tntag.transceive(new byte[]{0x74, (byte)0xB1,0x00,0x00,0x08,0x00,0x11,0x22,0x33,0x44,0x55,0x66,0x77});
            if ((response[0] == (byte) 0x90) && (response[1] == (byte) 0x00))
            {

            }


            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x01,(byte) 0x08,(byte) 0x00});

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            SystemClock.sleep(50);
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x00,(byte) 0x08,(byte) 0x00});

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            SystemClock.sleep(50);
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x01,(byte) 0x08,(byte) 0x00});

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            SystemClock.sleep(10);

            if(EPD==1) {

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x18});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x80});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x11});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x03});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0xB1});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x1A});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x64,(byte)0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x44});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x0f});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x45});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0xf9, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4E});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4f});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x91});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
            }
            if(EPD==2) {//2.9

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x01});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x03, (byte) 0x27,(byte) 0x01,(byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x11});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x03});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }



                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x44});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x0f});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x45});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0x27, (byte) 0x01});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x3c});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x05});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x21});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x48, (byte) 0x80});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4E});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4f});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);



                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x32});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;cmd[1] = (byte) 0x9a;cmd[2] = (byte) 0x00;cmd[3] = (byte) 0x0e;cmd[4] = (byte) 153;
                System.arraycopy(WF_FULL, 0, cmd, 5, 153);
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x3F});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                cmd[4] = (byte) 1;
                System.arraycopy(WF_FULL, 153, cmd, 5, 1);
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x03});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                cmd[4] = (byte) 1;
                System.arraycopy(WF_FULL, 154, cmd, 5, 1);
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x04});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                cmd[4] = (byte) 3;
                System.arraycopy(WF_FULL, 155, cmd, 5, 3);
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x2C});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                cmd[4] = (byte) 1;
                System.arraycopy(WF_FULL, 158, cmd, 5, 1);
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

            }
            if(EPD==3) {
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x21});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x48, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x3c});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x05});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x1A});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x6E});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x91});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x11});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x03});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }


                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x44});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x31});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x45});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0x2B, (byte) 0x01});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4e});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4f});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
            }
            if(EPD==6) {



                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x21});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x48, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x18});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x80});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0xB1});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x1A});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x64,(byte)0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }


                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x45});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0x07, (byte) 0x01});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4f});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x11});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x03});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x91});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
            }
            if(EPD==7) {//2.9B

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x21});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x88, (byte) 0x80});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x18});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x80});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0xB1});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x1A});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x5a,(byte)0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x91});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x01});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x03, (byte) 0x27,(byte)0x01,0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x11});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x03});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }



                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x44});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x0f});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x45});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0x27, (byte) 0x01});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4E});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4f});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);

            }

            if(EPD==9) {//4.2B
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x21});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x88, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x3c});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x05});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x18});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x80});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x11});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x03});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x44});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x31});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x45});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0x2B, (byte) 0x01});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4e});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x4f});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x00, (byte) 0x00});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                SystemClock.sleep(100);
            }
            if(EPD==4) {//7.5
                if (checkedIndex != 1) {
                //快刷
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x00});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x1F});//0x03});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x50});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x10, (byte) 0x07});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x04});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    SystemClock.sleep(150);//SystemClock.sleep(200);

                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x06});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    //response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x17, (byte) 0x17, (byte) 0x28, (byte) 0x17});
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x27, (byte) 0x27, (byte) 0x18, (byte) 0x17});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0xE0});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x02});//0x03});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0xE5});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x5A});//0x03});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                } else {
                    //慢刷
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x01});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x07, (byte) 0x07, (byte) 0x3f, (byte) 0x3f});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x06});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x17, (byte) 0x17, (byte) 0x28, (byte) 0x17});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }

                    //SystemClock.sleep(20);//SystemClock.sleep(100);
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x04});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    SystemClock.sleep(100);//SystemClock.sleep(200);


                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x00});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x1F});//0x03});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    //SystemClock.sleep(20);
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x61});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    //SystemClock.sleep(20);
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x04, (byte) 0x03, (byte) 0x20, (byte) 0x1, (byte) 0xe0});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    //SystemClock.sleep(20);
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x15});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x00});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }

                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x50});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x02, (byte) 0x10, (byte) 0x07});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }

                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0d, (byte) 0x01, (byte) 0x60});//cmd
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0x22});
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                }
            }

            //SystemClock.sleep(10);
            //eink tada tx
            Bitmap Need_bmp_r =  BMP_extract_red(Need_bmp);
            int[] intArray = new int[Need_bmp.getWidth() * Need_bmp.getHeight()];//黑白
            int[] intArray_r = new int[Need_bmp_r.getWidth() * Need_bmp_r.getHeight()];//红白


            //copy pixel data from the Bitmap into the 'intArray' array
            if(EPD==1||EPD==2||EPD == 6|| EPD == 7){//旋转270度
                int width = Need_bmp.getWidth();
                int height = Need_bmp.getHeight();
                Matrix matrix = new Matrix();
                matrix.setRotate(270);

                Bitmap newBM = Bitmap.createBitmap(Need_bmp, 0, 0, width, height, matrix, false);//黑白
                Bitmap newBM_r =  Bitmap.createBitmap(Need_bmp_r, 0, 0, width, height, matrix, false);//红白
                //newBM.equals(270);
                Need_bmp = newBM;//黑白
                Need_bmp_r = newBM_r;


                Need_bmp.getPixels(intArray, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());//黑白
                Need_bmp_r.getPixels(intArray_r, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());//红白
            } else {
                Need_bmp.getPixels(intArray, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());
                Need_bmp_r.getPixels(intArray_r, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());
            }
            byte packed_pix;
            byte packed_pix_r;


            //2020 06 12
            //log.e("EPD_high = "," "+EPD_high[EPD]);
            //log.e("EPD_width = "," "+EPD_width[EPD]);
            if(EPD_type[EPD] == 0){
                if(EPD==1){//横竖都不是8的倍数  额外处理
                    for (int i = 0; i < 250; i++) {
                        for (int j = 0; j < 16 ; j++) {
                            packed_pix = 0;
                            for (int k = 0; k < 8; k++) {
                                packed_pix = (byte) (packed_pix << 1);
                                if (((int) (intArray[k + (j * 8) + (i * 128)]) & 0x0ff) > 128)
                                    packed_pix |= 0x01;
                            }
                            pic_send[i * (16) + j] = packed_pix;
                            pic_send_r[i * (16) + j] = (byte) 0x00;
                        }
                    }
                }else {
                    for (int i = 0; i < EPD_high[EPD]; i++) {
                        for (int j = 0; j < EPD_width[EPD] / 8; j++) {
                            packed_pix = 0;
                            for (int k = 0; k < 8; k++) {
                                packed_pix = (byte) (packed_pix << 1);
                                if (((int) (intArray[k + (j * 8) + (i * EPD_width[EPD])]) & 0x0ff) > 128)
                                    packed_pix |= 0x01;
                            }
                            pic_send[i * (EPD_width[EPD] / 8) + j] = (byte)~packed_pix;
                            pic_send_r[i * (EPD_width[EPD] / 8) + j] = (byte) 0x00;
                        }
                    }
                }
            }else if(EPD_type[EPD] == 1){
                for (int i = 0; i < EPD_high[EPD]; i++) {
                    for (int j = 0; j < EPD_width[EPD] / 8; j++) {
                        packed_pix = 0;
                        packed_pix_r = 0;
                        for (int k = 0; k < 8; k++) {
                            packed_pix = (byte) (packed_pix << 1);
                            packed_pix_r = (byte) (packed_pix_r << 1);
                            if (((int) (intArray[k + (j * 8) + (i * EPD_width[EPD])]) ) == 0xFFFFFFFF)
                                packed_pix |= 0x01;

                            if (((int) (intArray_r[k + (j * 8) + (i * EPD_width[EPD])]) & 0x0ff) > 128)
                                packed_pix_r |= 0x01;
                        }
                        pic_send[i * (EPD_width[EPD] / 8) + j] =(byte)~packed_pix;
                        pic_send_r[i * (EPD_width[EPD] / 8) + j] = packed_pix_r;
                    }
                }
            }

            int scnt,tmpcnt,ccnt;
            byte sscnt;
            
            sscnt=0;
            scnt=0;
            tmpcnt=0;
            ccnt=0;

            //data start command
            if(EPD==4) {//7.5

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x13});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;
                cmd[1] = (byte) 0x9a;
                cmd[2] = (byte) 0x00;
                cmd[3] = (byte) 0x0e;
                cmd[4] = (byte) 250;
                for (i = 0; i < 48000; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 48000;
                    //SystemClock.sleep(1);
                }

*/
                for(ccnt=0;ccnt<47999;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 47998)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else//
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {

                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 100 / tmpcnt;
                }

            }

            if(EPD==1) {//2.13
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x24});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;cmd[1] = (byte) 0x9a;cmd[2] = (byte) 0x00;cmd[3] = (byte) 0x0e;cmd[4] = (byte) 250;
                for (i = 0; i < 4000; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 4000;
                    //SystemClock.sleep(1);
                }*/
                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<3999;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 3998)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                           
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 100 / tmpcnt;
                }


            }
            if(EPD==2) {//2.9
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x24});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;cmd[1] = (byte) 0x9a;cmd[2] = (byte) 0x00;cmd[3] = (byte) 0x0e;cmd[4] = (byte) 250;
                for (i = 0; i < 4500; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 4500;
                    //SystemClock.sleep(1);
                }
                cmd[4] = (byte) 236;
                System.arraycopy(pic_send, i, cmd, 5, 236);

                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }*/
                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<4735;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 4734)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 100 / tmpcnt;
                }


            }
            if(EPD==9) {//4.2B
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x24});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;
                cmd[1] = (byte) 0x9a;
                cmd[2] = (byte) 0x00;
                cmd[3] = (byte) 0x0e;
                cmd[4] = (byte) 250;
                for (i = 0; i < 15000; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 30000;
                    //SystemClock.sleep(1);
                }
*/
                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<14999;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 14998)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        //EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 50 / tmpcnt;
                }



                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x26});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                // byte cmd[] = new byte[257];int i;
                cmd[0] = (byte) 0x74;
                cmd[1] = (byte) 0x9a;
                cmd[2] = (byte) 0x00;
                cmd[3] = (byte) 0x0e;
                cmd[4] = (byte) 250;
                for (i = 0; i < 15000; i = i + 250) {
                    System.arraycopy(pic_send_r, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 30000+50;
                    //SystemClock.sleep(1);
                }*/
                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<14999;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send_r[ccnt] == pic_send_r[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 14998)
                                    break;
                                scnt++;
                                if (pic_send_r[ccnt] != pic_send_r[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send_r[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send_r[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send_r[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send_r[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }

                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 50 / tmpcnt+50;
                }

            }
            if(EPD==3) {//4.2
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x24});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;
                cmd[1] = (byte) 0x9a;
                cmd[2] = (byte) 0x00;
                cmd[3] = (byte) 0x0e;
                cmd[4] = (byte) 250;
                for (i = 0; i < 15000; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 15000;
                    //SystemClock.sleep(1);
                }*/
                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<14999;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 14998)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 100 / tmpcnt;
                }

            }
            if(EPD==6) {//2.7
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x24});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;
                cmd[1] = (byte) 0x9a;
                cmd[2] = (byte) 0x00;
                cmd[3] = (byte) 0x0e;
                cmd[4] = (byte) 250;
                for (i = 0; i < 5750; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 5750;
                    //SystemClock.sleep(1);
                }
                cmd[4] = (byte) 58;
                System.arraycopy(pic_send, i, cmd, 5, 58);

                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                EPD_total_progress = 100;*/

                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<5797;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 5796)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 100 / tmpcnt;
                }

            }
            if(EPD==7) {//2.9B
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x24});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
/*
                byte cmd[] = new byte[257];
                int i;
                cmd[0] = (byte) 0x74;cmd[1] = (byte) 0x9a;cmd[2] = (byte) 0x00;cmd[3] = (byte) 0x0e;cmd[4] = (byte) 250;
                for (i = 0; i < 4500; i = i + 250) {
                    System.arraycopy(pic_send, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 9472;
                    //SystemClock.sleep(1);
                }
                cmd[4] = (byte) 236;
                System.arraycopy(pic_send, i, cmd, 5, 236);

                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }*/

                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<4735;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send[ccnt] == pic_send[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 4734)
                                    break;
                                scnt++;
                                if (pic_send[ccnt] != pic_send[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt) 
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                       // EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 50 / tmpcnt;
                }



                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x26});//step1
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                /*
                cmd[0] = (byte) 0x74;cmd[1] = (byte) 0x9a;cmd[2] = (byte) 0x00;cmd[3] = (byte) 0x0e;cmd[4] = (byte) 250;
                for (i = 0; i < 4500; i = i + 250) {
                    System.arraycopy(pic_send_r, i, cmd, 5, 250);

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                        return false;
                    }
                    EPD_total_progress = i * 100 / 9472+50;
                    //SystemClock.sleep(1);
                }
                cmd[4] = (byte) 236;
                System.arraycopy(pic_send_r, i, cmd, 5, 236);

                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                */
                sscnt=0;
                scnt=0;
                tmpcnt=0;
                ccnt=0;
                for(ccnt=0;ccnt<4735;) {
                    if((((((tmpcnt)%254))&0x00ff)<250))
                    {
                        if (pic_send_r[ccnt] == pic_send_r[ccnt + 1]) {
                            scnt = 1;
                            //scnt=0;
                            while ((scnt < (int) 0xff))//
                            {
                                //scnt++;
                                if ((ccnt + scnt) > 4734)
                                    break;
                                scnt++;
                                if (pic_send_r[ccnt] != pic_send_r[ccnt + scnt]) {
                                    break;
                                }
                            }
                            
                            if (scnt > 5)
                            {
                                Cdata[tmpcnt] = (byte) 0xab;
                                Cdata[tmpcnt + 1] = (byte) 0xcd;
                                Cdata[tmpcnt + 2] = (byte) 0xef;
                                Cdata[tmpcnt + 3] = (byte) (scnt & 0xFF);
                                Cdata[tmpcnt + 4] = pic_send_r[ccnt];
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + 5;
                            } else
                            {
                                for (int j = 0; j < scnt; j++) {
                                    Cdata[tmpcnt + j] = pic_send_r[ccnt + j];
                                }
                                ccnt = ccnt + scnt;
                                tmpcnt = tmpcnt + scnt;
                            }

                        } else {
                            Cdata[tmpcnt] = pic_send_r[ccnt];
                            ccnt++;
                            tmpcnt++;
                        }
                    }
                    else
                    {
                        Cdata[tmpcnt] = pic_send_r[ccnt];
                        ccnt++;
                        tmpcnt++;
                    }
                }


                //byte cmd[] = new byte[1024];int i;//
                cmd[0]=(byte)0x74;cmd[1]=(byte)0x9E;cmd[2]=(byte)0x00;cmd[3]=(byte)0x00;cmd[4]=(byte)0;cmd[5]=(byte)1;
                for(int cc=0;cc<255;cc++)
                    cmd[cc+5]=0;
                scnt=0;
                for(scnt=0;scnt<tmpcnt;)
                {
//CLA INS P1 P2 00 Lc_H Lc_L
                    if((scnt+1016)>=tmpcnt)  
                    {
                        System.arraycopy(Cdata, scnt, cmd, 7, tmpcnt-scnt);//memcpy(SendData+5,Cdata+scnt,tmpcnt-scnt);
                        cmd[5]=(byte)(((tmpcnt-scnt)>>8)&(byte)0xff);
                        cmd[6]=(byte)(((tmpcnt-scnt))&(byte)0xff);
                        response = tntag.transceive(cmd);
                        if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                            return false;
                        }
                        EPD_total_progress = 99;
                        break;
                    }

                    System.arraycopy(Cdata, scnt, cmd, 7, 1016);//memcpy(SendData+5,Cdata+scnt,255);
                    scnt=scnt+1016;
                    cmd[5]=(byte)0x03;
                    cmd[6]=(byte)0xF8;

                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = scnt * 50 / tmpcnt+50;
                }


            }
            EPD_total_progress = 99;

/*
            for (int i = 0; i < Packet_number[EPD]; i++) {
                byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                //数据包设置头
                System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                //数据包填充图像数据
                System.arraycopy(pic_send, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3

                //发送数据包
                if(EPD != 6)//2.7不发送
                    response = tntag.transceive(cmd);
                //判断返回是否正确
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                //进度
                if(EPD == 6 || EPD == 7 || EPD == 9) {
                    EPD_total_progress = i * 50 / Packet_number[EPD];
                }else {
                    EPD_total_progress = i * 100 / Packet_number[EPD];
                }
                SystemClock.sleep(2);
            }
            if(EPD == 5){
                byte[] cmd = new byte[113];
                System.arraycopy(new byte[]{(byte) 0xcd, 8, 120}, 0, cmd, 0, 3);
                for(int i = 0;i < 110;i++){
                    cmd[i+3] = (byte)0xff;
                }
                tntag.transceive(cmd);//多发送1行清楚底部多余的数据
            }


            //eink
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x18});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            if(EPD==6)
            {
                SystemClock.sleep(100);
                for (int i = 0; i < 48; i++) {
                    byte[] cmd = new byte[124];
                    System.arraycopy(new byte[]{(byte) 0xcd, 0x19, 121}, 0, cmd, 0, 3);
                    System.arraycopy(pic_send, i * 121, cmd, 3, 121);
                    EPD_total_progress = (i * 50 / 48 + 51);
                    response = tntag.transceive(cmd);
                    ////log.v("pic_send000000000", "cmd=" + Arrays.toString(cmd));
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        //   setStatusBody(getString(R.string.txfail));
                        return false;
                    }
                    SystemClock.sleep(2);
                }
                SystemClock.sleep(100);
            }else if(EPD == 7 || EPD == 9){//2.9B   4.2B
                for (int i = 0; i < Packet_number[EPD]; i++) {
                    byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    //byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                    System.arraycopy(pic_send_r, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3
                    response = tntag.transceive(cmd);
                    //判断返回是否正确
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = i * 50 / Packet_number[EPD]+50;
                    SystemClock.sleep(2);
                }
            }
*/
            //SystemClock.sleep(200);
            //Refresh eink
            if(EPD==4) {//7.5
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x12});//
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
            }
            if(EPD==9) {
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
            /*42B
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte) 0xC7});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }42B*/
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x9a, (byte) 0x00, (byte) 0x0E, (byte) 0x01, (byte) 0xF7});
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
            }
            if((EPD==1)||(EPD==2)||(EPD==3)||(EPD == 6)||(EPD == 7)) {
                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x22});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte) 0xC7});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x99, (byte) 0x00, (byte) 0x0D, (byte) 0x01, (byte) 0x20});//cmd
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                    return false;
                }
            }
            SystemClock.sleep(1000);
            //wait for ready
             int i=0;
            while (true) {
                i++;
                response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9b,(byte) 0x00,(byte) 0x0F,(byte) 0x01});//busy

                if(EPD==4) {//7.5
                     if ((response[0] != (byte) 0x00) ) {
                        break;
                    }
                }
                else {
                    if ((response[0] == (byte) 0x00)) {
                        break;
                    }
                }

                if(i>100){
                    //超时 这里超时不做处理
                    //只是传输出错，抛出异常,来终止
                    //如果遇到应为供电或者其他问题导致刷新失败，检测不到，
                    //目前没有方法检测到是否绝对性的成功
                }
                SystemClock.sleep(250);
            }
            //Eink power off

            EPD_total_progress = 100;
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean canSendPic_Q(NfcA tntag,int EPD, Bitmap Need_bmp) {
        byte[] response;
        //reset eink
        log.e("EPD = "," "+EPD);
        try {
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                //setStatusBody(getString(R.string.txfail));
                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0,EPD_Numbering[EPD]});

            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 1});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                // setStatusBody(getString(R.string.txfail));
                return false;
            }
            SystemClock.sleep(20);

            /*eink config*/
            response = tntag.transceive(new byte[]{(byte) 0xcd, 2});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 3});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 5});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 6});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);
            //eink tada tx
            Bitmap Need_bmp_r =  BMP_extract_red(Need_bmp);
            int[] intArray = new int[Need_bmp.getWidth() * Need_bmp.getHeight()];//黑白
            int[] intArray_r = new int[Need_bmp_r.getWidth() * Need_bmp_r.getHeight()];//红白


            //copy pixel data from the Bitmap into the 'intArray' array
            if(EPD==1||EPD==2||EPD == 6|| EPD == 7){//旋转270度
                int width = Need_bmp.getWidth();
                int height = Need_bmp.getHeight();
                Matrix matrix = new Matrix();
                matrix.setRotate(270);

                Bitmap newBM = Bitmap.createBitmap(Need_bmp, 0, 0, width, height, matrix, false);//黑白
                Bitmap newBM_r =  Bitmap.createBitmap(Need_bmp_r, 0, 0, width, height, matrix, false);//红白
                //newBM.equals(270);
                Need_bmp = newBM;//黑白
                Need_bmp_r = newBM_r;


                Need_bmp.getPixels(intArray, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());//黑白
                Need_bmp_r.getPixels(intArray_r, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());//红白
            } else {
                Need_bmp.getPixels(intArray, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());
                Need_bmp_r.getPixels(intArray_r, 0, Need_bmp.getWidth(), 0, 0, Need_bmp.getWidth(), Need_bmp.getHeight());
            }
            byte packed_pix;
            byte packed_pix_r;


            //2020 06 12
            //log.e("EPD_high = "," "+EPD_high[EPD]);
            //log.e("EPD_width = "," "+EPD_width[EPD]);
            if(EPD_type[EPD] == 0){
                if(EPD==1){//横竖都不是8的倍数  额外处理
                    for (int i = 0; i < 250; i++) {
                        for (int j = 0; j < 16 ; j++) {
                            packed_pix = 0;
                            for (int k = 0; k < 8; k++) {
                                packed_pix = (byte) (packed_pix << 1);
                                if (((int) (intArray[k + (j * 8) + (i * 128)]) & 0x0ff) > 128)
                                    packed_pix |= 0x01;
                            }
                            pic_send[i * (16) + j] = packed_pix;
                            pic_send_r[i * (16) + j] = (byte) 0x00;
                        }
                    }
                }else {
                    for (int i = 0; i < EPD_high[EPD]; i++) {
                        for (int j = 0; j < EPD_width[EPD] / 8; j++) {
                            packed_pix = 0;
                            for (int k = 0; k < 8; k++) {
                                packed_pix = (byte) (packed_pix << 1);
                                if (((int) (intArray[k + (j * 8) + (i * EPD_width[EPD])]) & 0x0ff) > 128)
                                    packed_pix |= 0x01;
                            }
                            pic_send[i * (EPD_width[EPD] / 8) + j] = packed_pix;
                            pic_send_r[i * (EPD_width[EPD] / 8) + j] = (byte) 0x00;
                        }
                    }
                }
            }else if(EPD_type[EPD] == 1){
                for (int i = 0; i < EPD_high[EPD]; i++) {
                    for (int j = 0; j < EPD_width[EPD] / 8; j++) {
                        packed_pix = 0;
                        packed_pix_r = 0;
                        for (int k = 0; k < 8; k++) {
                            packed_pix = (byte) (packed_pix << 1);
                            packed_pix_r = (byte) (packed_pix_r << 1);
                            if (((int) (intArray[k + (j * 8) + (i * EPD_width[EPD])]) ) == 0xFFFFFFFF)
                                packed_pix |= 0x01;

                            if (((int) (intArray_r[k + (j * 8) + (i * EPD_width[EPD])]) & 0x0ff) > 128)
                                packed_pix_r |= 0x01;
                        }
                        pic_send[i * (EPD_width[EPD] / 8) + j] = packed_pix;
                        pic_send_r[i * (EPD_width[EPD] / 8) + j] = packed_pix_r;
                    }
                }
            }
            //data start command

            response = tntag.transceive(new byte[]{(byte) 0xcd, 7, 0});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                //  setStatusBody(getString(R.string.txfail));
                return false;
            }

            for (int i = 0; i < Packet_number[EPD]; i++) {
                byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                //数据包设置头
                System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                //数据包填充图像数据
                System.arraycopy(pic_send, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3

                //发送数据包
                if(EPD != 6)//2.7不发送
                    response = tntag.transceive(cmd);
                //判断返回是否正确
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                //进度
                if(EPD == 6 || EPD == 7 || EPD == 9) {
                    EPD_total_progress = i * 50 / Packet_number[EPD];
                }else {
                    EPD_total_progress = i * 100 / Packet_number[EPD];
                }
                SystemClock.sleep(2);
            }
            if(EPD == 5){
                byte[] cmd = new byte[113];
                System.arraycopy(new byte[]{(byte) 0xcd, 8, 120}, 0, cmd, 0, 3);
                for(int i = 0;i < 110;i++){
                    cmd[i+3] = (byte)0xff;
                }
                tntag.transceive(cmd);//多发送1行清楚底部多余的数据
            }


            //eink
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x18});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            if(EPD==6)
            {
                SystemClock.sleep(100);
                for (int i = 0; i < 48; i++) {
                    byte[] cmd = new byte[124];
                    System.arraycopy(new byte[]{(byte) 0xcd, 0x19, 121}, 0, cmd, 0, 3);
                    System.arraycopy(pic_send, i * 121, cmd, 3, 121);
                    EPD_total_progress = (i * 50 / 48 + 51);
                    response = tntag.transceive(cmd);
                    ////log.v("pic_send000000000", "cmd=" + Arrays.toString(cmd));
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        //   setStatusBody(getString(R.string.txfail));
                        return false;
                    }
                    SystemClock.sleep(2);
                }
                SystemClock.sleep(100);
            }else if(EPD == 7 || EPD == 9){//2.9B   4.2B
                for (int i = 0; i < Packet_number[EPD]; i++) {
                    byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    //byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                    System.arraycopy(pic_send_r, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3
                    response = tntag.transceive(cmd);
                    //判断返回是否正确
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = i * 50 / Packet_number[EPD]+50;
                    SystemClock.sleep(2);
                }
            }

            SystemClock.sleep(200);
            //Refresh eink
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x09});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1300);
            //wait for ready
            int i=0;
            while (true) {
                i++;
                response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0a});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {

                    break;
                }
                if(i>100){
                    //超时 这里超时不做处理
                    //只是传输出错，抛出异常,来终止
                    //如果遇到应为供电或者其他问题导致刷新失败，检测不到，
                    //目前没有方法检测到是否绝对性的成功
                }
                SystemClock.sleep(25);
            }
            //Eink power off
            response = tntag.transceive(new byte[]{(byte) 0xcd, 4});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            EPD_total_progress = 100;
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }




    public boolean canSendPic(IsoDep tntag,int EPD, byte[] Red_image_Byte ,byte[] Black_image_Byte) {//NfcA tntag,int EPD, byte[] Red_image_Byte ,byte[] Black_image_Byte) {
        byte[] response;
        //reset eink
        try {
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                //setStatusBody(getString(R.string.txfail));
                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0,EPD_Numbering[EPD]});

            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 1});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                // setStatusBody(getString(R.string.txfail));
                return false;
            }
            SystemClock.sleep(20);

            /*eink config*/
            response = tntag.transceive(new byte[]{(byte) 0xcd, 2});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 3});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 5});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 6});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);
            //eink tada tx


            response = tntag.transceive(new byte[]{(byte) 0xcd, 7, 0});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                //  setStatusBody(getString(R.string.txfail));
                return false;
            }

            for (int i = 0; i < Packet_number[EPD]; i++) {
                byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                //数据包设置头
                System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                //数据包填充图像数据
                System.arraycopy(Black_image_Byte, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3
                //log.e(" x"," "+cmd);
                //发送数据包
                if(EPD != 6)//2.7不发送
                    response = tntag.transceive(cmd);
                //判断返回是否正确
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                //进度
                if(EPD == 6 || EPD == 7) {
                    EPD_total_progress = i * 50 / Packet_number[EPD];
                }else {
                    EPD_total_progress = i * 100 / Packet_number[EPD];
                }
                SystemClock.sleep(2);
            }
            if(EPD == 5){
                byte[] cmd = new byte[113];
                System.arraycopy(new byte[]{(byte) 0xcd, 8, 120}, 0, cmd, 0, 3);
                for(int i = 0;i < 110;i++){
                    cmd[i+3] = (byte)0xff;
                }
                tntag.transceive(cmd);//多发送1行清楚底部多余的数据
            }


            //eink power on
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x18});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            if(EPD==6)//2.7
            {
                SystemClock.sleep(100);
                for (int i = 0; i < 48; i++) {
                    byte[] cmd = new byte[124];
                    System.arraycopy(new byte[]{(byte) 0xcd, 0x19, 121}, 0, cmd, 0, 3);
                    System.arraycopy(Black_image_Byte, i * 121, cmd, 3, 121);
                    EPD_total_progress = (i * 50 / 48 + 51);
                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    SystemClock.sleep(2);
                }
                SystemClock.sleep(100);
            }else if(EPD == 7 || EPD == 9){//2.9B   4.2B
                for (int i = 0; i < Packet_number[EPD]; i++) {
                    byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    //byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                    System.arraycopy(Red_image_Byte, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3
                    response = tntag.transceive(cmd);
                    //判断返回是否正确
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = i * 50 / Packet_number[EPD]+50;
                    SystemClock.sleep(2);
                }
            }

            SystemClock.sleep(200);
            //Refresh eink
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x09});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(300);
            //wait for ready
            int i=0;
            while (true) {
                i++;
                response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0a});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {

                    break;
                }
                if(i>100){
                    //超时 这里超时不做处理
                    //只是传输出错，抛出异常,来终止
                    //如果遇到应为供电或者其他问题导致刷新失败，检测不到，
                    //目前没有方法检测到是否绝对性的成功
                }
                SystemClock.sleep(25);
            }
            //Eink power off
            response = tntag.transceive(new byte[]{(byte) 0xcd, 4});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            EPD_total_progress = 100;
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean canSendPic_Q(NfcA tntag,int EPD, byte[] Red_image_Byte ,byte[] Black_image_Byte) {
        byte[] response;
        //reset eink
        try {
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                //setStatusBody(getString(R.string.txfail));
                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0,EPD_Numbering[EPD]});

            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 1});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                // setStatusBody(getString(R.string.txfail));
                return false;
            }
            SystemClock.sleep(20);

            /*eink config*/
            response = tntag.transceive(new byte[]{(byte) 0xcd, 2});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 3});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 5});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(20);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 6});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);
            //eink tada tx


            response = tntag.transceive(new byte[]{(byte) 0xcd, 7, 0});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                //  setStatusBody(getString(R.string.txfail));
                return false;
            }

            for (int i = 0; i < Packet_number[EPD]; i++) {
                byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                //数据包设置头
                System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                //数据包填充图像数据
                System.arraycopy(Black_image_Byte, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3
                //log.e(" x"," "+cmd);
                //发送数据包
                if(EPD != 6)//2.7不发送
                    response = tntag.transceive(cmd);
                //判断返回是否正确
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                //进度
                if(EPD == 6 || EPD == 7) {
                    EPD_total_progress = i * 50 / Packet_number[EPD];
                }else {
                    EPD_total_progress = i * 100 / Packet_number[EPD];
                }
                SystemClock.sleep(2);
            }
            if(EPD == 5){
                byte[] cmd = new byte[113];
                System.arraycopy(new byte[]{(byte) 0xcd, 8, 120}, 0, cmd, 0, 3);
                for(int i = 0;i < 110;i++){
                    cmd[i+3] = (byte)0xff;
                }
                tntag.transceive(cmd);//多发送1行清楚底部多余的数据
            }


            //eink power on
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x18});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            if(EPD==6)//2.7
            {
                SystemClock.sleep(100);
                for (int i = 0; i < 48; i++) {
                    byte[] cmd = new byte[124];
                    System.arraycopy(new byte[]{(byte) 0xcd, 0x19, 121}, 0, cmd, 0, 3);
                    System.arraycopy(Black_image_Byte, i * 121, cmd, 3, 121);
                    EPD_total_progress = (i * 50 / 48 + 51);
                    response = tntag.transceive(cmd);
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    SystemClock.sleep(2);
                }
                SystemClock.sleep(100);
            }else if(EPD == 7 || EPD == 9){//2.9B   4.2B
                for (int i = 0; i < Packet_number[EPD]; i++) {
                    byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    //byte[] cmd = new byte[Packet_size[EPD]]; //总字节大小
                    System.arraycopy(new byte[]{(byte) 0xcd, 8, (byte) (Packet_size[EPD]-3)}, 0, cmd, 0, 3); //数据包字节大小-3 前3位为头信息
                    System.arraycopy(Red_image_Byte, i * (Packet_size[EPD]-3), cmd, 3, Packet_size[EPD]-3);//提出数据 数据包字节大小-3
                    response = tntag.transceive(cmd);
                    //判断返回是否正确
                    if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                        return false;
                    }
                    EPD_total_progress = i * 50 / Packet_number[EPD]+50;
                    SystemClock.sleep(2);
                }
            }

            SystemClock.sleep(200);
            //Refresh eink
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x09});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(300);
            //wait for ready
            int i=0;
            while (true) {
                i++;
                response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0a});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {

                    break;
                }
                if(i>100){
                    //超时 这里超时不做处理
                    //只是传输出错，抛出异常,来终止
                    //如果遇到应为供电或者其他问题导致刷新失败，检测不到，
                    //目前没有方法检测到是否绝对性的成功
                }
                SystemClock.sleep(25);
            }
            //Eink power off
            response = tntag.transceive(new byte[]{(byte) 0xcd, 4});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            EPD_total_progress = 100;
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    private int EPD_1_54_Identify = 0;


    /******************************************************************************************************
     * 1.54发送函数，特殊处理
     * **************************************************************************************************/

    /*************************************************************************************
     *      *  1.54发送函数  自己调用不给外部使用
     *      *  返回：  false: 失败
     *      *          true: 成功
     *      *
     **************************************************************************************/
    public boolean EPD_1in54B_send(IsoDep tntag, int Size_Flag, Bitmap bmp_send) throws IOException {//NfcA tntag, int Size_Flag, Bitmap bmp_send) throws IOException {//使用别人的   所以特殊处理
        int UP = 0;
        if (UP == 1) {
            EPD_1_54_Identify = 1;
            return writeTag_1_54B_V2(tntag, bmp_send);
        } else {


            tntag.getMaxTransceiveLength();
            //byte[] cmd;
            byte[] response;


            //验证Pin,只有验证成功后，才能正确操作屏幕
            response = tntag.transceive(new byte[]{0x74, (byte)0xB1,0x00,0x00,0x08,0x00,0x11,0x22,0x33,0x44,0x55,0x66,0x77});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x00,(byte) 0x08,(byte) 0x00});//RST L

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x01,(byte) 0x08,(byte) 0x00});//RST H

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);

/*
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x00,(byte) 0x15,(byte) 0x01,(byte) 0x00});//1.54步骤0
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }*/
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x01});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x03,(byte) 0xc7,(byte)0x00,(byte)0x01});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x11});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x01});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x44});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x02,(byte)0x00,(byte)0x18});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x45});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x04,(byte) 0xc7,(byte)0x00,(byte)0x00,(byte)0x00});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x3c});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x05});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x18});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x80});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x4E});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x00});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x4F});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x02,(byte) 0xc7,(byte)0x00});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            SystemClock.sleep(100);

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x24});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }




            //选择不同颜色图片
            byte packed_pix, packed_pix_r;
            int[] intArray = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            int[] intArray_r = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            bmp_send.getPixels(intArray, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());
            BMP_extract_red(bmp_send).getPixels(intArray_r, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());

            for (int i = 0; i < EPD_high[Size_Flag]; i++) {
                for (int j = 0; j < EPD_width[Size_Flag] / 8; j++) {
                    packed_pix = 0;
                    packed_pix_r = 0;
                    for (int k = 0; k < 8; k++) {
                        packed_pix = (byte) (packed_pix << 1);
                        packed_pix_r = (byte) (packed_pix_r << 1);
                        if (((intArray[k + (j * 8) + (i * EPD_width[Size_Flag])])) == 0xFFFFFFFF)
                            packed_pix |= 0x01;

                        if (((intArray_r[k + (j * 8) + (i * EPD_width[Size_Flag])]) & 0x0ff) < 128)
                            packed_pix_r |= 0x01;
                    }
                    pic_send[i * (EPD_width[Size_Flag] / 8) + j] = packed_pix;
                    pic_send_r[i * (EPD_width[Size_Flag] / 8) + j] = packed_pix_r;
                }
            }

            byte cmd[] = new byte[260];
            int i;
            cmd[0]=(byte)0x74;cmd[1]=(byte)0x9a;cmd[2]=(byte)0x00;cmd[3]=(byte)0x0e;cmd[4]=(byte)250;
            for ( i = 0; i < 20; i++) {
                System.arraycopy(pic_send, i * 250, cmd, 5, 250);
                EPD_total_progress = i * 100 / 40;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }

            }

            /*
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x01,(byte) 0x15,(byte) 0x02,(byte) 0x00});//1.54步骤1
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);*/
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x26});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }

            //发送红色部分
            for ( i = 0; i < 20; i++) {
                System.arraycopy(pic_send_r, i * 250, cmd, 5, 250);
                EPD_total_progress = (i + 20) * 100 / 40;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
            }
            EPD_total_progress =99;

            /*
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x02,(byte) 0x15,(byte) 0x03,(byte) 0x00});//1.54步骤2
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }*/
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x22});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0xF7});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x20});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }


/*
            SystemClock.sleep(300);
            try {


                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x03, (byte) 0x15, (byte) 0x04, (byte) 0x00});//
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
            }catch (IOException e) {
                e.printStackTrace();
                tntag.close();
                return false;
            }*/
            i=0;
            SystemClock.sleep(4000);
            while (true) {
                i=i+2;
                response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9b,(byte) 0x00,(byte) 0x0F,(byte) 0x01});//busy
                if ((response[0] != (byte) 0x01) ) {
                    if(i>90){
                    break;
                    }
                }
                if(i<100){

                }
                // Log.v("onnnnn", "wait for ready"+i);
                SystemClock.sleep(200);
            }

/*

            SystemClock.sleep(150);

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x03,(byte) 0x15,(byte) 0x03,(byte) 0x00});//1.54步骤3
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(1000);
            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9b,(byte) 0x00,(byte) 0x0F,(byte) 0x01});//busy
                if ((response[0] == (byte) 0x0) ) {
                    break;
                }
                SystemClock.sleep(500);
            }*/
            EPD_total_progress = 100;
/*
            response = tntag.transceive(new byte[]{(byte) 0x57,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x10});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x89,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte) 0x01});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
*/

            return true;
        }
    }

    public boolean EPD_1in54Y_send(IsoDep tntag, int Size_Flag, Bitmap bmp_send) throws IOException {
        {


            tntag.getMaxTransceiveLength();
            //byte[] cmd;
            byte[] response;


            //验证Pin,只有验证成功后，才能正确操作屏幕
            response = tntag.transceive(new byte[]{0x74, (byte)0xB1,0x00,0x00,0x08,0x00,0x11,0x22,0x33,0x44,0x55,0x66,0x77});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x00,(byte) 0x08,(byte) 0x00});//RST L

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x97,(byte) 0x01,(byte) 0x08,(byte) 0x00});//RST H

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(50);

            /*
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x98,(byte) 0x00,(byte) 0x0C,(byte) 0x00});

            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
*/

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x00,(byte) 0x15,(byte) 0x00,(byte) 0x00});//1.54步骤0
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);//注意点，可能时间不够

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0xe0});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x02});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0xe6});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x5d});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0xa5});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte)0x00});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {

                return false;
            }
            SystemClock.sleep(100);


            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x01,(byte) 0x15,(byte) 0x01,(byte) 0x00});//1.54步骤1
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }


            //选择不同颜色图片
            byte packed_pix;



            for (int i = 0; i < 200; i++) {
                for (int j = 0; j < 50; j++) {//for (int j = 0; j < 30; j++) {
                    packed_pix = 0;
                    for (int k = 0; k < 4; k++) {
                        packed_pix = (byte) (packed_pix << 2);
                        // if (((int) (intArray[(k + j * 8) * 416 + i]) ) < 0xff00007f)//if (((int) (intArray[(k + j * 8) * 416 + i]) & 0x0ff) < 128)
                        if(checkedIndex==0) {
                            switch (CmdHandler.intArrayB[(k + j * 4) * 200 + i]) {
                                case 0xff000000://黑
                                    packed_pix |= 0x00;
                                    break;
                                case 0xffffffff://白
                                    packed_pix |= 0x01;
                                    break;
                                case 0xffff0000://红
                                    packed_pix |= 0x03;
                                    break;
                                case 0xffffff00://黄
                                    packed_pix |= 0x02;
                                    break;

                            }
                        }
                        else {
                            switch (CmdHandler.intArrayD[(k + j * 4) * 200 + i]) {
                                case 0xff000000://黑
                                    packed_pix |= 0x00;
                                    break;
                                case 0xffffffff://白
                                    packed_pix |= 0x01;
                                    break;
                                case 0xffff0000://红
                                    packed_pix |= 0x03;
                                    break;
                                case 0xffffff00://黄
                                    packed_pix |= 0x02;
                                    break;

                            }
                        }
                    }
                    pic_send[i*50+j] = (byte)packed_pix;

                }
            }

            byte cmd[] = new byte[257];int i;
            cmd[0]=(byte)0x74;cmd[1]=(byte)0x9a;cmd[2]=(byte)0x00;cmd[3]=(byte)0x0e;cmd[4]=(byte)250;
            for (i = 0; i < 10000;i = i + 250) {
                System.arraycopy(pic_send, i, cmd, 5, 250);
                EPD_total_progress = i * 100 / 10000;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
            }



            EPD_total_progress =99;



            SystemClock.sleep(500);
            try {


                response = tntag.transceive(new byte[]{(byte) 0x74, (byte) 0x02, (byte) 0x15, (byte) 0x02, (byte) 0x00});//
                if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                    return false;
                }
            }catch (IOException e) {
                e.printStackTrace();
                tntag.close();
                return false;
            }
            i=0;
            SystemClock.sleep(13000);
            while (true) {

                response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9b,(byte) 0x00,(byte) 0x0F,(byte) 0x01});//busy
                if ((response[0] != (byte) 0x00) ) {
                        break;

                }
                // Log.v("onnnnn", "wait for ready"+i);
                SystemClock.sleep(400);
            }


            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x02});//
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0e,(byte) 0x01,(byte) 0x00});//
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(200);
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x07});//
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9a,(byte) 0x00,(byte) 0x0e,(byte) 0x01,(byte) 0xa5});//
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
/*

            SystemClock.sleep(150);

            response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x03,(byte) 0x15,(byte) 0x03,(byte) 0x00});//1.54步骤3
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(1000);
            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0x74,(byte) 0x9b,(byte) 0x00,(byte) 0x0F,(byte) 0x01});//busy
                if ((response[0] == (byte) 0x0) ) {
                    break;
                }
                SystemClock.sleep(500);
            }*/
            EPD_total_progress = 100;
/*
            response = tntag.transceive(new byte[]{(byte) 0x57,(byte) 0x99,(byte) 0x00,(byte) 0x0D,(byte) 0x01,(byte) 0x10});//cmd
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
            response = tntag.transceive(new byte[]{(byte) 0x89,(byte) 0x9a,(byte) 0x00,(byte) 0x0E,(byte) 0x01,(byte) 0x01});
            if ((response[0] != (byte) 0x90) || (response[1] != (byte) 0x00)) {
                return false;
            }
*/

            return true;
        }
    }

    public boolean EPD_1in54B_send_Q(NfcA tntag, int Size_Flag, Bitmap bmp_send) throws IOException {//使用别人的   所以特殊处理
        int UP = 0;
        if (UP == 1) {
            EPD_1_54_Identify = 1;
            return writeTag_1_54B_V2_Q(tntag, bmp_send);
        } else {


            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            //log.e("EPD_1in54B_send " , " " );
            SystemClock.sleep(10);
            //DC-DC enable
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            //SystemClock.sleep(400);//for Voltage stability
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, 1});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            //  SystemClock.sleep(200);//for Voltage stability

            SystemClock.sleep(10);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 2});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            //eink power on
            response = tntag.transceive(new byte[]{(byte) 0xcd, 3});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);
            //选择不同颜色图片
            byte packed_pix, packed_pix_r;
            int[] intArray = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            int[] intArray_r = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            bmp_send.getPixels(intArray, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());
            BMP_extract_red(bmp_send).getPixels(intArray_r, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());

            for (int i = 0; i < EPD_high[Size_Flag]; i++) {
                for (int j = 0; j < EPD_width[Size_Flag] / 8; j++) {
                    packed_pix = 0;
                    packed_pix_r = 0;
                    for (int k = 0; k < 8; k++) {
                        packed_pix = (byte) (packed_pix << 1);
                        packed_pix_r = (byte) (packed_pix_r << 1);
                        if (((intArray[k + (j * 8) + (i * EPD_width[Size_Flag])])) == 0xFFFFFFFF)
                            packed_pix |= 0x01;

                        if (((intArray_r[k + (j * 8) + (i * EPD_width[Size_Flag])]) & 0x0ff) < 128)
                            packed_pix_r |= 0x01;
                    }
                    pic_send[i * (EPD_width[Size_Flag] / 8) + j] = packed_pix;
                    pic_send_r[i * (EPD_width[Size_Flag] / 8) + j] = packed_pix_r;
                }
            }


            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 3];
                System.arraycopy(new byte[]{(byte) 0xcd, 0x05, 100}, 0, cmd, 0, 3);
                System.arraycopy(pic_send, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(5);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x04});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 3];
                System.arraycopy(new byte[]{(byte) 0xcd, 0x05, 100}, 0, cmd, 0, 3);
                System.arraycopy(pic_send_r, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(5);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 6});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, 0x08});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    break;
                }
                SystemClock.sleep(500);
            }
            EPD_total_progress = 100;
            return true;
        }
    }


    public boolean EPD_1in54B_send(IsoDep tntag, byte[] Red_image_Byte ,byte[] Black_image_Byte) throws IOException {//NfcA tntag, byte[] Red_image_Byte ,byte[] Black_image_Byte) throws IOException {//使用别人的   所以特殊处理
        int UP = 0;
        //log.e(" 1.54B V 2",""+UP);
        if(UP == 1){
            EPD_1_54_Identify = 1;
            return writeTag_1_54B_V2(tntag,Red_image_Byte,Black_image_Byte);
        }else {

            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            //log.e("EPD_1in54B_send " , " " );
            SystemClock.sleep(10);
            //DC-DC enable
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            //SystemClock.sleep(400);//for Voltage stability
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, 1});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            //  SystemClock.sleep(200);//for Voltage stability

            SystemClock.sleep(10);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 2});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            //eink power on
            response = tntag.transceive(new byte[]{(byte) 0xcd, 3});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);
            //选择不同颜色图片

            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 3];
                System.arraycopy(new byte[]{(byte) 0xcd, 0x05, 100}, 0, cmd, 0, 3);
                System.arraycopy(Black_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(5);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x04});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 3];
                System.arraycopy(new byte[]{(byte) 0xcd, 0x05, 100}, 0, cmd, 0, 3);
                System.arraycopy(Red_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(5);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 6});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, 0x08});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    break;
                }
                SystemClock.sleep(500);
            }
            EPD_total_progress = 100;
            return true;
        }
    }

    public boolean EPD_1in54B_send_Q(NfcA tntag, byte[] Red_image_Byte ,byte[] Black_image_Byte) throws IOException {//使用别人的   所以特殊处理
        int UP = 0;
        //log.e(" 1.54B V 2",""+UP);
        if(UP == 1){
            EPD_1_54_Identify = 1;
            return writeTag_1_54B_V2_Q(tntag,Red_image_Byte,Black_image_Byte);
        }else {

            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            //log.e("EPD_1in54B_send " , " " );
            SystemClock.sleep(10);
            //DC-DC enable
            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x0d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            //SystemClock.sleep(400);//for Voltage stability
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, 1});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            //  SystemClock.sleep(200);//for Voltage stability

            SystemClock.sleep(10);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 2});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            //eink power on
            response = tntag.transceive(new byte[]{(byte) 0xcd, 3});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);
            //选择不同颜色图片

            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 3];
                System.arraycopy(new byte[]{(byte) 0xcd, 0x05, 100}, 0, cmd, 0, 3);
                System.arraycopy(Black_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(5);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, 0x04});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 3];
                System.arraycopy(new byte[]{(byte) 0xcd, 0x05, 100}, 0, cmd, 0, 3);
                System.arraycopy(Red_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(5);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, 6});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, 0x08});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    break;
                }
                SystemClock.sleep(500);
            }
            EPD_total_progress = 100;
            return true;
        }
    }





    private boolean writeTag_1_54B_V2(IsoDep tntag, Bitmap bmp_send) {//IsoDep还没有改
        try {
            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            SystemClock.sleep(500);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x8d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x80});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x81});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(200);//for Voltage stability
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x82});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x83});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);
            byte packed_pix, packed_pix_r;
            int[] intArray = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            int[] intArray_r = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            bmp_send.getPixels(intArray, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());
            BMP_extract_red(bmp_send).getPixels(intArray_r, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());

            for (int i = 0; i < 200; i++) {
                for (int j = 0; j < 200 / 8; j++) {
                    packed_pix = 0;
                    packed_pix_r = 0;
                    for (int k = 0; k < 8; k++) {
                        packed_pix = (byte) (packed_pix << 1);
                        packed_pix_r = (byte) (packed_pix_r << 1);
                        if (intArray[k + (j * 8) + (i * 200)] == 0xFFFFFFFF)
                            packed_pix |= 0x01;

                        if ((intArray_r[k + (j * 8) + (i * 200)] & 0x0ff) < 128)
                            packed_pix_r |= 0x01;
                    }
                    pic_send[i * (200 / 8) + j] = packed_pix;
                    pic_send_r[i * (200 / 8) + j] = packed_pix_r;
                }
            }

            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(pic_send, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x84});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(pic_send_r, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x86});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x88});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    Log.e("EINK Reflash OK"," ");
                    break;
                }
                SystemClock.sleep(500);
            }
            tntag.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (tntag != null) {
                try {
                    tntag.close();

                } catch (IOException e) {
                    Log.e("IO error occurred."," ");

                }
            }
        }

        return false;
    }
    private boolean writeTag_1_54B_V2_Q(NfcA tntag, Bitmap bmp_send) {

        try {
            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            SystemClock.sleep(500);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x8d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x80});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x81});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(200);//for Voltage stability
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x82});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x83});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);
            byte packed_pix, packed_pix_r;
            int[] intArray = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            int[] intArray_r = new int[bmp_send.getWidth() * bmp_send.getHeight()];
            bmp_send.getPixels(intArray, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());
            BMP_extract_red(bmp_send).getPixels(intArray_r, 0, bmp_send.getWidth(), 0, 0, bmp_send.getWidth(), bmp_send.getHeight());

            for (int i = 0; i < 200; i++) {
                for (int j = 0; j < 200 / 8; j++) {
                    packed_pix = 0;
                    packed_pix_r = 0;
                    for (int k = 0; k < 8; k++) {
                        packed_pix = (byte) (packed_pix << 1);
                        packed_pix_r = (byte) (packed_pix_r << 1);
                        if (intArray[k + (j * 8) + (i * 200)] == 0xFFFFFFFF)
                            packed_pix |= 0x01;

                        if ((intArray_r[k + (j * 8) + (i * 200)] & 0x0ff) < 128)
                            packed_pix_r |= 0x01;
                    }
                    pic_send[i * (200 / 8) + j] = packed_pix;
                    pic_send_r[i * (200 / 8) + j] = packed_pix_r;
                }
            }

            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(pic_send, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x84});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(pic_send_r, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x86});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x88});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    Log.e("EINK Reflash OK"," ");
                    break;
                }
                SystemClock.sleep(500);
            }
            tntag.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (tntag != null) {
                try {
                    tntag.close();

                } catch (IOException e) {
                    Log.e("IO error occurred."," ");

                }
            }
        }

        return false;
    }



    private boolean writeTag_1_54B_V2(IsoDep tntag,byte[] Red_image_Byte ,byte[] Black_image_Byte) {//NfcA tntag,byte[] Red_image_Byte ,byte[] Black_image_Byte) {

        try {
            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            SystemClock.sleep(500);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x8d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x80});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x81});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(200);//for Voltage stability
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x82});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x83});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);


            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(Black_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x84});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(Red_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x86});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x88});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    Log.e("EINK Reflash OK"," ");
                    break;
                }
                SystemClock.sleep(500);
            }
            tntag.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (tntag != null) {
                try {
                    tntag.close();

                } catch (IOException e) {
                    Log.e("IO error occurred."," ");

                }
            }
        }

        return false;
    }
    private boolean writeTag_1_54B_V2_Q(NfcA tntag,byte[] Red_image_Byte ,byte[] Black_image_Byte) {

        try {
            tntag.getMaxTransceiveLength();
            byte[] cmd;
            byte[] response;

            SystemClock.sleep(500);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x8d});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(10);

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x80});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(10);//for reset delay
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x81});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(200);//for Voltage stability
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x82});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x83});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(100);


            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(Black_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = i * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x84});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(30);

            //发送红色部分
            for (int i = 0; i < 50; i++) {
                cmd = new byte[100 + 4];
                cmd[103] = (byte) 0xcd;
                System.arraycopy(new byte[]{(byte) 0xcd, (byte) 0x85, (byte) 0x64}, 0, cmd, 0, 3);
                System.arraycopy(Red_image_Byte, i * 100, cmd, 3, 100);
                EPD_total_progress = (i + 50) * 100 / 100;
                response = tntag.transceive(cmd);
                if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                    return false;
                }
                SystemClock.sleep(10);
            }

            SystemClock.sleep(100);
            response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x86});
            if ((response[0] != (byte) 0x00) || (response[1] != (byte) 0x00)) {
                return false;
            }
            SystemClock.sleep(1000);

            while (true) {
                response = tntag.transceive(new byte[]{(byte) 0xcd, (byte) 0x88});
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    Log.e("EINK Reflash OK"," ");
                    break;
                }
                SystemClock.sleep(500);
            }
            tntag.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (tntag != null) {
                try {
                    tntag.close();

                } catch (IOException e) {
                    Log.e("IO error occurred."," ");

                }
            }
        }

        return false;
    }


    /*************************************************************************************
     *      *  密码验证
     *      *  参数：  Password  输入对应的密码
     *      *  返回：  -1 IO错误
     *      *          0: 未设置密码
     *      *          1: 密码正确
     *      *          2: 密码错误
     *      *          3: 无密码固件
     **************************************************************************************/
    public int Password_validation_Q(byte[] Password){
        byte[] response;
        try {
            response = TntagQ.transceive(new byte[]{(byte) 0xff, (byte) 0xfe, (byte) 0xfa});//查询是否有密码
            //log.e(" response "+ (int)response[0], " "+(int)response[1]);
            if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00 )) {
                return  0;
            }else if(((int)response[0]) == -1 && ((int)response[1])== -18){ //有密码
                int Password_len= returnActualLength(Password);//获取密码长度
                byte[] cmd = new byte[4+Password_len];
                System.arraycopy(new byte[]{(byte) 0xff,(byte)  0xfe, 0x00,(byte)Password_len}, 0, cmd, 0, 4);
                for(int i=0;i<Password_len;i++) {
                    cmd[4+i]= Password[i];
                }
                response = TntagQ.transceive(cmd);
                if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                    return 1; //密码正确
                } else {
                    return 2;    //密码错误
                }
            }else  {//无密码固件
                //log.e(" 无密码固件", " ");
                return 3;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1 ; //IO错误
        }
    }

    public int Password_validation(byte[] Password){
        byte[] response;
        try {


            int Password_len= returnActualLength(Password);//获取密码长度
            byte[] cmd = new byte[6+Password_len];
            System.arraycopy(new byte[]{(byte) 0x74,(byte) 0xb3, 0x00,0x00,(byte)(Password_len+1),(byte)Password_len}, 0, cmd, 0, 6);
            for(int i=0;i<Password_len;i++) {
                cmd[6+i]= Password[i];
            }
            response = Tntag.transceive(cmd);
            if ((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x03)) {
                return 3; //无密码固件
            } else if ((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x00)) {
                return 0;    //未启用密码
            }
            else if ((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x01)) {
                return 1; //密码正确
            }
            else if ((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x02)) {
                return 2;    //密码错误
            }
            else{
                return 3; //无密码固件
            }

        } catch (IOException e) {
            e.printStackTrace();
            return -1 ; //IO错误
        }
    }


    /*************************************************************************************
     *      *  密码修改
     *      *  参数：  old_password ：旧密码，
     *      *          new_password ：新密码
     *      *  返回：  -1 IO错误     NFC IO异常错误
     *      *          0: 未设置密码  没有此返回
     *      *          1: 密码正确  密码修改成功
     *      *          2: 密码错误  密码修改失败
     *      *          3: 无密码固件  无操作
     **************************************************************************************/

    public int  EPD_change_Password(byte[] old_password, byte[] new_password){
        byte[] response;
        int old_password_lenght = returnActualLength(old_password);
        int new_password_lenght = returnActualLength(new_password);
        byte[] cmd = new byte[5+2+old_password_lenght+new_password_lenght];//5个头 + 旧密码长度描述 + 旧密码 + 新密码长度描述 +新密码
        if(old_password_lenght < 4 || new_password_lenght < 4){//密码长度必须大于或者等于4
            return 2;
        }
        System.arraycopy(new byte[]{(byte) 0x74,(byte) 0xb2, 0x00,0x00,(byte)((byte)old_password_lenght+(byte)new_password_lenght+2)}, 0, cmd, 0, 5);//5个头 + 旧密码长度描述
        //旧密码长度
        // 旧密码
        cmd[5]=(byte)old_password_lenght;
        System.arraycopy(old_password, 0, cmd, 6, old_password_lenght);
        cmd[6+old_password_lenght]=(byte)new_password_lenght;// 新密码长度描述
        for(int i=0;i<new_password_lenght;i++) {
            cmd[7+old_password_lenght+i]= new_password[i]; // 新密码
        }
        try {
            response=Tntag.transceive(cmd);
            if ((response[0] == (byte) 0x90) && (response[1] == (byte) 0x00)) {
                return 1;//修改密码成功
            } else if((response[0] == (byte) 0x65) && (response[1] == (byte) 0x87)) {
                return 2;//密码错误
            }
            else if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x03)) {
                return 3;//无密码固件
            }
            else {
                return 3;//无密码固件
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }
    public int  EPD_change_Password_Q(byte[] old_password, byte[] new_password){
        byte[] response;
        int old_password_lenght = returnActualLength(old_password);
        int new_password_lenght = returnActualLength(new_password);
        byte[] cmd = new byte[5+old_password_lenght+new_password_lenght];//3个头 + 旧密码长度描述 + 旧密码 + 新密码长度描述 +新密码
        if(old_password_lenght < 4 || new_password_lenght < 4){//密码长度必须大于或者等于4
            return 2;
        }
        System.arraycopy(new byte[]{(byte) 0xff,(byte)  0xfe, 0x01,(byte)old_password_lenght}, 0, cmd, 0, 4);//3个头 + 旧密码长度描述
        //旧密码长度
        // 旧密码
        System.arraycopy(old_password, 0, cmd, 4, old_password_lenght);
        cmd[4+old_password_lenght]=(byte)new_password_lenght;// 新密码长度描述
        for(int i=0;i<new_password_lenght;i++) {
            cmd[5+old_password_lenght+i]= new_password[i]; // 新密码
        }
        try {
            response=TntagQ.transceive(cmd);
            if ((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)) {
                return 1;//修改密码成功
            } else {
                return 2;//密码错误
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }
    /*************************************************************************************
     *      *  开启密码验证
     *      *  参数：  password 密码验证
     *      *  返回：  -1 IO错误     NFC IO异常错误
     *      *          0: 未设置密码  没有此返回
     *      *          1: 密码正确  关闭密码功能成功
     *      *          2: 密码错误  关闭密码功能失败
     *      *          3: 无密码固件  无操作
     **************************************************************************************/
    public int  EPD_Enable_Password_Q(byte[] password){
        byte[] response;
        int password_lenght = returnActualLength(password);
        if(password_lenght < 4){
            return 2;
        }
        byte[] cmd = new byte[4+password_lenght];
        System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte)0xfc, (byte) password_lenght}, 0, cmd, 0, 4);
        System.arraycopy(password, 0, cmd, 4, password_lenght);//设置密码

        try {
            response=TntagQ.transceive(cmd);

           // log.e("EPD_Enable_Password "+ (int)response[0], " "+ (int)response[1]);
            if((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)){
                return 1; //成功
            }else if((int)response[0] == -1 && (int)response[1] == 1){
                return 2;//失败
            }else {
                return 3;//无密码固件
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1; //IO错误
        }
    }
    public int  EPD_Enable_Password(byte[] password){
        byte[] response;
        int password_lenght = returnActualLength(password);
        if(password_lenght < 4){
            return 2;
        }
        byte[] cmd = new byte[6+password_lenght];
        System.arraycopy(new byte[]{(byte) 0x74, (byte) 0xb4, (byte)0x00, (byte)0x00, (byte) (password_lenght+1),(byte) (password_lenght)}, 0, cmd, 0, 6);
        System.arraycopy(password, 0, cmd, 6, password_lenght);//设置密码

        try {
            response=Tntag.transceive(cmd);

            // log.e("EPD_Enable_Password "+ (int)response[0], " "+ (int)response[1]);
            if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x01)){
                return 1; //成功
            }else if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x02)){
                return 2;//失败
            }else if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x03)){
                return 3;//无密码固件
            }
            else {
                return 3;//无密码固件
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1; //IO错误
        }
    }
    /*************************************************************************************
     *      *  关闭密码验证
     *      *  password ： 密码验证
     *      *  返回：  -1 IO错误     NFC IO异常错误
     *      *          0: 未设置密码  没有此返回
     *      *          1: 密码正确  关闭密码功能成功
     *      *          2: 密码错误  关闭密码功能失败
     *      *          3: 无密码固件  无操作
     **************************************************************************************/
    public int  EPD_Disabile_Password_Q(byte[] password){

        byte[] response;
        int password_lenght = returnActualLength(password);
        if(password_lenght < 4){
            return 2;
        }
        byte[] cmd = new byte[4+password_lenght];
        System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte)0xfd, (byte) password_lenght}, 0, cmd, 0, 4);//设置头
        System.arraycopy(password, 0, cmd, 4, password_lenght);//设置密码

        try {

            response=TntagQ.transceive(cmd);
            //log.e(" "+ (int)response[0], " "+ (int)response[1]);
            if((response[0] == (byte) 0xff) && (response[1] == (byte) 0x00)){
                return 1;//密码正确  成功开启密码
            }else if((int)response[0] == -1 && (int)response[1] == 1){
                return 2;//密码错误
            }else {
                return 3;//
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1; //IO错误
        }
    }
    public int  EPD_Disabile_Password(byte[] password){

        byte[] response;
        int password_lenght = returnActualLength(password);
        if(password_lenght < 4){
            return 2;
        }
        byte[] cmd = new byte[6+password_lenght];
        System.arraycopy(new byte[]{(byte) 0x74, (byte) 0xb5, (byte)0x00, (byte)0x00, (byte) (password_lenght+1),(byte) (password_lenght)}, 0, cmd, 0, 6);
        System.arraycopy(password, 0, cmd, 6, password_lenght);//设置密码

        try {
            response=Tntag.transceive(cmd);

            // log.e("EPD_Enable_Password "+ (int)response[0], " "+ (int)response[1]);
            if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x01)){
                return 1; //成功
            }else if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x02)){
                return 2;//失败
            }else if((response[0] == (byte) 0x6a) && (response[1] == (byte) 0x03)){
                return 3;//无密码固件
            }
            else {
                return 3;//无密码固件
            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1; //IO错误
        }
    }
    /*************************************************************************************
     *      *  获取ID（放弃方案）
     *      *  返回：  -1 IO错误     NFC IO异常错误
     *      *          ID  返回ID号
     **************************************************************************************/
    public int EPD_Get_ID(){
        byte[] response;
        byte[] cmd = new byte[4];
        System.arraycopy(new byte[]{(byte) 0xff, (byte) 0xfe, (byte)0xf9}, 0, cmd, 0, 3);//设置头
        try {
            response=Tntag.transceive(cmd);
            //log.e(" ID", " "+ (((response[1]&0xff) <<8) | ( response[0]&0xff)));
            return  (((response[1]&0xff) <<8) | ( response[0]&0xff));
        } catch (IOException e) {
            e.printStackTrace();
            return -1; //IO错误
        }
    }
    /*************************************************************************************
     *      *  读取NFC  UID
     *      *  返回：  -1 IO错误     NFC IO异常错误
     ********** ****************************************************************************/
    public String Get_UID(Tag tagFromIntent){
        byte[] aa = tagFromIntent.getId();
        /*int UID_Length =  returnActualLength(aa);
        log.e("xx","xx" + bytesToHexString(aa));
        for(int i=0;i<UID_Length;i++) {
            log.e("xx", "xx" + aa[i]);
        }*/
        return bytesToHexString(aa);
    }

    /*************************************************************************************
     *      *  1.54BV2 APP 激活
     *      *  返回：
     *      *    true   激活成功
     *      *    false  激活失败
     ********** ****************************************************************************/
    public void Activation_ok(){
        // save the activation code locally
        String saveThis = Base64.encodeToString(auth_veri, Base64.NO_WRAP);
        SharedPreferences sharedPref= context.getSharedPreferences("mypref", 0);
        SharedPreferences.Editor mEditor = sharedPref.edit();
        mEditor.putString("authcode", saveThis).commit();
    }

    /***********************************************************************************
     *  **                        **
     *   **          ****        **
     *    **        ** **       **
     *     **      **   **     **
     *      **    **     **   **
     *       ******       *****
     *        ****         ***
     *
     * //以下函数为小功能函数
     **********************************************************************************
     * 获取byte数组  忽略即可
     * ********************************************************************************/
    private static int returnActualLength(byte[] data) {
        int i = 0;
        for (; i < data.length; i++) {
            if (data[i] == '\0')
                break;
        }
        return i;
    }
    private String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("UID");
        if (src == null || src.length <= 0) {
            return null;
        }
        char[] buffer = new char[2];
        for (byte b : src) {
            stringBuilder.append(":");
            buffer[0] = forDigit((b >>> 4) & 0x0F, 16);
            buffer[1] = forDigit(b & 0x0F, 16);
            stringBuilder.append(buffer);

        }
        return stringBuilder.toString();
    }

    private static char forDigit(int digit, int radix) {
        if ((digit >= radix) || (digit < 0)) {
            return '\0';
        }
        if ((radix < Character.MIN_RADIX) || (radix > Character.MAX_RADIX)) {
            return '\0';
        }
        if (digit < 10) {
            return (char)('0' + digit);
        }
        return (char)('A' - 10 + digit);
    }
    private Bitmap  BMP_extract_red(Bitmap src_bmp){
        Bitmap bmp_red;
        src_bmp = Bitmap.createScaledBitmap(src_bmp, src_bmp.getWidth(), src_bmp.getHeight(), false);
        PicAlgorithm picAlgorithm = new PicAlgorithm(src_bmp);

        bmp_red = picAlgorithm.getRed_Black_White_Bitmap();
        return bmp_red;
    }


    /*
     * @paramer:传入黑白图片
     *return:NFC传输到硬件黑白部分的数据
     * 没有使用过  直接复制过来的
     * */
    public byte[] getBlackWhiteByte(Bitmap bitmap) {
        int[] black_white_Pixels = new int[EPD_width[EPD_model] * EPD_high[EPD_model] ];
        bitmap.getPixels(black_white_Pixels, 0, EPD_width[EPD_model], 0, 0, EPD_width[EPD_model], EPD_high[EPD_model] );

        byte[] blackwhiteByte = new byte[200 * 25];
        byte packed_pix;

        for (int i = 0; i < 200; i++) {
            for (int j = 0; j < 25; j++) {
                packed_pix = 0;
                for (int k = 0; k < 8; k++) {
                    packed_pix = (byte) (packed_pix << 1);

                    if ((black_white_Pixels[i * 200 + j * 8 + k])  == 0xffffffff)
                        packed_pix |= 0x01;
                }
                blackwhiteByte[i * 25 + j] = packed_pix;
            }
        }
        return blackwhiteByte;
    }


    //  把图片转换成 byte[]
    boolean Convert_BMP_byte(int EPD, Bitmap bmp){
        return  Convert_BMP_byte(bmp, EPD);
    }

    boolean Convert_BMP_byte(Bitmap bmp, int EPD)
    {
        Bitmap Need_bmp_r =  BMP_extract_red(bmp);
        int[] intArray = new int[bmp.getWidth() * bmp.getHeight()];//黑白
        int[] intArray_r = new int[Need_bmp_r.getWidth() * Need_bmp_r.getHeight()];//红白

        //copy pixel data from the Bitmap into the 'intArray' array
        if(EPD==1||EPD==2||EPD == 6|| EPD == 7){//旋转270度
            if (bmp == null) {
                return false;
            }
            int width = bmp.getWidth();
            int height = bmp.getHeight();
            Matrix matrix = new Matrix();
            matrix.setRotate(270);

            Bitmap newBM = Bitmap.createBitmap(bmp, 0, 0, width, height, matrix, false);//黑白
            Bitmap newBM_r =  Bitmap.createBitmap(Need_bmp_r, 0, 0, width, height, matrix, false);//红白
            //newBM.equals(270);
            bmp = newBM;//黑白
            Need_bmp_r = newBM_r;


            bmp.getPixels(intArray, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());//黑白
            Need_bmp_r.getPixels(intArray_r, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());//红白
        } else {
            bmp.getPixels(intArray, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
            Need_bmp_r.getPixels(intArray_r, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        }
        byte packed_pix;
        byte packed_pix_r;


        //2020 06 12
        //log.e("EPD_high = "," "+EPD_high[EPD]);
        //log.e("EPD_width = "," "+EPD_width[EPD]);
        if(EPD_type[EPD] == 0){
            if(EPD==1){//横竖都不是8的倍数  额外处理
                for (int i = 0; i < 250; i++) {
                    for (int j = 0; j < 16 ; j++) {
                        packed_pix = 0;
                        for (int k = 0; k < 8; k++) {
                            packed_pix = (byte) (packed_pix << 1);
                            if (((int) (intArray[k + (j * 8) + (i * 128)]) & 0x0ff) > 128)
                                packed_pix |= 0x01;
                        }
                        pic_send[i * (16) + j] = packed_pix;
                        pic_send_r[i * (16) + j] = (byte) 0x00;
                    }
                }
            }else {
                for (int i = 0; i < EPD_high[EPD]; i++) {
                    for (int j = 0; j < EPD_width[EPD] / 8; j++) {
                        packed_pix = 0;
                        for (int k = 0; k < 8; k++) {
                            packed_pix = (byte) (packed_pix << 1);
                            if (((int) (intArray[k + (j * 8) + (i * EPD_width[EPD])]) & 0x0ff) > 128)
                                packed_pix |= 0x01;
                        }
                        pic_send[i * (EPD_width[EPD] / 8) + j] = packed_pix;
                        pic_send_r[i * (EPD_width[EPD] / 8) + j] = (byte) 0x00;
                    }
                }
            }
        }else if(EPD_type[EPD] == 1){
            for (int i = 0; i < EPD_high[EPD]; i++) {
                for (int j = 0; j < EPD_width[EPD] / 8; j++) {
                    packed_pix = 0;
                    packed_pix_r = 0;
                    for (int k = 0; k < 8; k++) {
                        packed_pix = (byte) (packed_pix << 1);
                        packed_pix_r = (byte) (packed_pix_r << 1);
                        if (((int) (intArray[k + (j * 8) + (i * EPD_width[EPD])]) ) == 0xFFFFFFFF)
                            packed_pix |= 0x01;

                        if (((int) (intArray_r[k + (j * 8) + (i * EPD_width[EPD])]) & 0x0ff) > 128)
                            packed_pix_r |= 0x01;
                    }
                    if(EPD == 8){//1.54B
                        pic_send_r[i * (EPD_width[EPD] / 8) + j] =  (byte) ~packed_pix_r;
                    }else{
                        pic_send_r[i * (EPD_width[EPD] / 8) + j] = packed_pix_r;
                    }
                    pic_send[i * (EPD_width[EPD] / 8) + j] = packed_pix;

                }
            }
        }
        return  true;
    }
}

