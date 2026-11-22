package dev.local.huaweicapslite;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class AboutActivity extends Activity {
    private static final int INK=0xff202b3d,MUTED=0xff637087,ACCENT=0xff2863da,BG=0xfff3f5f9,BORDER=0xffe0e6ef;
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        FrameLayout frame=new FrameLayout(this);frame.setPadding(dp(20),dp(20),dp(20),dp(28));
        LinearLayout body=column();int width=Math.min(760,getResources().getConfiguration().screenWidthDp-40);
        frame.addView(body,new FrameLayout.LayoutParams(dp(width),FrameLayout.LayoutParams.WRAP_CONTENT,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
        scroll.addView(frame);setContentView(scroll);

        Button back=button(R.string.back,false);back.setCompoundDrawablePadding(dp(6));back.setText("←  "+getString(R.string.back));
        back.setOnClickListener(v->finish());body.addView(back,new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,dp(48)));
        LinearLayout intro=card();LinearLayout identity=new LinearLayout(this);identity.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon=new ImageView(this);icon.setImageResource(R.mipmap.app_icon);icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(dp(60),dp(60));iconParams.setMarginEnd(dp(16));identity.addView(icon,iconParams);
        LinearLayout names=column();add(names,R.string.app_name,27,INK,true,0);add(names,R.string.app_version,14,MUTED,false,4);identity.addView(names,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
        intro.addView(identity);add(intro,R.string.about_intro,15,MUTED,false,18);
        Button checkUpdate=button(R.string.check_updates,false);checkUpdate.setTextColor(ACCENT);checkUpdate.setOnClickListener(v->UpdateChecker.check(this,checkUpdate));place(intro,checkUpdate,12);place(body,intro,12);

        LinearLayout terms=card();add(terms,R.string.terms_title,21,INK,true,0);
        section(terms,R.string.terms_use_title,R.string.terms_use_body);
        section(terms,R.string.terms_license_title,R.string.terms_license_body);
        section(terms,R.string.terms_compatibility_title,R.string.terms_compatibility_body);
        section(terms,R.string.terms_privacy_title,R.string.terms_privacy_body);
        Button license=button(R.string.license_button,false);license.setOnClickListener(v->showLicense());place(terms,license,14);place(body,terms,18);

        LinearLayout contact=card();add(contact,R.string.contact_title,21,INK,true,0);add(contact,R.string.contact_body,15,MUTED,false,10);
        TextView email=add(contact,R.string.contact_email,15,ACCENT,false,10);email.setTextIsSelectable(true);
        Button mail=button(R.string.contact_button,true);mail.setOnClickListener(v->contact());place(contact,mail,16);place(body,contact,18);
    }
    private void contact(){
        String email=getString(R.string.contact_email),subject=getString(R.string.contact_subject,getString(R.string.app_version));
        Intent intent=new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:"+email+"?subject="+Uri.encode(subject)));
        intent.putExtra(Intent.EXTRA_EMAIL,new String[]{email});intent.putExtra(Intent.EXTRA_SUBJECT,subject);
        try{startActivity(intent);}
        catch(ActivityNotFoundException unavailable){
            new AlertDialog.Builder(this).setTitle(R.string.contact_title).setMessage(getString(R.string.mail_unavailable,email))
                .setPositiveButton(R.string.copy_email,(dialog,which)->{
                    ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name),email));
                    Toast.makeText(this,R.string.email_copied,Toast.LENGTH_SHORT).show();
                }).setNegativeButton(android.R.string.cancel,null).show();
        }
    }
    private void showLicense(){
        StringBuilder content=new StringBuilder();
        try{
            for(int resource:new int[]{R.raw.license,R.raw.notice}){
                try(BufferedReader reader=new BufferedReader(new InputStreamReader(getResources().openRawResource(resource),StandardCharsets.UTF_8))){
                    String line;while((line=reader.readLine())!=null)content.append(line).append('\n');
                }
                content.append('\n');
            }
        }catch(java.io.IOException unavailable){Toast.makeText(this,R.string.license_unavailable,Toast.LENGTH_LONG).show();return;}
        TextView text=new TextView(this);text.setText(content);text.setTextSize(13);text.setTextColor(INK);text.setTextIsSelectable(true);text.setPadding(dp(20),dp(12),dp(20),dp(16));
        ScrollView scroll=new ScrollView(this);scroll.addView(text);
        FrameLayout holder=new FrameLayout(this);holder.addView(scroll,new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,dp(Math.max(140,Math.min(420,getResources().getConfiguration().screenHeightDp-200)))));
        new AlertDialog.Builder(this).setTitle(R.string.license_button).setView(holder).setPositiveButton(android.R.string.ok,null).show();
    }
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout view=new LinearLayout(this);view.setOrientation(LinearLayout.VERTICAL);return view;}
    private GradientDrawable shape(int fill,int radius,int border){GradientDrawable result=new GradientDrawable();result.setColor(fill);result.setCornerRadius(dp(radius));if(border!=0)result.setStroke(dp(1),border);return result;}
    private LinearLayout card(){LinearLayout view=column();view.setPadding(dp(24),dp(22),dp(24),dp(24));view.setBackground(shape(Color.WHITE,18,BORDER));return view;}
    private void place(LinearLayout parent,View child,int top){LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);params.topMargin=dp(top);parent.addView(child,params);}
    private TextView add(LinearLayout parent,int resource,int size,int color,boolean medium,int top){TextView text=new TextView(this);text.setText(resource);text.setTextSize(size);text.setTextColor(color);text.setTypeface(Typeface.create(medium?"sans-serif-medium":"sans-serif",Typeface.NORMAL));text.setLineSpacing(dp(3),1);place(parent,text,top);return text;}
    private void section(LinearLayout parent,int title,int body){add(parent,title,15,INK,true,20);add(parent,body,15,MUTED,false,6);}
    private Button button(int resource,boolean primary){Button view=new Button(this);view.setText(resource);view.setTextSize(14);view.setAllCaps(false);view.setTextColor(primary?Color.WHITE:MUTED);view.setStateListAnimator(null);view.setMinWidth(0);view.setMinHeight(dp(48));view.setPadding(dp(14),dp(10),dp(14),dp(10));view.setBackground(new RippleDrawable(ColorStateList.valueOf(primary?0x33ffffff:0x142863da),shape(primary?ACCENT:Color.TRANSPARENT,11,0),null));return view;}
}
