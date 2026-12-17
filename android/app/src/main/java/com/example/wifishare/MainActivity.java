package com.example.wifishare;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.app.DownloadManager;
import android.content.Context;
import android.os.Environment;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {
    WebView web; ValueCallback<Uri[]> chooser; static final int PICK=42;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(14,14,14,6);root.setBackgroundColor(Color.rgb(243,245,248));
        EditText address=new EditText(this);address.setSingleLine(true);address.setHint("PC address, e.g. http://192.168.1.5:8765");address.setText("http://");root.addView(address);
        Button connect=new Button(this);connect.setText("Connect to PC");root.addView(connect);
        web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
                if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;
                try{startActivityForResult(p.createIntent(),PICK);return true;}catch(Exception e){chooser=null;return false;}
            }});
        web.setDownloadListener((url,ua,cd,mime,len)->{
            DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(url,cd,mime));
            req.setAllowedOverMetered(true);((DownloadManager)getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(req);
        });
        connect.setOnClickListener(v->{String u=address.getText().toString().trim();if(!u.startsWith("http://")&&!u.startsWith("https://"))u="http://"+u;web.loadUrl(u);});
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
    }
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));chooser=null;}}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
}
