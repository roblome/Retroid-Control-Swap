package org.retroidswap.standalone;
import android.app.*;
import android.content.*;
import android.os.*;
import android.service.quicksettings.TileService;
public class RemapService extends Service {
 static volatile boolean busy=false, stopping=false;
 static volatile String result="Stopped — physical controller restored";
 static int desired=356;
 private final Handler h=new Handler(Looper.getMainLooper());
 private static final int ID=71;
 static int power(Context c){return Math.max(20,Math.min(100,c.getSharedPreferences("prefs",0).getInt("strength",100)));}
 static int modifier(Context c){android.content.SharedPreferences p=c.getSharedPreferences("prefs",0);return (p.getInt("modifier",2)<<9)|(p.getBoolean("toggleModifier",false)?2048:0)|(Math.max(20,Math.min(100,p.getInt("modifierStrength",75)))<<12)|(p.getBoolean("suppressModifier",true)?524288:0);}
 static void send(Context c,String action){Intent i=new Intent(c,RemapService.class).setAction(action); if(busy)c.startService(i);else if(!"stop".equals(action))c.startForegroundService(i);}
 static String status(){if(!busy)return result;if(stopping)return "Stopping — releasing controller…";int s=Engine.status();return s==1?"Running — normal D-pad":s==2?"Running — D-pad as analog":s==3?"Releasing controller…":"Starting — checking controller…";}
 private Notification notification(){PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,RemapService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);return new Notification.Builder(this,"remap").setSmallIcon(R.drawable.ic_swap).setContentTitle("Retroid Swap Standalone").setContentText(status()).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,R.drawable.ic_swap),"Stop and restore",stop).build()).build();}
 private void tile(){TileService.requestListeningState(this,new ComponentName(this,SwapTileService.class));}
 private final Runnable pulse=new Runnable(){public void run(){if(!busy)return;getSystemService(NotificationManager.class).notify(ID,notification());tile();h.postDelayed(this,700);}};
 @Override public void onCreate(){super.onCreate();getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("remap","Controller remapping",NotificationManager.IMPORTANCE_LOW));}
 @Override public int onStartCommand(Intent i,int flags,int id){String a=i==null?"stop":i.getAction();if("stop".equals(a)){if(busy){stopping=true;Engine.command(-1);tile();}else stopSelf();return START_NOT_STICKY;}if(stopping)return START_NOT_STICKY;
 int p=power(this);int next="normal".equals(a)?p:"strength".equals(a)?(desired&256)|p:"toggle".equals(a)&&busy?((desired&256)==0?256:0)|p:256|p;
 next|=busy?(desired&~511):modifier(this);
 if(busy){desired=next;Engine.command(next);tile();return START_NOT_STICKY;}
 if("strength".equals(a)){stopSelf();return START_NOT_STICKY;}
 desired=next;busy=true;stopping=false;result="Starting";
 try{Engine.prepare(next);startForeground(ID,notification());}catch(Throwable e){busy=false;result="Start failed: "+e;stopSelf();return START_NOT_STICKY;}
 new Thread(()->{int rc=-1,stage=0;String failure="";try{rc=Engine.run();stage=Engine.stage();}catch(Throwable e){failure=e.toString();}final int code=rc,step=stage;final String error=failure;h.post(()->{busy=false;stopping=false;result=code==0?"Stopped — physical controller restored":"Engine stopped (stage "+step+", code "+code+") "+error;h.removeCallbacks(pulse);tile();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();});},"Nova remapping").start();h.post(pulse);return START_NOT_STICKY;}
 @Override public void onDestroy(){h.removeCallbacks(pulse);if(busy){stopping=true;Engine.command(-1);}super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
