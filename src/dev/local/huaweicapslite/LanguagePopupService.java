package dev.local.huaweicapslite;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Handler;
import android.os.Looper;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;

/** Optional visual feedback only. Never consumes keys or retrieves screen content. */
public final class LanguagePopupService extends AccessibilityService implements SharedPreferences.OnSharedPreferenceChangeListener {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private LanguagePopup popup;

    @Override protected void onServiceConnected(){
        AccessibilityServiceInfo info=getServiceInfo();
        info.flags|=AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        info.eventTypes=0;
        setServiceInfo(info);
        popup=new LanguagePopup(this,handler);
        FeedbackPreferences.removePreviewStatus(this);
        FeedbackPreferences.get(this).registerOnSharedPreferenceChangeListener(this);
        updateOutputs();
    }
    @Override protected boolean onKeyEvent(KeyEvent event){
        if(!FeedbackPreferences.popup(this))return false;
        Boolean thai=languageFromEvent(event);
        if(thai!=null)handler.post(()->{
            if(FeedbackPreferences.popup(this)&&popup!=null)popup.show(thai);
        });
        return false;
    }
    /** The event meta state is authoritative; no independently toggled language counter. */
    public static Boolean languageFromEvent(KeyEvent event){
        return isSwitchRelease(event)?languageStateFromEvent(event):null;
    }
    private static boolean isSwitchRelease(KeyEvent event){return event.getAction()==KeyEvent.ACTION_UP&&event.getRepeatCount()==0&&event.getKeyCode()==KeyEvent.KEYCODE_SCROLL_LOCK;}
    public static Boolean languageStateFromEvent(KeyEvent event){
        if(event.getAction()!=KeyEvent.ACTION_DOWN&&event.getAction()!=KeyEvent.ACTION_UP)return null;
        InputDevice device=InputDevice.getDevice(event.getDeviceId());
        if(device==null||device.isVirtual()||device.getKeyboardType()!=InputDevice.KEYBOARD_TYPE_ALPHABETIC)return null;
        KeyCharacterMap map=device.getKeyCharacterMap();
        if(map.get(KeyEvent.KEYCODE_A,0)!='a'||map.get(KeyEvent.KEYCODE_A,KeyEvent.META_SCROLL_LOCK_ON)!='ฟ')return null;
        return (event.getMetaState()&KeyEvent.META_SCROLL_LOCK_ON)!=0;
    }
    @Override public void onSharedPreferenceChanged(SharedPreferences preferences,String key){if(FeedbackPreferences.TRANSPARENCY.equals(key)){if(popup!=null)popup.updateAppearance();}else if(FeedbackPreferences.POPUP.equals(key))updateOutputs();}
    private void updateOutputs(){
        if(!FeedbackPreferences.popup(this)&&popup!=null)popup.close();
    }
    public static boolean isEnabled(Context context){
        AccessibilityManager manager=(AccessibilityManager)context.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if(manager==null)return false;
        for(AccessibilityServiceInfo info:manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)){
            if(info.getResolveInfo()==null)continue;
            ServiceInfo service=info.getResolveInfo().serviceInfo;
            if(service!=null&&context.getPackageName().equals(service.packageName)&&LanguagePopupService.class.getName().equals(service.name))return true;
        }
        return false;
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration configuration){super.onConfigurationChanged(configuration);updateOutputs();}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){}
    @Override public void onInterrupt(){if(popup!=null)popup.close();}
    @Override public boolean onUnbind(Intent intent){clear();return super.onUnbind(intent);}
    @Override public void onDestroy(){clear();super.onDestroy();}
    private void clear(){FeedbackPreferences.get(this).unregisterOnSharedPreferenceChangeListener(this);handler.removeCallbacksAndMessages(null);if(popup!=null){popup.close();popup=null;}}
}
