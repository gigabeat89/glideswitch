package dev.local.huaweicapslite;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.SparseBooleanArray;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Optional visual feedback and Huawei PC Engine (WPS Office PC) input bridge. */
public final class LanguagePopupService extends AccessibilityService implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String HSL_PACKAGE="com.huawei.hsl";
    private static final String HSL_EDIT_ID="com.huawei.hsl:id/mtest";
    private static final int NON_TEXT_MODIFIERS=KeyEvent.META_CTRL_MASK|KeyEvent.META_ALT_MASK|KeyEvent.META_META_MASK;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final SparseBooleanArray consumedKeys=new SparseBooleanArray();
    private ExecutorService hslExecutor;
    private LanguagePopup popup;
    private volatile String activePackage="";

    @Override protected void onServiceConnected(){
        AccessibilityServiceInfo info=getServiceInfo();
        if(info!=null){
            info.flags|=AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
            info.eventTypes=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED|AccessibilityEvent.TYPE_VIEW_FOCUSED;
            setServiceInfo(info);
        }
        hslExecutor=Executors.newSingleThreadExecutor();
        popup=new LanguagePopup(this,handler);
        refreshActivePackage();
        FeedbackPreferences.removePreviewStatus(this);
        FeedbackPreferences.get(this).registerOnSharedPreferenceChangeListener(this);
        updateOutputs();
    }

    @Override protected boolean onKeyEvent(KeyEvent event){
        boolean hsl=HSL_PACKAGE.equals(activePackage);
        if(event.getKeyCode()==KeyEvent.KEYCODE_SCROLL_LOCK){
            Boolean thai=languageFromEvent(event);
            if(thai!=null&&FeedbackPreferences.popup(this)){
                handler.post(()->{
                    if(FeedbackPreferences.popup(this)&&popup!=null)popup.show(thai);
                });
            }
            if(hsl&&glideSwitchMap(event)!=null){
                // Block raw scan code (e.g. scanCode 58 = Linux Caps Lock) from reaching HSL/FreeRDP.
                return true;
            }
            return false;
        }
        if(hsl){
            return handleHslKeyEvent(event);
        }
        if(consumedKeys.size()>0)consumedKeys.clear();
        return false;
    }

    private boolean handleHslKeyEvent(KeyEvent event){
        int action=event.getAction();
        int keyCode=event.getKeyCode();
        if(action==KeyEvent.ACTION_UP){
            if(consumedKeys.get(keyCode)){
                consumedKeys.delete(keyCode);
                return true;
            }
            return false;
        }
        if(action!=KeyEvent.ACTION_DOWN)return false;
        if((event.getMetaState()&KeyEvent.META_SCROLL_LOCK_ON)==0)return false;
        if((event.getMetaState()&NON_TEXT_MODIFIERS)!=0)return false;
        KeyCharacterMap map=glideSwitchMap(event);
        if(map==null)return false;
        int ch=map.get(keyCode,event.getMetaState());
        if(ch<=0||(ch&KeyCharacterMap.COMBINING_ACCENT)!=0)return false;
        if(ch<0x20)return false;
        if(ch==' '&&event.isShiftPressed())return false;
        consumedKeys.put(keyCode,true);
        commitToHsl(String.valueOf((char)ch));
        return true;
    }

    private void commitToHsl(String text){
        ExecutorService executor=hslExecutor;
        if(executor==null||executor.isShutdown())return;
        executor.execute(()->{
            AccessibilityNodeInfo node=findHslEditText();
            if(node==null)return;
            try{
                Bundle args=new Bundle();
                args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);
                node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args);
            }finally{
                node.recycle();
            }
        });
    }

    private AccessibilityNodeInfo findHslEditText(){
        AccessibilityNodeInfo focused=findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if(focused!=null){
            CharSequence pkg=focused.getPackageName();
            if(pkg!=null&&HSL_PACKAGE.equals(pkg.toString()))return focused;
            focused.recycle();
        }
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null)return null;
        try{
            CharSequence pkg=root.getPackageName();
            if(pkg==null||!HSL_PACKAGE.equals(pkg.toString()))return null;
            List<AccessibilityNodeInfo> nodes=root.findAccessibilityNodeInfosByViewId(HSL_EDIT_ID);
            if(nodes==null||nodes.isEmpty())return null;
            AccessibilityNodeInfo target=nodes.get(0);
            for(int i=1;i<nodes.size();i++)nodes.get(i).recycle();
            return target;
        }finally{
            root.recycle();
        }
    }

    private void refreshActivePackage(){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null)return;
        try{
            CharSequence pkg=root.getPackageName();
            if(pkg!=null){
                String name=pkg.toString();
                if(!name.equals(activePackage)){
                    activePackage=name;
                    if(!HSL_PACKAGE.equals(name))consumedKeys.clear();
                }
            }
        }finally{
            root.recycle();
        }
    }

    private static KeyCharacterMap glideSwitchMap(KeyEvent event){
        InputDevice device=InputDevice.getDevice(event.getDeviceId());
        if(device==null||device.isVirtual()||device.getKeyboardType()!=InputDevice.KEYBOARD_TYPE_ALPHABETIC)return null;
        KeyCharacterMap map=device.getKeyCharacterMap();
        if(map.get(KeyEvent.KEYCODE_A,0)!='a'||map.get(KeyEvent.KEYCODE_A,KeyEvent.META_SCROLL_LOCK_ON)!='ฟ')return null;
        return map;
    }

    /** The event meta state is authoritative; no independently toggled language counter. */
    public static Boolean languageFromEvent(KeyEvent event){
        return isSwitchRelease(event)?languageStateFromEvent(event):null;
    }
    private static boolean isSwitchRelease(KeyEvent event){return event.getAction()==KeyEvent.ACTION_UP&&event.getRepeatCount()==0&&event.getKeyCode()==KeyEvent.KEYCODE_SCROLL_LOCK;}
    public static Boolean languageStateFromEvent(KeyEvent event){
        if(event.getAction()!=KeyEvent.ACTION_DOWN&&event.getAction()!=KeyEvent.ACTION_UP)return null;
        if(glideSwitchMap(event)==null)return null;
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
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event==null)return;
        refreshActivePackage();
    }
    @Override public void onInterrupt(){if(popup!=null)popup.close();}
    @Override public boolean onUnbind(Intent intent){clear();return super.onUnbind(intent);}
    @Override public void onDestroy(){clear();super.onDestroy();}
    private void clear(){
        FeedbackPreferences.get(this).unregisterOnSharedPreferenceChangeListener(this);
        handler.removeCallbacksAndMessages(null);
        consumedKeys.clear();
        if(hslExecutor!=null){hslExecutor.shutdownNow();hslExecutor=null;}
        if(popup!=null){popup.close();popup=null;}
    }
}
