package nz.forge.coach;
import android.app.*;
import android.os.*;
import android.webkit.*;
import android.view.*;
import android.widget.Toast;
import java.io.*;
public class Main extends Activity {
    WebView web;
    String pending="";
    public void onCreate(Bundle state){
        super.onCreate(state);
        web=new WebView(this);
        android.widget.FrameLayout container=new android.widget.FrameLayout(this); container.addView(web); setContentView(container);
        if(Build.VERSION.SDK_INT>=35){
            container.setOnApplyWindowInsetsListener((v,i)->{
                android.graphics.Insets s=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(s.left,s.top,s.right,s.bottom);
                return i;
            });
            container.requestApplyInsets();
        }
        WebSettings opts=web.getSettings();
        opts.setJavaScriptEnabled(true);
        opts.setDomStorageEnabled(true);
        opts.setAllowFileAccess(false);
        opts.setAllowContentAccess(false);
        opts.setBlockNetworkLoads(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req){return true;}
        });
        web.addJavascriptInterface(this,"Forge");
        try(InputStream stream=getAssets().open("index.html")){
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            byte[] buf=new byte[8192]; int n;
            while((n=stream.read(buf))!=-1)data.write(buf,0,n);
            web.loadDataWithBaseURL("https://appassets.androidplatform.net/",data.toString("UTF-8"),"text/html","UTF-8",null);
        }catch(IOException e){throw new IllegalStateException(e);}
        Reminder.arm(this);
    }
    @JavascriptInterface public String time(){return Reminder.time(this);}
    @JavascriptInterface public void schedule(String t){
        if(!t.matches("([01][0-9]|2[0-3]):[0-5][0-9]|"))return;
        runOnUiThread(()->{
            if(!t.isEmpty()&&Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
                pending=t;
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
            }else applyTime(t);
        });
    }
    void applyTime(String t){
        getSharedPreferences("daily",0).edit().putString("time",t).apply();
        Reminder.arm(this);
        Toast.makeText(this,t.isEmpty()?"Reminder off":"Reminder set for around "+t,Toast.LENGTH_SHORT).show();
    }
    public void onRequestPermissionsResult(int id,String[] perms,int[] results){
        super.onRequestPermissionsResult(id,perms,results);
        if(results.length>0&&results[0]==0&&!pending.isEmpty())applyTime(pending);
        else Toast.makeText(this,"Enable Forge notifications in Settings to receive reminders",Toast.LENGTH_LONG).show();
        web.evaluateJavascript("if(route==='settings')show('settings')",null);
    }
    public void onBackPressed(){web.evaluateJavascript("back()",r->{if(!"true".equals(r))finish();});}
    String exportData;
    @JavascriptInterface public void writeBackup(String data){
        runOnUiThread(()->{
            exportData=data;
            android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
            i.setType("application/json").addCategory(android.content.Intent.CATEGORY_OPENABLE)
                .putExtra(android.content.Intent.EXTRA_TITLE,"Forge-backup.json");
            startActivityForResult(i,41);
        });
    }
    @JavascriptInterface public void readBackup(){
        runOnUiThread(()->startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(android.content.Intent.CATEGORY_OPENABLE).setType("*/*"),42));
    }
    protected void onActivityResult(int request,int result,android.content.Intent intent){
        super.onActivityResult(request,result,intent);
        if(result!=RESULT_OK||intent==null||intent.getData()==null)return;
        try{
            if(request==41){
                if(exportData==null)throw new IOException();
                try(OutputStream os=getContentResolver().openOutputStream(intent.getData(),"wt")){
                    os.write(exportData.getBytes("UTF-8"));
                }
                exportData=null;
                Toast.makeText(this,"Backup saved",Toast.LENGTH_SHORT).show();
            }else if(request==42){
                try(InputStream in=getContentResolver().openInputStream(intent.getData())){
                    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                    byte[] chunk=new byte[4096];int n;
                    while((n=in.read(chunk))!=-1){
                        if(bytes.size()+n>12000000)throw new IOException();
                        bytes.write(chunk,0,n);
                    }
                    String b64=android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP);
                    web.evaluateJavascript("importData(new TextDecoder().decode(Uint8Array.from(atob('"+b64+"'), x=>x.charCodeAt(0))))",null);
                }
            }
        }catch(Exception e){Toast.makeText(this,"File could not be read or written. Try again.",Toast.LENGTH_LONG).show();}
    }
}
