package com.navid.banknote;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Rect;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.View;

/** Live educational check preview, using coordinates in the supplied artwork. */
final class CheckPreview extends View {
    private static final int WIDTH=1792, HEIGHT=1024, SPLIT=515;
    // The two printed guides are at y=432 and y=556 in the source image.
    private static final int LEFT=18, TOP=112, RIGHT=1778, BOTTOM=908, AMOUNT_BASELINE=428;
    private static final int AMOUNT_LINE_STEP=124;
    private final Rect amountGuide=new Rect(175,555,WIDTH,558);
    private static final int LABEL_GAP=24;
    static final String[] FONT_NAMES={"دست‌نویس", "بدخط", "مدثی", "دلبر", "نگاره", "نوژا", "پاییز"};
    private static final String[] FONT_FOLDERS={"", "badkhat2", "madasi", "delbar3", "negare", "nozha2", "paeez2"};
    static String fontId(int index){return FONT_FOLDERS[index];}
    static int fontIndex(String id,int legacyIndex){
        if(id==null){
            int[] legacyMap={0,1,0,2,0,3,4,5,6};
            return legacyIndex>=0&&legacyIndex<legacyMap.length?legacyMap[legacyIndex]:0;
        }
        for(int i=0;i<FONT_FOLDERS.length;i++)if(FONT_FOLDERS[i].equals(id))return i;
        return 0;
    }
    private final Path outline=new Path();
    private final TextPaint amountDigits=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Bitmap artwork;
    private final Paint image=new Paint(Paint.FILTER_BITMAP_FLAG);
    private final TextPaint ink=new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint signaturePen=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private boolean handwritten;
    private float[] fontSizes=MainActivity.CHECK_FONT_SIZES[0];
    private final Paint marks=new Paint(Paint.ANTI_ALIAS_FLAG);
    private String signatureDate="";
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
        pen.setTypeface(android.graphics.Typeface.createFromAsset(host.getAssets(),"check-handwriting.otf"));
        pen.setColor(0xff1d4e91);
        pen.setTextSize(60);
        signaturePen.set(pen);
        amountDigits.setTypeface(android.graphics.Typeface.create(host.font,android.graphics.Typeface.BOLD));
        amountDigits.setColor(0xff101010);
        amountDigits.setTextAlign(Paint.Align.CENTER);
        amountDigits.setTextSize(56);
    }
    void setDate(String date,String words){
        this.date=date;dateWords=words;describe();invalidate();
    }
    void setHandwritten(boolean value){
        if(handwritten==value)return;
        handwritten=value;rebuildAmount();invalidate();
    }
    void setHandwritingFont(int index){
        if(index<0||index>=FONT_FOLDERS.length)index=0;
        fontSizes=MainActivity.CHECK_FONT_SIZES[index];
        pen.setTypeface(index==0?signaturePen.getTypeface():android.graphics.Typeface.createFromAsset(
                getContext().getAssets(),"check-fonts/"+FONT_FOLDERS[index]+"/font.ttf"));
        rebuildAmount();invalidate();
    }
    private void drawSlash(Canvas canvas,float x,float y,int variation){
        marks.setColor(pen.getColor());marks.setStyle(Paint.Style.STROKE);marks.setStrokeWidth(3.4f);
        marks.setStrokeCap(Paint.Cap.ROUND);marks.setStrokeJoin(Paint.Join.ROUND);
        Path slash=new Path();slash.moveTo(x-7+variation%2,y+1-variation%3);
        slash.quadTo(x+(variation%3-1)*2,y-13,x+7+variation%3,y-26-variation%2*4);
        canvas.drawPath(slash,marks);
    }
    private void drawHandwriting(Canvas canvas){
        Paint writing=new Paint(pen);writing.setTextAlign(Paint.Align.CENTER);writing.setTextSize(fontSizes[0]);
        for(int i=0;i<date.length();i++)canvas.drawText(date,i,i+1,1204+62f*i,204+(i%3-1)*2,writing);
        for(int i=2;i<date.length();i+=2)drawSlash(canvas,1204+62f*i-31,207,i/2-1);
        writing.setTextAlign(Paint.Align.RIGHT);writing.setTextSize(fontSizes[1]);
        float dateWidth=writing.measureText(dateWords);
        if(dateWidth>1160)writing.setTextSize(fontSizes[1]*1160/dateWidth);
        canvas.drawText(dateWords,1418-LABEL_GAP,306,writing);
        if(digits.isEmpty())return;
        float first=1148.5f-75f*(digits.length()-1), baseline=739+extra;
        writing.setTextAlign(Paint.Align.CENTER);writing.setTextSize(fontSizes[2]);
        for(int i=0;i<digits.length();i++){
            float x=first+75*i;
            canvas.save();canvas.rotate((i%5-2)*1.9f,x,baseline);
            canvas.drawText(digits,i,i+1,x,baseline+(i%3-1)*3,writing);canvas.restore();
        }
        for(int i=digits.length()-3,j=0;i>0;i-=3,j++){
            drawSlash(canvas,first+75*i-37.5f,baseline+22,j);
        }
    }
    void setSignatureDate(String value){signatureDate=value;describe();invalidate();}
    void setAmount(String digits,String words){
        this.digits=digits;amountWords=words;
        rebuildAmount();describe();invalidate();
    }
    @SuppressWarnings("deprecation")
    private void rebuildAmount(){
        TextPaint wordsPaint=new TextPaint(handwritten?pen:ink);
        wordsPaint.setTextSize(handwritten?fontSizes[3]:48);
        wordsPaint.setTextAlign(Paint.Align.LEFT);
        amount=amountWords.isEmpty()?null:new StaticLayout(amountWords,wordsPaint,1340-LABEL_GAP,Layout.Alignment.ALIGN_NORMAL,1f,0f,false);
        int next=amount==null?0:Math.max(0,amount.getLineCount()-2)*AMOUNT_LINE_STEP;
        if(extra!=next){extra=next;requestLayout();}
    }
    private void describe(){
        setContentDescription("نمونه آموزشی چک"+(dateWords.isEmpty()?"":"، تاریخ: "+dateWords)
                +(amountWords.isEmpty()?"":"، مبلغ: "+amountWords)
                +(signatureDate.isEmpty()?"":"، تاریخ زیر امضا: "+signatureDate));
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int w=MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(w,Math.round(w*(BOTTOM-TOP+extra)/(float)(RIGHT-LEFT)));
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        canvas.save();float scale=getWidth()/(float)(RIGHT-LEFT);canvas.scale(scale,scale);canvas.translate(-LEFT,-TOP);
        drawCheck(canvas);
        canvas.restore();
    }
    void drawFullscreen(Canvas canvas,int width,int height){
        float w=RIGHT-LEFT,h=BOTTOM-TOP+extra;
        boolean rotate=height>width;
        float scale=rotate?Math.min(height/w,width/h):Math.min(width/w,height/h);
        canvas.save();canvas.translate(width/2f,height/2f);
        if(rotate)canvas.rotate(90f);
        canvas.scale(scale,scale);canvas.translate(-LEFT-w/2f,-TOP-h/2f);
        drawCheck(canvas);canvas.restore();
    }
    private void drawCheck(Canvas canvas){
        canvas.save();
        outline.reset();outline.addRoundRect(new RectF(LEFT,TOP,RIGHT,BOTTOM+extra),51,51,Path.Direction.CW);
        canvas.clipPath(outline);
        canvas.drawBitmap(artwork,upper,upper,image);
        if(extra>0){
            canvas.drawBitmap(artwork,new Rect(0,SPLIT-1,WIDTH,SPLIT),new Rect(0,SPLIT,WIDTH,SPLIT+extra),image);
            for(int offset=0;offset<extra;offset+=AMOUNT_LINE_STEP){
                canvas.drawBitmap(artwork,amountGuide,new Rect(175,555+offset,WIDTH,558+offset),image);
            }
        }
        canvas.drawBitmap(artwork,lower,new Rect(0,SPLIT+extra,WIDTH,HEIGHT+extra),image);
        canvas.save();canvas.rotate(-6f,1438,748);
        Paint underSignature=new Paint(handwritten?pen:signaturePen);
        underSignature.setTextSize(fontSizes[4]);
        float dateX=1438-underSignature.measureText(signatureDate)/2f;
        for(int i=0;i<signatureDate.length();i++){
            String digit=signatureDate.substring(i,i+1);
            canvas.drawText(digit,dateX,754+extra,underSignature);
            dateX+=underSignature.measureText(digit);
        }
        canvas.restore();
        if(handwritten)drawHandwriting(canvas);
        else{
        ink.setTextAlign(Paint.Align.CENTER);ink.setTextSize(47);
        for(int i=0;i<date.length();i++) canvas.drawText(date,i,i+1,1204+62f*i,204,ink);
        for(int i=0;i<digits.length();i++) canvas.drawText(digits,i,i+1,1148.5f-75f*(digits.length()-1-i),739+extra,amountDigits);
        ink.setTextAlign(Paint.Align.RIGHT);ink.setTextSize(43);
        canvas.drawText(dateWords,1418-LABEL_GAP,306,ink);
        }
        if(amount!=null){
            for(int line=0;line<amount.getLineCount();line++){
                canvas.save();
                // Keep Android's RTL shaping and wrapping, but use the artwork's baselines.
                canvas.translate(96,AMOUNT_BASELINE+line*AMOUNT_LINE_STEP-amount.getLineBaseline(line));
                canvas.clipRect(LEFT-96,amount.getLineTop(line),RIGHT-96,amount.getLineBottom(line));
                amount.draw(canvas);
                canvas.restore();
            }
        }
        canvas.restore();
    }
}
