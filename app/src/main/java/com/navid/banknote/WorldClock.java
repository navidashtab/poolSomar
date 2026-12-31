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
    // Tile, dial, ink, minute marks and second-hand colors, in local-time order.
    private static final int[][] PALETTES={
        {0xff191a1e,0xff25272c,0xfff5f5f5,0xffa4a7ae,0xffe1be89},
        {0xffb9ddff,0xffe4f2ff,0xff17365b,0xff557aa4,0xff235db5},
        {0xfff7e9b8,0xfffff8db,0xff443719,0xff88713b,0xff9b6519},
        {0xffffd65b,0xffffedaa,0xff49330c,0xff87601b,0xff9b4a10},
        {0xffffb971,0xffffdbad,0xff4d2814,0xff98592c,0xffa43a16},
        {0xffef8033,0xffffb667,0xff49210f,0xff803d1a,0xff8a2516}
    };
    private boolean available;
    static int phase(int hour){return hour<6||hour>=21?0:hour<9?1:hour<12?2:hour<16?3:hour<19?4:5;}
    private int hour,minute,second;

    WorldClock(MainActivity a){super(a);paint.setTypeface(a.font);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
    void update(TimeZone zone,long now){
        available=zone!=null;
        if(available){
            time.setTimeZone(zone);time.setTimeInMillis(now);
            hour=time.get(Calendar.HOUR_OF_DAY);minute=time.get(Calendar.MINUTE);second=time.get(Calendar.SECOND);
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
        int[] colors=PALETTES[available?phase(hour):0];
        paint.setStyle(Paint.Style.FILL);tile.set(0,0,144,144);paint.setColor(colors[0]);c.drawRoundRect(tile,20,20,paint);
        paint.setColor(colors[1]);c.drawCircle(72,72,60,paint);
        int ink=colors[2],marks=colors[3],accent=colors[4];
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
