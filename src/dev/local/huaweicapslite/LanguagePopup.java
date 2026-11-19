package dev.local.huaweicapslite;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;

/** A small, untouchable, transient accessibility overlay. */
final class LanguagePopup {
    private final Context context;
    private final Handler handler;
    private final WindowManager windows;
    private TextView label;
    private int generation;
    private final Runnable hide=this::fadeOut;

    LanguagePopup(Context context,Handler handler){
        this.context=context;this.handler=handler;
        windows=(WindowManager)context.getSystemService(Context.WINDOW_SERVICE);
    }
    void show(boolean thai){
        generation++;handler.removeCallbacks(hide);
        if(label==null){
            TextView view=new TextView(context);view.setTextSize(16);view.setTextColor(Color.WHITE);
            view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));view.setGravity(Gravity.CENTER);
            view.setPadding(dp(16),dp(10),dp(16),dp(10));view.setMinWidth(dp(132));
            view.setShadowLayer(dp(1.5f),0,dp(0.6f),0xdd000000);style(view);
            view.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            WindowManager.LayoutParams params=new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
            params.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;params.y=dp(80);params.setTitle("GlideSwitch language popup");
            view.setText(thai?R.string.popup_thai:R.string.popup_english);
            try{windows.addView(view,params);label=view;}
            catch(WindowManager.BadTokenException|SecurityException unavailable){return;}
            view.setAlpha(0);view.setTranslationY(dp(5));view.animate().alpha(1).translationY(0).setDuration(100).start();
        }else{
            label.animate().cancel();label.setAlpha(1);label.setTranslationY(0);style(label);label.setText(thai?R.string.popup_thai:R.string.popup_english);
        }
        handler.postDelayed(hide,1000);
    }
    private void fadeOut(){
        TextView current=label;if(current==null)return;int token=++generation;
        current.animate().alpha(0).setDuration(150).withEndAction(()->{if(label==current&&generation==token)remove();}).start();
    }
    void close(){generation++;handler.removeCallbacks(hide);remove();}
    void updateAppearance(){if(label!=null)style(label);}
    private void style(TextView view){int alpha=Math.round(255f*(100-FeedbackPreferences.transparency(context))/100f);GradientDrawable background=new GradientDrawable();background.setColor((alpha<<24)|0x1b2536);background.setCornerRadius(dp(16));view.setBackground(background);view.setElevation(alpha==0?0:dp(2));}
    private void remove(){TextView current=label;label=null;if(current!=null){current.animate().cancel();try{windows.removeViewImmediate(current);}catch(IllegalArgumentException alreadyRemoved){}}}
    private int dp(float value){return Math.round(value*context.getResources().getDisplayMetrics().density);}
}
