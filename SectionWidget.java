package com.momen.organizer;
import android.app.PendingIntent;import android.appwidget.AppWidgetManager;import android.content.Context;import android.content.Intent;import android.widget.RemoteViews;
public abstract class SectionWidget extends android.appwidget.AppWidgetProvider {
 protected abstract int layout(); protected abstract String section(); protected abstract int titleId(); protected abstract int actionId(); protected abstract String title(); protected abstract String action();
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids){RemoteViews v=new RemoteViews(c.getPackageName(),layout());v.setTextViewText(titleId(),title());v.setTextViewText(actionId(),action());Intent i=new Intent(c,MainActivity.class);i.putExtra("startPage",section());i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);PendingIntent p=PendingIntent.getActivity(c,1000+id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(actionId(),p);m.updateAppWidget(id,v);}}
}
