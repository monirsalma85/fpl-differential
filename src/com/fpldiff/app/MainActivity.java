package com.fpldiff.app;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.*;
import android.widget.*;
public class MainActivity extends Activity {
    private WebView web; private LinearLayout error; private ProgressBar bar;
    private ValueCallback<Uri[]> fileCb;
    private static final String HOME="https://app.fpldiff.workers.dev/";
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        FrameLayout root=new FrameLayout(this);
        web=new WebView(this);
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true); s.setSupportZoom(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,true);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
                String u=r.getUrl().toString();
                if(u.startsWith("https://app.fpldiff.workers.dev")||u.contains("accounts.google.com")||u.contains("supabase.co")) return false;
                try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u))); }catch(Exception e){}
                return true;
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
                if(r.isForMainFrame()){ web.setVisibility(View.GONE); error.setVisibility(View.VISIBLE); }
            }
            @Override public void onPageFinished(WebView v,String u){ bar.setVisibility(View.GONE); }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView v,int p){ bar.setProgress(p); bar.setVisibility(p<100?View.VISIBLE:View.GONE); }
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){
                if(fileCb!=null) fileCb.onReceiveValue(null);
                fileCb=cb;
                try{ startActivityForResult(params.createIntent(),1001); return true; }
                catch(Exception e){ fileCb=null; return false; }
            }
        });
        error=new LinearLayout(this); error.setOrientation(LinearLayout.VERTICAL);
        error.setGravity(Gravity.CENTER); error.setBackgroundColor(Color.parseColor("#06281c")); error.setPadding(64,64,64,64);
        TextView t=new TextView(this); t.setText("ما فيش اتصال"); t.setTextColor(Color.WHITE); t.setTextSize(28); t.setGravity(Gravity.CENTER);
        TextView d=new TextView(this); d.setText("تأكد من الإنترنت وحاول مرة ثانية"); d.setTextColor(Color.parseColor("#cfe8d8")); d.setTextSize(17); d.setGravity(Gravity.CENTER); d.setPadding(0,24,0,40);
        Button retry=new Button(this); retry.setText("حاول مرة ثانية"); retry.setTextSize(17);
        retry.setOnClickListener(v->{ error.setVisibility(View.GONE); web.setVisibility(View.VISIBLE); web.reload(); });
        error.addView(t); error.addView(d); error.addView(retry); error.setVisibility(View.GONE);
        bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); bar.setMax(100);
        root.addView(web,new FrameLayout.LayoutParams(-1,-1));
        root.addView(error,new FrameLayout.LayoutParams(-1,-1));
        root.addView(bar,new FrameLayout.LayoutParams(-1,10,Gravity.TOP));
        setContentView(root);
        if(b!=null) web.restoreState(b); else web.loadUrl(HOME);
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==1001&&fileCb!=null){
            Uri[] r=null;
            if(res==RESULT_OK&&data!=null&&data.getData()!=null) r=new Uri[]{data.getData()};
            fileCb.onReceiveValue(r); fileCb=null;
        }
    }
    @Override public void onBackPressed(){ if(error.getVisibility()==View.VISIBLE){ error.setVisibility(View.GONE); web.setVisibility(View.VISIBLE); } else if(web.canGoBack()) web.goBack(); else super.onBackPressed(); }
    @Override protected void onSaveInstanceState(Bundle b){ super.onSaveInstanceState(b); web.saveState(b); }
}
