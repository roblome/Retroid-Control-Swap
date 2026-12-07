package org.retroidswap.standalone;
import android.service.quicksettings.*;
import android.content.Intent;
public class SwapTileService extends TileService {
 private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable poll=new Runnable(){public void run(){refresh();handler.postDelayed(this,350);}};
 @Override public void onStartListening(){super.onStartListening();handler.removeCallbacks(poll);handler.post(poll);}
 @Override public void onStopListening(){handler.removeCallbacks(poll);super.onStopListening();}
 @Override public void onDestroy(){handler.removeCallbacks(poll);super.onDestroy();}
 private void refresh(){Tile t=getQsTile();if(t==null)return;t.setLabel("D-pad swap (standalone)");int s=RemapService.busy?Engine.status():0;t.setState(RemapService.stopping?Tile.STATE_UNAVAILABLE:s==2?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.setSubtitle(RemapService.stopping?"Stopping":s==2?"Analog mode":s==1?"Normal D-pad":RemapService.busy?"Starting":"Stopped");t.updateTile();}
 @Override public void onClick(){super.onClick();try{RemapService.send(this,"toggle");refresh();}catch(RuntimeException e){Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivityAndCollapse(i);}}
}
