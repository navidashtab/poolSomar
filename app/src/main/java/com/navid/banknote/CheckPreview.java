package com.navid.banknote;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.View;

/** Live educational check preview, using coordinates in the supplied artwork. */
final class CheckPreview extends View {
    private static final int WIDTH=1792, HEIGHT=1024, SPLIT=515;
    private final Bitmap artwork;
    private final Paint image=new Paint(Paint.FILTER_BITMAP_FLAG);
    private final TextPaint ink=new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Rect upper=new Rect(0,0,WIDTH,SPLIT);
    private final Rect lower=new Rect(0,SPLIT,WIDTH,HEIGHT);
    private String date="", dateWords="", digits="", amountWords="";
    private StaticLayout amount;
    private int extra;

    CheckPreview(MainActivity host){
        super(host);
        artwork=BitmapFactory.decodeResource(getResources(),R.drawable.chekyar_sample);
        ink.setTypeface(host.font);
        ink.setColor(0xff152448);
    }
    void setDate(String date,String words){
        this.date=date;dateWords=words;describe();invalidate();
    }
    @SuppressWarnings("deprecation")
    void setAmount(String digits,String words){
        this.digits=digits;amountWords=words;
        ink.setTextSize(48);ink.setTextAlign(Paint.Align.LEFT);
        amount=words.isEmpty()?null:new StaticLayout(words,new TextPaint(ink),1580,Layout.Alignment.ALIGN_NORMAL,1f,0f,false);
        int next=amount==null?0:Math.max(0,amount.getHeight()-95);
        if(extra!=next){extra=next;requestLayout();}
        describe();invalidate();
    }
    private void describe(){
        setContentDescription("نمونه آموزشی چک"+(dateWords.isEmpty()?"":"، تاریخ: "+dateWords)
                +(amountWords.isEmpty()?"":"، مبلغ: "+amountWords));
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int w=MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(w,Math.round(w*(HEIGHT+extra)/(float)WIDTH));
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        canvas.save();float scale=getWidth()/(float)WIDTH;canvas.scale(scale,scale);
        canvas.drawBitmap(artwork,upper,upper,image);
        if(extra>0){
            canvas.drawBitmap(artwork,new Rect(0,SPLIT-1,WIDTH,SPLIT),new Rect(0,SPLIT,WIDTH,SPLIT+extra),image);
        }
        canvas.drawBitmap(artwork,lower,new Rect(0,SPLIT+extra,WIDTH,HEIGHT+extra),image);
        ink.setTextAlign(Paint.Align.CENTER);ink.setTextSize(47);
        for(int i=0;i<date.length();i++) canvas.drawText(date,i,i+1,1204+62f*i,204,ink);
        for(int i=0;i<digits.length();i++) canvas.drawText(digits,i,i+1,1148-75f*(digits.length()-1-i),738+extra,ink);
        ink.setTextAlign(Paint.Align.RIGHT);ink.setTextSize(47);
        canvas.drawText(dateWords,1678,368,ink);
        if(amount!=null){canvas.save();canvas.translate(96,442);amount.draw(canvas);canvas.restore();}
        canvas.restore();
    }
}
