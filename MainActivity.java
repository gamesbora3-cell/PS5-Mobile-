package com.boragames.ps5launcher;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.io.*;

public class MainActivity extends Activity {
    private static final String HOST="launcher.android.local";
    private WebView web;
    private final Map<String, ResolveInfo> apps = new LinkedHashMap<>();
    private void fullscreen(){ getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onCreate(Bundle b){
        super.onCreate(b); fullscreen(); refreshApps();
        FrameLayout root=new FrameLayout(this); web=new WebView(this); web.setBackgroundColor(0xff101420);
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setBlockNetworkLoads(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.addJavascriptInterface(new Bridge(),"BoraAndroid");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return !local(r.getUrl());}
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r){
                Uri u=r.getUrl(); if(!local(u))return error(403);
                String p=u.getPath(); if(p==null||p.contains("..")||!p.startsWith("/")) return error(404);
                if(p.startsWith("/icons/")){
                    String id=p.substring(7); if(id.endsWith(".png"))id=id.substring(0,id.length()-4);
                    try {ResolveInfo ri; synchronized(apps){ri=apps.get(id);} if(ri==null)return error(404);
                        Drawable d=ri.loadIcon(getPackageManager()); Bitmap bm=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888); Canvas c=new Canvas(bm); d.setBounds(0,0,192,192);d.draw(c);ByteArrayOutputStream out=new ByteArrayOutputStream();bm.compress(Bitmap.CompressFormat.PNG,100,out);bm.recycle();return new WebResourceResponse("image/png",null,new ByteArrayInputStream(out.toByteArray()));
                    }catch(Exception e){return error(404);}
                }
                try {String name="upstream"+p;String mime=URLConnectionGuess(p);return new WebResourceResponse(mime,mime.startsWith("text/")||mime.contains("javascript")?"UTF-8":null,getAssets().open(name));}catch(Exception e){return error(404);}
            }
        });
        root.addView(web,new FrameLayout.LayoutParams(-1,-1));
        Button nativeApps=new Button(this); nativeApps.setText("Android Apps");nativeApps.setAllCaps(false);nativeApps.setTextSize(12);nativeApps.setOnClickListener(v->showApps());
        FrameLayout.LayoutParams pos=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);pos.setMargins(8,8,8,8);root.addView(nativeApps,pos);setContentView(root);
        web.loadUrl("https://"+HOST+"/index.html");
    }
    private boolean local(Uri u){return "https".equals(u.getScheme())&&HOST.equals(u.getHost())&&(u.getPort()==-1||u.getPort()==443);}
    private WebResourceResponse error(int status){return new WebResourceResponse("text/plain","UTF-8",status,status==403?"Forbidden":"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
    private String URLConnectionGuess(String p){String q=p.toLowerCase(Locale.ROOT);if(q.endsWith(".js")||q.endsWith(".mjs"))return "text/javascript";if(q.endsWith(".css"))return "text/css";if(q.endsWith(".html"))return "text/html";if(q.endsWith(".json"))return "application/json";if(q.endsWith(".svg"))return "image/svg+xml";if(q.endsWith(".woff2"))return "font/woff2";if(q.endsWith(".woff"))return "font/woff";if(q.endsWith(".ogg"))return "audio/ogg";if(q.endsWith(".mp3"))return "audio/mpeg";if(q.endsWith(".webm"))return "video/webm";if(q.endsWith(".png"))return "image/png";if(q.endsWith(".jpg")||q.endsWith(".jpeg"))return "image/jpeg";if(q.endsWith(".webp"))return "image/webp";return "application/octet-stream";}
    private void refreshApps(){
        Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);List<ResolveInfo> list=getPackageManager().queryIntentActivities(i,0);list.sort(Comparator.comparing(x->x.loadLabel(getPackageManager()).toString().toLowerCase(Locale.ROOT)));
        synchronized(apps){apps.clear();for(ResolveInfo r:list){String id=r.activityInfo.packageName;if(!id.equals(getPackageName()))apps.putIfAbsent(id,r);}}
    }
    private String listJson(){refreshApps();JSONArray a=new JSONArray();synchronized(apps){for(Map.Entry<String,ResolveInfo> e:apps.entrySet())try{JSONObject j=new JSONObject();j.put("id",e.getKey());j.put("name",e.getValue().loadLabel(getPackageManager()).toString());j.put("category",e.getValue().activityInfo.applicationInfo.category==ApplicationInfo.CATEGORY_GAME?"game":"media");a.put(j);}catch(JSONException ignored){}}return a.toString();}
    private boolean launch(String id){ResolveInfo ri;synchronized(apps){ri=apps.get(id);}if(ri==null)return false;try{Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);i.setClassName(ri.activityInfo.packageName,ri.activityInfo.name);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);return true;}catch(Exception e){return false;}}
    private void showApps(){refreshApps(); final ArrayList<String> ids=new ArrayList<>(),labels=new ArrayList<>();synchronized(apps){for(Map.Entry<String,ResolveInfo> e:apps.entrySet()){ids.add(e.getKey());labels.add(e.getValue().loadLabel(getPackageManager()).toString());}}new AlertDialog.Builder(this).setTitle("Installed Android apps").setItems(labels.toArray(new String[0]),(d,n)->{if(!launch(ids.get(n)))Toast.makeText(this,"Unable to open app",Toast.LENGTH_SHORT).show();}).setNegativeButton("Close",null).show();}
    public class Bridge {
        @JavascriptInterface public String listApps(){return listJson();}
        @JavascriptInterface public boolean launchApp(String id){synchronized(apps){if(!apps.containsKey(id))return false;}runOnUiThread(()->{if(!launch(id))Toast.makeText(MainActivity.this,"Unable to open app",Toast.LENGTH_SHORT).show();});return true;}
        @JavascriptInterface public void exit(){runOnUiThread(()->finish());}
        @JavascriptInterface public void minimize(){runOnUiThread(()->moveTaskToBack(true));}
    }
    @Override protected void onResume(){super.onResume();fullscreen();if(web!=null){web.onResume();web.evaluateJavascript("window.BoraRefresh && window.BoraRefresh()",null);}}
    @Override protected void onPause(){if(web!=null)web.onPause();super.onPause();}
    @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)fullscreen();}
    @Override public void onBackPressed(){if(web!=null)web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape',code:'Escape',bubbles:true}));",null);}
}
