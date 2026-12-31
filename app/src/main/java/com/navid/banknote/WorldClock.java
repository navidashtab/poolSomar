package com.navid.banknote;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

final class WorldClock extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Calendar time=Calendar.getInstance();
    private final RectF tile=new RectF();
    private boolean available,day;
    private int hour,minute,second;

    WorldClock(MainActivity a){super(a);paint.setTypeface(a.font);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
    void update(TimeZone zone,long now){
        available=zone!=null;
        if(available){
            time.setTimeZone(zone);time.setTimeInMillis(now);
            hour=time.get(Calendar.HOUR_OF_DAY);minute=time.get(Calendar.MINUTE);second=time.get(Calendar.SECOND);
            day=hour>=6&&hour<18;
        }
        invalidate();
    }
    @Override public CharSequence getContentDescription(){
        return available?"ساعت محلی "+MainActivity.local(String.format(Locale.ROOT,"%02d:%02d:%02d",hour,minute,second)):"ساعت محلی در دسترس نیست";
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float size=Math.min(getWidth(),getHeight());if(size<=0)return;
        c.save();c.translate((getWidth()-size)/2,(getHeight()-size)/2);c.scale(size/144f,size/144f);
        boolean light=available&&day;
        paint.setStyle(Paint.Style.FILL);tile.set(0,0,144,144);paint.setColor(light?0xffffeed2:0xff192641);c.drawRoundRect(tile,20,20,paint);
        paint.setColor(light?0xfffffbf3:0xff233450);c.drawCircle(72,72,60,paint);
        int ink=light?0xff35261d:0xfff1f5ff,marks=light?0xff927048:0xff9eadd0,accent=light?0xffa84916:0xffffc47d;
        paint.setTextAlign(Paint.Align.CENTER);
        if(!available){paint.setColor(ink);paint.setTextSize(18);c.drawText("—",72,78,paint);c.restore();return;}
        paint.setStrokeCap(Paint.Cap.ROUND);
        for(int i=0;i<60;i++){
            c.save();c.rotate(i*6,72,72);paint.setColor(marks);paint.setStrokeWidth(i%5==0?2f:1f);
            c.drawLine(72,16,72,i%5==0?22:19,paint);c.restore();
        }
        paint.setColor(ink);paint.setTextSize(14);
        c.drawText("۱۲",72,36,paint);c.drawText("۳",113,77,paint);c.drawText("۶",72,118,paint);c.drawText("۹",31,77,paint);
        hand(c,(hour%12)*30f+minute*.5f,28,5,ink);
        hand(c,minute*6f+second*.1f,40,3,ink);
        hand(c,second*6f,44,1.5f,accent);
        paint.setColor(accent);c.drawCircle(72,72,3.5f,paint);c.restore();
    }
    private void hand(Canvas c,float angle,float length,float width,int color){
        c.save();c.rotate(angle,72,72);paint.setColor(color);paint.setStrokeWidth(width);c.drawLine(72,78,72,72-length,paint);c.restore();
    }
}
