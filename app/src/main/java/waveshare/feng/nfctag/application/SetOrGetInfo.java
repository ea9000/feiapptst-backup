package waveshare.feng.nfctag.application;

import android.content.Context;
import android.content.SharedPreferences;


public  class SetOrGetInfo {
    private static SharedPreferences mSharedPreferences;
    private static SetOrGetInfo instance;


    private SetOrGetInfo(Context context) {
        mSharedPreferences = context.getSharedPreferences("user",
                Context.MODE_PRIVATE);
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new SetOrGetInfo(context);
        }
    }


    public static SetOrGetInfo getInstance() {
        if (instance == null) {
            throw new RuntimeException("class should init!");
        }
        return instance;
    }

    public  void setFirstOpen(Context context, String key, boolean value) {
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.commit();
    }

    public  boolean getFirstOpen(Context context, String key) {
        boolean  flag=mSharedPreferences.getBoolean(key,true);
        return flag;
    }

    public  void setPass(Context context, String key, String value) {
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public  String getPass(Context context, String key) {
        String result = mSharedPreferences.getString(key, null);
        return result;
    }
    public  void setProgress(Context context, String key, int value) {
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putInt(key, value);
        editor.commit();
    }
    public  int getProgress(Context context, String key) {
        int result=mSharedPreferences.getInt(key,50);
        return result;
    }
    public  void setLastPicName(Context context, String key, String value) {
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }
    public  String getLastPicName(Context context, String key) {
        String result=mSharedPreferences.getString(key,null);
        return result;
    }
    public  void setLongTime(Context context, String key, long value) {
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putLong(key, value);
        editor.commit();
    }
    public  long getLongTime(Context context, String key) {
        long result=mSharedPreferences.getLong(key,0);
        return result;
    }






}
