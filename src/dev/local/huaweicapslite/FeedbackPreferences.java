package dev.local.huaweicapslite;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;

final class FeedbackPreferences {
    static final String POPUP="language_popup",TRANSPARENCY="popup_transparency";
    static SharedPreferences get(Context context){return context.getSharedPreferences("language_feedback",Context.MODE_PRIVATE);}
    static boolean popup(Context context){return get(context).getBoolean(POPUP,false);}
    static int transparency(Context context){return Math.max(0,Math.min(100,get(context).getInt(TRANSPARENCY,60)));}
    static void setTransparency(Context context,int value){get(context).edit().putInt(TRANSPARENCY,Math.max(0,Math.min(100,value))).apply();}
    static void set(Context context,String key,boolean enabled){get(context).edit().putBoolean(key,enabled).apply();}
    static void removePreviewStatus(Context context){
        get(context).edit().remove("language_status_icon").remove("status_offset").remove("status_position").apply();
        ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(1500);
    }
}
