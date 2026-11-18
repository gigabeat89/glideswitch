package dev.local.huaweicapslite;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.hardware.input.InputManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.widget.*;

public final class MainActivity extends Activity implements InputManager.InputDeviceListener {
    private TextView state;
    private Spinner profiles;
    private InputManager input;
    private static final int[] LABELS={R.string.profile_caps,R.string.profile_esc};
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);input=(InputManager)getSystemService(INPUT_SERVICE);
        LinearLayout body=new LinearLayout(this);body.setOrientation(1);
        int pad=(int)(20*getResources().getDisplayMetrics().density);body.setPadding(pad,pad,pad,pad);
        text(body,R.string.app_name,27);text(body,R.string.subtitle,19);
        text(body,R.string.profile_heading,18);
        profiles=new Spinner(this);
        ArrayAdapter<CharSequence> adapter=ArrayAdapter.createFromResource(this,R.array.key_profiles,android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);profiles.setAdapter(adapter);body.addView(profiles);
        text(body,R.string.profile_note,16);text(body,R.string.setup_guide,16);
        Button setup=new Button(this);setup.setText(R.string.hardware_settings);
        setup.setOnClickListener(v->{
            int selected=Math.max(0,Math.min(LABELS.length-1,profiles.getSelectedItemPosition()));
            Toast.makeText(this,getString(R.string.select_profile_hint,getString(LABELS[selected])),Toast.LENGTH_LONG).show();
            settings(Settings.ACTION_HARD_KEYBOARD_SETTINGS);
        });body.addView(setup);
        Button languages=new Button(this);languages.setText(R.string.language_settings);
        languages.setOnClickListener(v->languageSettings());body.addView(languages);
        text(body,R.string.usage,16);state=text(body,0,16);
        text(body,R.string.test_heading,18);
        EditText test=new EditText(this);test.setId(4512);test.setHint(R.string.test_hint);test.setMinLines(3);test.setSaveEnabled(false);body.addView(test);
        text(body,R.string.footer,15);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);setContentView(scroll);
    }
    private void settings(String action){
        try{startActivity(new Intent(action));}
        catch(ActivityNotFoundException unavailable){Toast.makeText(this,R.string.settings_unavailable,Toast.LENGTH_LONG).show();}
    }
    private void languageSettings(){
        try{startActivity(new Intent().setClassName("com.android.settings","com.android.settings.LanguageSettings"));}
        catch(ActivityNotFoundException|SecurityException unavailable){settings(Settings.ACTION_INPUT_METHOD_SETTINGS);}
    }
    private TextView text(LinearLayout parent,int resource,int size){
        TextView view=new TextView(this);if(resource!=0)view.setText(resource);view.setTextSize(size);view.setPadding(0,8,0,10);parent.addView(view);return view;
    }
    private void refresh(boolean updateSelection){
        InputDevice chosen=null;
        for(int id:InputDevice.getDeviceIds()){
            InputDevice d=InputDevice.getDevice(id);
            if(d!=null&&!d.isVirtual()&&d.getKeyboardType()==InputDevice.KEYBOARD_TYPE_ALPHABETIC){
                if(chosen==null)chosen=d;
                if(d.getName().equals("HUAWEI Glide Keyboard")){chosen=d;break;}
            }
        }
        if(chosen==null){state.setText(R.string.keyboard_missing);return;}
        KeyCharacterMap map=chosen.getKeyCharacterMap();
        int profile=map.getDisplayLabel(KeyEvent.KEYCODE_ESCAPE)=='⇄'?1:0;
        int languageMeta=profile==1?KeyEvent.META_SCROLL_LOCK_ON:KeyEvent.META_CAPS_LOCK_ON;
        if(map.get(KeyEvent.KEYCODE_A,0)!='a'||map.get(KeyEvent.KEYCODE_A,languageMeta)!='ฟ'){
            state.setText(getString(R.string.keyboard_not_ready,chosen.getName()));return;
        }
        state.setText(getString(R.string.keyboard_ready,chosen.getName(),getString(LABELS[profile])));
        if(updateSelection)profiles.setSelection(profile);
    }
    @Override protected void onResume(){super.onResume();input.registerInputDeviceListener(this,new Handler(getMainLooper()));refresh(true);}
    @Override protected void onPause(){input.unregisterInputDeviceListener(this);super.onPause();}
    @Override public void onInputDeviceAdded(int id){refresh(false);}
    @Override public void onInputDeviceRemoved(int id){refresh(false);}
    @Override public void onInputDeviceChanged(int id){refresh(false);}
}
