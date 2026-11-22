package dev.local.huaweicapslite;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Manual, on-demand update check against the latest GitHub release. */
final class UpdateChecker {
    private static final String REPO="gigabeat89/glideswitch";
    private static final String LATEST_API="https://api.github.com/repos/"+REPO+"/releases/latest";
    private static final String LATEST_PAGE="https://github.com/"+REPO+"/releases/latest";
    private static final int TIMEOUT_MS=8000;

    private static final class Release {
        final String tag;
        final String pageUrl;
        final String apkUrl;
        final String notes;
        Release(String tag,String pageUrl,String apkUrl,String notes){
            this.tag=tag;this.pageUrl=pageUrl;this.apkUrl=apkUrl;this.notes=notes;
        }
    }

    static void check(Activity activity,Button trigger){
        final CharSequence originalText=trigger.getText();
        trigger.setEnabled(false);
        trigger.setText(R.string.update_checking);
        final String current=currentVersion(activity);
        final Handler main=new Handler(Looper.getMainLooper());
        new Thread(()->{
            Release release=null;
            String error=null;
            try{release=fetchLatest(current);}
            catch(IOException|JSONException failed){error=failed.getMessage();}
            final Release result=release;
            final String failure=error;
            main.post(()->{
                if(activity.isFinishing()||activity.isDestroyed())return;
                trigger.setEnabled(true);
                trigger.setText(originalText);
                if(result==null){
                    showError(activity,failure);
                    return;
                }
                showResult(activity,current,result);
            });
        },"glideswitch-update-check").start();
    }

