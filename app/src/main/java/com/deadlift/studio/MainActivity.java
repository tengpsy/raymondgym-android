package com.deadlift.studio;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.Toast;
import android.view.View;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class MainActivity extends Activity {
 private static final String HOME="https://appassets.androidplatform.net/index.html";
 private WebView web;
 private ValueCallback<Uri[]> chooser;
 private String pendingText;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this); setContentView(web);
  if(android.os.Build.VERSION.SDK_INT>=35) web.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
  WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(true); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW); s.setMediaPlaybackRequiresUserGesture(false);
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r){
    Uri u=r.getUrl(); if("appassets.androidplatform.net".equals(u.getHost())){
     try {if("https".equals(u.getScheme())&&"/index.html".equals(u.getPath())) return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(IOException ignored){}
     return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));
    } return null;
   }
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !HOME.equals(r.getUrl().toString());}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p){
    if(chooser!=null)chooser.onReceiveValue(null); chooser=cb;
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("video/*");
    try{startActivityForResult(i,101);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;return false;}return true;
   }
  });
  web.addJavascriptInterface(new Object(){@JavascriptInterface public void saveReport(String text,String name,String mime){runOnUiThread(()->{
   if(!HOME.equals(web.getUrl())||text==null||text.length()>30000000||pendingText!=null)return;
   if(!"text/csv".equals(mime)&&!"text/plain".equals(mime))mimeFallback(text,name);else launchSave(text,name,mime);
  });}},"AndroidReport");
  web.loadUrl(HOME);
 }
 private void mimeFallback(String text,String name){launchSave(text,name,name!=null&&name.endsWith(".csv")?"text/csv":"text/plain");}
 private void launchSave(String text,String name,String mime){pendingText=text; Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name==null?"report.txt":name.replaceAll("[^a-zA-Z0-9_.-]","_"));try{startActivityForResult(i,102);}catch(Exception e){pendingText=null;Toast.makeText(this,"無法開啟儲存功能",Toast.LENGTH_SHORT).show();}}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);
  if(req==101&&chooser!=null){chooser.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);chooser=null;}
  if(req==102){String t=pendingText;pendingText=null;if(result==RESULT_OK&&data!=null&&data.getData()!=null&&t!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException();out.write(t.getBytes(StandardCharsets.UTF_8));Toast.makeText(this,"報告已儲存",Toast.LENGTH_SHORT).show();}catch(IOException e){Toast.makeText(this,"儲存失敗",Toast.LENGTH_SHORT).show();}}}
 }
 @Override protected void onDestroy(){if(chooser!=null)chooser.onReceiveValue(null);web.destroy();super.onDestroy();}
}
