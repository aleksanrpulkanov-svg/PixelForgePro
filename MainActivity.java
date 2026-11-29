package com.pixelforge.studio;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> chooser;
    private static final int PICK_FILE = 42;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w=getWindow();
        w.setStatusBarColor(android.graphics.Color.rgb(17,18,23));
        w.setNavigationBarColor(android.graphics.Color.rgb(17,18,23));
        web=new WebView(this);
        web.setBackgroundColor(android.graphics.Color.rgb(17,18,23));
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> filePathCallback, FileChooserParams params) {
                if(chooser!=null) chooser.onReceiveValue(null);
                chooser=filePathCallback;
                Intent i=new Intent(Intent.ACTION_GET_CONTENT);
                i.setType("image/*");
                i.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(Intent.createChooser(i,"Выбрать изображение"),PICK_FILE);
                return true;
            }
        });
        web.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength)->{
            try {
                String filename="pixelforge-edit.png";
                if(contentDisposition!=null && contentDisposition.contains("filename=")){
                    filename=contentDisposition.substring(contentDisposition.indexOf("filename=")+9).replace("\"","").trim();
                }
                if(url.startsWith("data:")){
                    String[] parts=url.split(",",2);
                    byte[] data=android.util.Base64.decode(parts[1],android.util.Base64.DEFAULT);
                    File out=new File(getExternalFilesDir(null),filename);
                    try(FileOutputStream fos=new FileOutputStream(out)){fos.write(data);}
                    Toast.makeText(this,"Сохранено в файлы приложения: "+filename,Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this,"Экспортируй через браузерный диалог сохранения",Toast.LENGTH_SHORT).show();
                }
            } catch(Exception e){Toast.makeText(this,"Не удалось сохранить файл",Toast.LENGTH_SHORT).show();}
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_FILE && chooser!=null){
            Uri[] result=(resultCode==RESULT_OK && data!=null && data.getData()!=null)?new Uri[]{data.getData()}:null;
            chooser.onReceiveValue(result);chooser=null;
        }
    }
    @Override public void onBackPressed(){ if(web!=null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
