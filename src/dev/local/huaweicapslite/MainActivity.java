package dev.local.huaweicapslite;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.hardware.input.InputManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

public final class MainActivity extends Activity implements InputManager.InputDeviceListener {
    private static final int INK=0xff202b3d, MUTED=0xff637087, ACCENT=0xff2863da;
    private static final int BACKGROUND=0xfff3f5f9, BORDER=0xffe0e6ef;
    private static final int[] LABELS={R.string.profile_caps,R.string.profile_esc,R.string.profile_ctrl_space,R.string.profile_alt_shift};
    private TextView state;
    private TextView feedbackState;
    private TextView transparencyLabel;
    private SeekBar transparency;
    private LinearLayout transparencySection;
    private Switch popupToggle;
    private boolean updatingFeedback;
    private View statusDot;
    private InputManager input;

    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        FeedbackPreferences.removePreviewStatus(this);
        input=(InputManager)getSystemService(INPUT_SERVICE);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        boolean wide=getResources().getConfiguration().screenWidthDp>=900;
        int horizontal=wide?32:20;
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BACKGROUND);
        FrameLayout frame=new FrameLayout(this);
        frame.setPadding(dp(horizontal),dp(wide?36:24),dp(horizontal),dp(28));
        LinearLayout body=column();
        int available=getResources().getConfiguration().screenWidthDp-horizontal*2;
        FrameLayout.LayoutParams bodyParams=new FrameLayout.LayoutParams(dp(Math.min(1080,available)),FrameLayout.LayoutParams.WRAP_CONTENT,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        frame.addView(body,bodyParams);scroll.addView(frame);setContentView(scroll);

        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=text(R.string.app_name,wide?32:27,INK,true);
        header.addView(title,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
        body.addView(header);addText(body,R.string.subtitle,16,MUTED,false,8);

        LinearLayout status=card();LinearLayout statusHeader=new LinearLayout(this);statusHeader.setGravity(Gravity.CENTER_VERTICAL);
        statusHeader.addView(text(R.string.status_heading,13,MUTED,true),new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
        statusDot=new View(this);statusDot.setBackground(shape(0xffd39935,6,0));statusHeader.addView(statusDot,new LinearLayout.LayoutParams(dp(9),dp(9)));
        status.addView(statusHeader);state=addText(status,0,16,INK,true,10);
        LinearLayout.LayoutParams statusParams=block();statusParams.topMargin=dp(24);body.addView(status,statusParams);

        LinearLayout panels=new LinearLayout(this);panels.setOrientation(wide?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        LinearLayout settingsCard=card();addText(settingsCard,R.string.settings_heading,21,INK,true,0);
        addText(settingsCard,R.string.profile_note,15,MUTED,false,10);
        Button keyboard=button(R.string.hardware_settings,true);keyboard.setOnClickListener(v->settings(Settings.ACTION_HARD_KEYBOARD_SETTINGS));
        LinearLayout.LayoutParams primary=block();primary.topMargin=dp(20);settingsCard.addView(keyboard,primary);
        Button languages=button(R.string.language_settings,false);languages.setOnClickListener(v->languageSettings());
        LinearLayout.LayoutParams secondary=block();secondary.topMargin=dp(10);settingsCard.addView(languages,secondary);
        addText(settingsCard,R.string.setup_heading,13,INK,true,24);
        addText(settingsCard,R.string.setup_guide,14,MUTED,false,8);
        addText(settingsCard,R.string.original_heading,13,INK,true,20);
        addText(settingsCard,R.string.original_shortcuts,14,MUTED,false,8);
        symbols(settingsCard,R.string.symbol_english_label,R.string.symbol_english_keys,10);
        symbols(settingsCard,R.string.symbol_thai_label,R.string.symbol_thai_keys,8);

        LinearLayout typingCard=card();addText(typingCard,R.string.test_heading,21,INK,true,0);
        EditText test=new EditText(this);test.setId(4512);test.setTextSize(18);test.setTextColor(INK);test.setHintTextColor(MUTED);
        test.setHint(R.string.test_hint);test.setGravity(Gravity.TOP|Gravity.START);
        test.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        test.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        test.setPadding(dp(18),dp(16),dp(18),dp(16));test.setMinLines(4);
        StateListDrawable field=new StateListDrawable();field.addState(new int[]{android.R.attr.state_focused},shape(0xfff8faff,12,ACCENT));field.addState(new int[]{},shape(0xfff8faff,12,BORDER));test.setBackground(field);
        LinearLayout.LayoutParams fieldParams=block();fieldParams.topMargin=dp(18);fieldParams.weight=1;typingCard.addView(test,fieldParams);
        addText(typingCard,R.string.feedback_heading,15,INK,true,20);
        popupToggle=feedbackSwitch(R.string.popup_toggle);typingCard.addView(popupToggle,block());
        transparencySection=column();transparencyLabel=addText(transparencySection,0,12,MUTED,false,4);
        transparency=new SeekBar(this);transparency.setMax(100);transparency.setMinHeight(dp(44));transparencySection.addView(transparency,block());typingCard.addView(transparencySection,block());
        transparency.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            @Override public void onProgressChanged(SeekBar view,int value,boolean fromUser){transparencyLabel.setText(getString(R.string.popup_transparency,value));if(fromUser)FeedbackPreferences.setTransparency(MainActivity.this,value);}
            @Override public void onStartTrackingTouch(SeekBar view){}
            @Override public void onStopTrackingTouch(SeekBar view){}
        });
        popupToggle.setOnCheckedChangeListener((view,enabled)->{if(!updatingFeedback){FeedbackPreferences.set(this,FeedbackPreferences.POPUP,enabled);refreshFeedback();}});
        feedbackState=addText(typingCard,0,12,MUTED,false,8);
        Button accessibility=feedbackButton(R.string.popup_settings);accessibility.setOnClickListener(v->popupSettings());typingCard.addView(accessibility,block());
        if(wide){
            LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.MATCH_PARENT,1);
            left.setMarginEnd(dp(20));panels.addView(settingsCard,left);
            panels.addView(typingCard,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.MATCH_PARENT,1.15f));
        }else{
            panels.addView(settingsCard,block());LinearLayout.LayoutParams below=block();below.topMargin=dp(16);panels.addView(typingCard,below);
        }
        LinearLayout.LayoutParams panelsParams=block();panelsParams.topMargin=dp(20);body.addView(panels,panelsParams);
        LinearLayout footer=new LinearLayout(this);footer.setGravity(Gravity.END);
        Button checkUpdate=footerButton(R.string.check_updates);checkUpdate.setOnClickListener(v->UpdateChecker.check(this,checkUpdate));footer.addView(checkUpdate);
        Button about=footerButton(R.string.about_title);about.setOnClickListener(v->startActivity(new Intent(this,AboutActivity.class)));
        LinearLayout.LayoutParams aboutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);aboutParams.setMarginStart(dp(6));footer.addView(about,aboutParams);
        LinearLayout.LayoutParams footerParams=block();footerParams.topMargin=dp(12);body.addView(footer,footerParams);
        body.setFocusableInTouchMode(true);body.requestFocus();
    }
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout view=new LinearLayout(this);view.setOrientation(LinearLayout.VERTICAL);return view;}
    private LinearLayout.LayoutParams block(){return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);}
    private GradientDrawable shape(int fill,int radius,int stroke){GradientDrawable result=new GradientDrawable();result.setColor(fill);result.setCornerRadius(dp(radius));if(stroke!=0)result.setStroke(dp(1),stroke);return result;}
    private LinearLayout card(){LinearLayout view=column();view.setPadding(dp(24),dp(22),dp(24),dp(24));view.setBackground(shape(Color.WHITE,18,BORDER));return view;}
    private TextView text(int resource,int size,int color,boolean medium){TextView view=new TextView(this);if(resource!=0)view.setText(resource);view.setTextSize(size);view.setTextColor(color);view.setTypeface(Typeface.create(medium?"sans-serif-medium":"sans-serif",Typeface.NORMAL));view.setLineSpacing(dp(3),1);return view;}
    private TextView addText(LinearLayout parent,int resource,int size,int color,boolean medium,int top){TextView view=text(resource,size,color,medium);LinearLayout.LayoutParams params=block();params.topMargin=dp(top);parent.addView(view,params);return view;}
    private void symbols(LinearLayout parent,int label,int keys,int top){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.TOP);row.addView(text(label,14,MUTED,false),new LinearLayout.LayoutParams(dp(92),LinearLayout.LayoutParams.WRAP_CONTENT));row.addView(text(keys,14,MUTED,false),new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));LinearLayout.LayoutParams params=block();params.topMargin=dp(top);parent.addView(row,params);}
    private Button button(int resource,boolean primary){Button view=new Button(this);view.setText(resource);view.setTextSize(15);view.setAllCaps(false);view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));view.setTextColor(primary?Color.WHITE:INK);view.setMinHeight(dp(50));view.setPadding(dp(16),dp(12),dp(16),dp(12));view.setBackground(new RippleDrawable(ColorStateList.valueOf(primary?0x33ffffff:0x142863da),shape(primary?ACCENT:Color.WHITE,11,primary?0:BORDER),null));return view;}
    private void settings(String action){
        try{startActivity(new Intent(action));}
        catch(ActivityNotFoundException|SecurityException unavailable){Toast.makeText(this,R.string.settings_unavailable,Toast.LENGTH_LONG).show();}
    }
    private void languageSettings(){
        try{startActivity(new Intent().setClassName("com.android.settings","com.android.settings.LanguageSettings"));}
        catch(ActivityNotFoundException|SecurityException unavailable){settings(Settings.ACTION_INPUT_METHOD_SETTINGS);}
    }
    private void popupSettings(){
        Intent intent=new Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS").putExtra(Intent.EXTRA_COMPONENT_NAME,new ComponentName(this,LanguagePopupService.class));
        try{startActivity(intent);}
        catch(ActivityNotFoundException|SecurityException unavailable){settings(Settings.ACTION_ACCESSIBILITY_SETTINGS);Toast.makeText(this,R.string.popup_settings_hint,Toast.LENGTH_LONG).show();}
    }
    private Switch feedbackSwitch(int text){Switch view=new Switch(this);view.setText(text);view.setTextSize(14);view.setTextColor(INK);view.setMinHeight(dp(48));view.setPadding(0,dp(4),dp(10),dp(4));view.setSwitchPadding(dp(8));return view;}
    private Button feedbackButton(int text){Button view=new Button(this);view.setText(text);view.setTextSize(13);view.setTextColor(ACCENT);view.setAllCaps(false);view.setStateListAnimator(null);view.setMinHeight(dp(44));view.setPadding(dp(10),dp(8),dp(10),dp(8));view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x142863da),shape(Color.TRANSPARENT,10,0),null));return view;}
    private Button footerButton(int text){Button view=new Button(this);view.setText(text);view.setTextSize(13);view.setTextColor(MUTED);view.setAllCaps(false);view.setStateListAnimator(null);view.setMinWidth(0);view.setMinHeight(dp(48));view.setPadding(dp(12),dp(8),dp(12),dp(8));view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x142863da),shape(Color.TRANSPARENT,10,0),null));return view;}
    private void refreshFeedback(){
        updatingFeedback=true;popupToggle.setChecked(FeedbackPreferences.popup(this));updatingFeedback=false;
        int level=FeedbackPreferences.transparency(this);transparency.setProgress(level);transparencyLabel.setText(getString(R.string.popup_transparency,level));transparencySection.setVisibility(FeedbackPreferences.popup(this)?View.VISIBLE:View.GONE);
        boolean any=FeedbackPreferences.popup(this),enabled=LanguagePopupService.isEnabled(this);
        feedbackState.setText(any&&!enabled?R.string.feedback_accessibility_needed:any?R.string.feedback_enabled:R.string.feedback_disabled);
    }
    private void refresh(){
        refreshFeedback();
        InputDevice chosen=null;
        for(int id:InputDevice.getDeviceIds()){
            InputDevice device=InputDevice.getDevice(id);
            if(device!=null&&!device.isVirtual()&&device.getKeyboardType()==InputDevice.KEYBOARD_TYPE_ALPHABETIC){
                if(chosen==null)chosen=device;
                if(device.getName().equals("HUAWEI Glide Keyboard")){chosen=device;break;}
            }
        }
        statusDot.setBackground(shape(0xffd39935,6,0));
        if(chosen==null){state.setText(R.string.keyboard_missing);return;}
        KeyCharacterMap map=chosen.getKeyCharacterMap();
        char marker=map.getDisplayLabel(KeyEvent.KEYCODE_ESCAPE);
        int profile=marker=='⇄'?1:marker=='⇅'?2:marker=='⇆'?3:0;
        int languageMeta=KeyEvent.META_SCROLL_LOCK_ON;
        if(map.get(KeyEvent.KEYCODE_A,0)!='a'||map.get(KeyEvent.KEYCODE_A,languageMeta)!='ฟ'){
            state.setText(getString(R.string.keyboard_not_ready,chosen.getName()));return;
        }
        state.setText(getString(R.string.keyboard_ready,chosen.getName(),getString(LABELS[profile])));
        statusDot.setBackground(shape(0xff23976c,6,0));
    }
    @Override protected void onResume(){super.onResume();input.registerInputDeviceListener(this,new Handler(getMainLooper()));refresh();}
    @Override protected void onPause(){input.unregisterInputDeviceListener(this);super.onPause();}
    @Override public void onInputDeviceAdded(int id){refresh();}
    @Override public void onInputDeviceRemoved(int id){refresh();}
    @Override public void onInputDeviceChanged(int id){refresh();}
}