    private static String currentVersion(Activity activity){
        try{
            PackageInfo info=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0);
            if(info.versionName!=null&&!info.versionName.trim().isEmpty())return info.versionName.trim();
        }catch(PackageManager.NameNotFoundException ignored){}
        return activity.getString(R.string.app_version);
    }

    private static Release fetchLatest(String current) throws IOException, JSONException {
        HttpURLConnection connection=(HttpURLConnection)new URL(LATEST_API).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Accept","application/vnd.github+json");
        connection.setRequestProperty("User-Agent","GlideSwitch/"+current);
        try{
            int status=connection.getResponseCode();
            if(status==HttpURLConnection.HTTP_OK){
                String payload=readAll(connection.getInputStream());
                return parseApiRelease(payload);
            }
            if(status==HttpURLConnection.HTTP_FORBIDDEN||status==429){
                return fetchLatestRedirect(current);
            }
            throw new IOException("HTTP "+status);
        }finally{
            connection.disconnect();
        }
    }

    private static Release fetchLatestRedirect(String current) throws IOException {
        HttpURLConnection connection=(HttpURLConnection)new URL(LATEST_PAGE).openConnection();
        connection.setRequestMethod("HEAD");
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent","GlideSwitch/"+current);
        try{
            int status=connection.getResponseCode();
            String location=connection.getHeaderField("Location");
            if((status==HttpURLConnection.HTTP_MOVED_TEMP||status==HttpURLConnection.HTTP_MOVED_PERM||status==307||status==308)&&location!=null){
                int marker=location.indexOf("/releases/tag/");
                if(marker>=0){
                    String tag=location.substring(marker+"/releases/tag/".length()).trim();
                    int query=tag.indexOf('?');
                    if(query>=0)tag=tag.substring(0,query);
                    if(!tag.isEmpty()){
                        String pageUrl="https://github.com/"+REPO+"/releases/tag/"+tag;
                        String apkUrl="https://github.com/"+REPO+"/releases/download/"+tag+"/glideswitch.apk";
                        return new Release(tag,pageUrl,apkUrl,"");
                    }
                }
            }
            throw new IOException("HTTP "+status);
        }finally{
            connection.disconnect();
        }
    }

    private static Release parseApiRelease(String payload) throws JSONException, IOException {
        JSONObject json=new JSONObject(payload);
        String tag=json.optString("tag_name","").trim();
        if(tag.isEmpty())throw new IOException("Missing tag_name");
        String pageUrl=safeGithubUrl(json.optString("html_url",""),LATEST_PAGE);
        String apkUrl=null;
        JSONArray assets=json.optJSONArray("assets");
        if(assets!=null){
            for(int i=0;i<assets.length();i++){
                JSONObject asset=assets.optJSONObject(i);
                if(asset==null)continue;
                String name=asset.optString("name","");
                if(name.endsWith(".apk")){
                    apkUrl=safeGithubUrl(asset.optString("browser_download_url",""),null);
                    if(apkUrl!=null)break;
                }
            }
        }
        String notes=json.optString("body","").trim();
        return new Release(tag,pageUrl,apkUrl,notes);
    }

    private static String safeGithubUrl(String candidate,String fallback){
        if(candidate!=null&&(candidate.startsWith("https://github.com/"+REPO+"/")||candidate.startsWith("https://objects.githubusercontent.com/"))){
            return candidate;
        }
        return fallback;
    }

    private static String readAll(InputStream stream) throws IOException {
        StringBuilder out=new StringBuilder();
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){
            String line;
            while((line=reader.readLine())!=null)out.append(line).append('\n');
        }
        return out.toString();
    }

    private static void showResult(Activity activity,String current,Release release){
        String currentLabel=displayVersion(current);
        String latestLabel=displayVersion(release.tag);
        if(compareVersions(release.tag,current)>0){
            StringBuilder message=new StringBuilder(activity.getString(R.string.update_available_body,currentLabel,latestLabel));
            if(!release.notes.isEmpty()){
                message.append("\n\n").append(release.notes);
            }
            AlertDialog.Builder dialog=new AlertDialog.Builder(activity)
                .setTitle(R.string.update_available_title)
                .setMessage(message.toString())
                .setNegativeButton(R.string.update_later,null);
            if(release.apkUrl!=null){
                dialog.setPositiveButton(R.string.update_download,(d,w)->openUrl(activity,release.apkUrl));
                dialog.setNeutralButton(R.string.update_release_page,(d,w)->openUrl(activity,release.pageUrl));
            }else{
                dialog.setPositiveButton(R.string.update_release_page,(d,w)->openUrl(activity,release.pageUrl));
            }
            dialog.show();
        }else{
            new AlertDialog.Builder(activity)
                .setTitle(R.string.update_up_to_date_title)
                .setMessage(activity.getString(R.string.update_up_to_date_body,currentLabel,latestLabel))
                .setPositiveButton(android.R.string.ok,null)
                .setNeutralButton(R.string.update_release_page,(d,w)->openUrl(activity,release.pageUrl))
                .show();
        }
    }

    private static void showError(Activity activity,String detail){
        String message=activity.getString(R.string.update_failed_body);
        if(detail!=null&&!detail.trim().isEmpty()){
            message=message+"\n\n("+detail.trim()+")";
        }
        new AlertDialog.Builder(activity)
            .setTitle(R.string.update_failed_title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok,null)
            .setNeutralButton(R.string.update_release_page,(d,w)->openUrl(activity,LATEST_PAGE))
            .show();
    }

    private static void openUrl(Activity activity,String url){
        try{
            activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));
        }catch(ActivityNotFoundException unavailable){
            Toast.makeText(activity,R.string.browser_unavailable,Toast.LENGTH_LONG).show();
        }
    }

    private static String displayVersion(String raw){
        String trimmed=raw==null?"":raw.trim();
        if(trimmed.isEmpty())return "";
        return (trimmed.startsWith("v")||trimmed.startsWith("V"))?trimmed:"v"+trimmed;
    }

    static int compareVersions(String left,String right){
        int[] a=parseVersion(left);
        int[] b=parseVersion(right);
        int max=Math.max(a.length,b.length);
        for(int i=0;i<max;i++){
            int av=i<a.length?a[i]:0;
            int bv=i<b.length?b[i]:0;
            if(av!=bv)return Integer.compare(av,bv);
        }
        return 0;
    }

    private static int[] parseVersion(String raw){
        if(raw==null)return new int[0];
        String s=raw.trim();
        if(s.startsWith("v")||s.startsWith("V"))s=s.substring(1);
        int dash=s.indexOf('-');
        if(dash>=0)s=s.substring(0,dash);
        int plus=s.indexOf('+');
        if(plus>=0)s=s.substring(0,plus);
        if(s.isEmpty())return new int[0];
        String[] parts=s.split("\\.");
        int[] nums=new int[parts.length];
        for(int i=0;i<parts.length;i++){
            String digits=parts[i].replaceAll("[^0-9].*$","");
            nums[i]=digits.isEmpty()?0:Integer.parseInt(digits);
        }
        return nums;
    }
}
