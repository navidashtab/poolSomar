package com.navid.banknote;

import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.math.BigInteger;
import java.text.*;
import java.util.*;
import java.util.regex.*;
import org.json.*;
import static com.navid.banknote.MainActivity.*;

final class NativeTools {
    final MainActivity a;
    Dialog active;
    android.app.Dialog sheet;
    final Handler handler=new Handler(Looper.getMainLooper());
    final List<String> currencies=new ArrayList<>();
    static final String[] TOOLS={"مبدل اعداد","چک‌یار","اختلاف ساعت","تنظیمات واحد پولی"};
    static final String[] MONTHS="فروردین اردیبهشت خرداد تیر مرداد شهریور مهر آبان آذر دی بهمن اسفند".split(" ");
    static final String[] SMALL="صفر یک دو سه چهار پنج شش هفت هشت نه ده یازده دوازده سیزده چهارده پانزده شانزده هفده هجده نوزده".split(" ");
    static final String[] TENS={"","","بیست","سی","چهل","پنجاه","شصت","هفتاد","هشتاد","نود"};
    static final String[] HUNDREDS={"","صد","دویست","سیصد","چهارصد","پانصد","ششصد","هفتصد","هشتصد","نهصد"};
    static final String[] SCALE={"","هزار","میلیون","میلیارد","تریلیون","کوادریلیون","کوینتیلیون"};
    static final String[] FRACTION={"","دهم","صدم","هزارم","ده‌هزارم","صدهزارم","میلیونیم"};
    static final TimeZone UTC=TimeZone.getTimeZone("UTC");
    static final long DAY=86400000L;
    NativeTools(MainActivity a){this.a=a;
        Collections.addAll(currencies,"IRT","IRR","USD","EUR","GBP","TRY","IQD","KWD","AED","SAR");
        Set<String> more=new HashSet<>(a.units);more.add(a.wordUnit);
        for(Currency c:Currency.getAvailableCurrencies())more.add(c.getCurrencyCode());
        List<String> ordered=new ArrayList<>(more);final Collator fa=Collator.getInstance(FA);
        Collections.sort(ordered,(x,y)->fa.compare(name(x),name(y)));
        for(String code:ordered)if(!currencies.contains(code))currencies.add(code);
    }
    void close(){if(active!=null){active.dismiss();active=null;}if(sheet!=null){sheet.dismiss();sheet=null;}}
    void menu(){
        close();
        android.app.Dialog popup=new android.app.Dialog(a);
        sheet=popup;
        popup.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout box=a.column();
        android.graphics.drawable.GradientDrawable shape=a.bg(a.surface,0);
        float r=a.dp(30);shape.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});
        box.setBackground(shape);box.setPadding(a.dp(18),a.dp(9),a.dp(18),a.dp(16));
        LinearLayout heading=a.row();TextView title=a.text("ابزارهای پولشمار و چکیار",20);title.setTypeface(a.font,android.graphics.Typeface.BOLD);
        a.weighted(heading,title,1);heading.addView(a.iconButton(0xf505,"راهنما",()->{
            popup.dismiss();
            active=a.dialog().setTitle("راهنما و درباره")
                .setMessage("هر بسته ۱۰۰ برگ است. برای تغییر مبلغ هر ردیف، ویرایش مبالغ را بزنید.\n\nنوشته‌شده توسط نوید آشتاب")
                .setNegativeButton("بازگشت به ابزارها",(d,w)->menu()).show();
        }));a.spaced(box,heading,0);
        int[] glyphs={0xf67f,0xf360,0xf3ef,0xf56b};
        String[] labels={"مبدل اعداد","چک‌یار","اختلاف ساعت","واحد پولی"};
        ScrollView list=new ScrollView(a){
            @Override protected void onMeasure(int w,int h){
                int cap=a.dp(Math.max(100,a.getResources().getConfiguration().screenHeightDp-145));
                if(View.MeasureSpec.getMode(h)!=View.MeasureSpec.UNSPECIFIED)cap=Math.min(cap,View.MeasureSpec.getSize(h));
                super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(cap,View.MeasureSpec.AT_MOST));
            }
        };list.setVerticalScrollBarEnabled(false);LinearLayout cards=a.column();list.addView(cards);a.spaced(box,list,2);
        int[] tileColors=a.dark?new int[]{0xff303c75,0xff54283b,0xff50401f,0xff413267}:new int[]{0xffdce5ff,0xffffdae4,0xffffe6ad,0xffeaddff};
        int[] iconColors=a.dark?new int[]{0xffc9d4ff,0xffffcbda,0xffffe5a1,0xffe5d5ff}:new int[]{0xff2d439d,0xff7a2443,0xff634300,0xff58358d};
        List<View> tiles=new ArrayList<>();LinearLayout strip=null;
        for(int i=0;i<TOOLS.length;i++){
            final int index=i;
            if(i%3==0){strip=a.row();strip.setGravity(android.view.Gravity.TOP);a.spaced(cards,strip,10);}
            LinearLayout card=a.column();card.setGravity(android.view.Gravity.TOP|android.view.Gravity.CENTER_HORIZONTAL);card.setMinimumHeight(a.dp(104));card.setPadding(a.dp(2),a.dp(6),a.dp(2),a.dp(4));
            card.setBackground(a.pressable(android.graphics.Color.TRANSPARENT,22,false));
            TextView icon=a.text("",25);a.iconLabel(icon,glyphs[i],"");icon.setGravity(android.view.Gravity.CENTER);icon.setTextColor(iconColors[i]);icon.setBackground(a.bg(tileColors[i],40));
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);card.addView(icon,new LinearLayout.LayoutParams(a.dp(60),a.dp(60)));
            TextView name=a.text(labels[i],13);name.setGravity(android.view.Gravity.CENTER);card.addView(name,new LinearLayout.LayoutParams(-1,-2));
            card.setFocusable(true);card.setContentDescription(TOOLS[i]);
            card.setOnClickListener(v->{popup.dismiss();switch(index){case 0:converter();break;case 1:check();break;case 2:world();break;case 3:settings();break;}});
            a.motion(card);a.weighted(strip,card,1);tiles.add(card);
        }
        for(int i=TOOLS.length%3;i>0&&i<3;i++)a.weighted(strip,new View(a),1);
        popup.setContentView(box);popup.setCanceledOnTouchOutside(true);
        android.view.Window w=popup.getWindow();
        w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        w.setGravity(android.view.Gravity.BOTTOM);w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.4f);w.setWindowAnimations(0);
        popup.setOnDismissListener(d->{if(sheet==popup)sheet=null;});
        popup.show();w.setLayout(-1,-2);
        if(a.animationsOn()){
            box.setTranslationY(a.dp(64));box.setAlpha(0f);
            box.animate().translationY(0f).alpha(1f).setDuration(300).setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f)).start();
            for(int i=0;i<tiles.size();i++){
                View card=tiles.get(i);card.setAlpha(0f);card.setTranslationY(a.dp(18));
                card.animate().alpha(1f).translationY(0f).setStartDelay(35L*i).setDuration(240).start();
            }
        }
    }
    LinearLayout body(){LinearLayout l=a.column();l.setBackgroundColor(a.surface);l.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));l.setFocusableInTouchMode(true);return l;}
    Dialog show(String title,LinearLayout b,View... actions){
        active=a.dialog().setTitle(title).setHeaderActions(actions).setView(b).setNegativeButton("بازگشت به ابزارها",(d,w)->menu()).show();
        return active;
    }
    TextView output(LinearLayout l){TextView t=a.selectableText("",16);t.setPadding(0,a.dp(4),0,a.dp(4));l.addView(t);return t;}
    Spinner spinner(LinearLayout l, String label, List<String> values,int index){return picker(l,label,values,index,null);}
    Spinner picker(LinearLayout l,String label,List<String> values,int index,List<String> countryCodes){
        TextView caption=a.text(label,14);if(!label.isEmpty())l.addView(caption);
        Spinner s=new Spinner(l.getContext(),Spinner.MODE_DIALOG){
            @Override public void setVisibility(int visibility){super.setVisibility(visibility);caption.setVisibility(visibility);}
            @Override public boolean performClick(){
                if(getCount()==0)return true;
                List<Integer> matches=new ArrayList<>();for(int i=0;i<getCount();i++)matches.add(i);
                ListView choices=new ListView(a);choices.setDividerHeight(0);BaseAdapter adapter=new BaseAdapter(){
                    @Override public int getCount(){return matches.size();}
                    @Override public Integer getItem(int p){return matches.get(p);}
                    @Override public long getItemId(int p){return getItem(p);}
                    @Override public View getView(int p,View reused,android.view.ViewGroup parent){
                        int index=getItem(p);TextView item=a.text(String.valueOf(choiceAt(index)),15);if(countryCodes!=null)item.setText(countryLabel(countryCodes.get(index)));item.setMinHeight(a.dp(48));item.setPadding(a.dp(12),0,a.dp(12),0);
                        if(index==currentChoice())item.setBackground(a.bg(a.panel,16));return item;
                    }
                };choices.setAdapter(adapter);
                int count=Math.min(6,getCount());LinearLayout options=a.column();
                TextView empty=a.text("کشوری پیدا نشد.",15);empty.setGravity(android.view.Gravity.CENTER);empty.setVisibility(View.GONE);
                if(countryCodes!=null){
                    LinearLayout search=a.row();TextView icon=a.text("",18);a.iconLabel(icon,0xf52a,"");icon.setPadding(a.dp(8),0,a.dp(8),0);search.addView(icon);
                    EditText query=a.field("جست‌وجوی کشور","",0,false,false);query.setHint("نام کشور یا کد آن");a.weighted(search,query,1);options.addView(search,new LinearLayout.LayoutParams(-1,a.dp(48)));
                    watch(query,raw->{String q=searchKey(raw);matches.clear();for(int i=0;i<countryCodes.size();i++){
                        String code=countryCodes.get(i);if(searchKey(region(code)).contains(q)||searchKey(new Locale("",code).getDisplayCountry(Locale.ENGLISH)).contains(q)||searchKey(code).contains(q))matches.add(i);
                    }adapter.notifyDataSetChanged();empty.setVisibility(matches.isEmpty()?View.VISIBLE:View.GONE);choices.setVisibility(matches.isEmpty()?View.GONE:View.VISIBLE);if(!matches.isEmpty())choices.setSelection(0);});
                }
                BankDialog chrome=a.dialog().setTitle(countryCodes!=null?"انتخاب کشور":label.isEmpty()?"انتخاب گزینه":label);
                if(countryCodes!=null){
                    FrameLayout results=new FrameLayout(a);results.setClipChildren(true);results.setClipToPadding(true);choices.setClipToPadding(true);
                    results.addView(choices,new FrameLayout.LayoutParams(-1,-1));results.addView(empty,new FrameLayout.LayoutParams(-1,-1));
                    LinearLayout.LayoutParams listArea=new LinearLayout.LayoutParams(-1,0,1);listArea.topMargin=a.dp(10);options.addView(results,listArea);
                    chrome.setFixedBody(options).setNegativeButton("انصراف",null);
                }else{options.addView(choices,new LinearLayout.LayoutParams(-1,a.dp(count*48)));chrome.setView(options);}
                Dialog picker=chrome.show();
                choices.setSelection(Math.max(0,getSelectedItemPosition()));choices.setOnItemClickListener((p,v,i,id)->{
                    if(countryCodes!=null)((android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(options.getWindowToken(),0);
                    setSelection(matches.get(i));picker.dismiss();
                });return true;
            }
            private int sCount(){return getCount();}
            private Object choiceAt(int p){return getItemAtPosition(p);}
            private int currentChoice(){return getSelectedItemPosition();}
        };s.setBackground(a.pressable(a.panel,16,true));s.setContentDescription(label);items(s,values,index,countryCodes);l.addView(s,new LinearLayout.LayoutParams(-1,a.dp(46)));return s;
    }
    void items(Spinner s,List<String> values,int index){items(s,values,index,null);}
    void items(Spinner s,List<String> values,int index,List<String> countryCodes){
        ArrayAdapter<String> ad=new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,values){
            @Override public View getView(int p,View v,android.view.ViewGroup parent){
                LinearLayout row=a.row();TextView t=a.text(getItem(p),15);
                if(countryCodes==null)a.weighted(row,t,1);
                else{
                    TextView emblem=a.text(flag(countryCodes.get(p)),20);emblem.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    row.addView(emblem);t.setText(region(countryCodes.get(p)));t.setSingleLine(true);t.setEllipsize(android.text.TextUtils.TruncateAt.END);a.weighted(row,t,1);
                }
                TextView arrow=a.text("",14);a.iconLabel(arrow,0xf282,"");arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);row.addView(arrow);row.setPadding(a.dp(8),0,a.dp(10),0);return row;
            }
        };
        s.setAdapter(ad);if(index>=0&&index<values.size())s.setSelection(index);
    }
    void listen(Spinner s,Runnable r){s.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
        public void onItemSelected(AdapterView<?> p,View v,int pos,long id){r.run();} public void onNothingSelected(AdapterView<?> p){}
    });}
    Spinner currency(LinearLayout l,String label,String code,boolean optional){
        List<String> labels=new ArrayList<>();if(optional)labels.add("بدون واحد سوم");
        for(String c:currencies)labels.add(name(c)+(c.equals("IRT")||name(c).equals(c)?"":" — "+c));
        return spinner(l,label,labels,Math.max(0,currencies.indexOf(code)+(optional?1:0)));
    }
    String selected(Spinner s,boolean optional){int i=s.getSelectedItemPosition()-(optional?1:0);return i<0?"":currencies.get(i);}
    void buttons(LinearLayout l,Button... buttons){LinearLayout r=a.row();for(Button b:buttons){
        b.setSingleLine(true);b.setEllipsize(android.text.TextUtils.TruncateAt.END);b.setPadding(a.dp(6),0,a.dp(6),0);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,a.dp(48),1);p.setMargins(a.dp(3),0,a.dp(3),0);r.addView(b,p);
    }l.addView(r);}
    interface ToggleChange{void accept(boolean second);}
    void unitToggle(LinearLayout parent,String label,String first,String second,boolean initial,ToggleChange change){
        parent.addView(a.text(label,13));parent.addView(unitRow(label,first,second,initial,change),new LinearLayout.LayoutParams(-1,a.dp(48)));
    }
    LinearLayout unitRow(String label,String first,String second,boolean initial,ToggleChange change){
        return unitRow(label,first,second,initial,false,change);
    }
    LinearLayout unitRow(String label,String first,String second,boolean initial,boolean statusColors,ToggleChange change){
        LinearLayout row=a.row();row.setBackground(a.bg(a.panel,14));row.setPadding(a.dp(10),0,a.dp(10),0);
        TextView left=a.text(first,14),right=a.text(second,14);left.setGravity(android.view.Gravity.CENTER);right.setGravity(android.view.Gravity.CENTER);
        Switch toggle=new Switch(a);toggle.setShowText(false);toggle.setChecked(initial);
        int[][] states={{android.R.attr.state_checked},{}};
        toggle.setThumbTintList(new android.content.res.ColorStateList(states,new int[]{a.accent,a.ink}));
        toggle.setTrackTintList(new android.content.res.ColorStateList(states,new int[]{a.accent,a.border()}));
        if(statusColors){
            toggle.setThumbTintList(android.content.res.ColorStateList.valueOf(a.dark?0xffc6cede:0xff65728a));
            toggle.setTrackTintList(android.content.res.ColorStateList.valueOf(a.dark?0xff647187:0xffa5afc2));
        }
        Runnable mark=()->{boolean on=toggle.isChecked();left.setTypeface(a.font,on?0:1);right.setTypeface(a.font,on?1:0);
            if(statusColors){int green=a.dark?0xff75de9b:0xff176735,red=a.dark?0xffff9292:0xffac2632;left.setTextColor(on?red:green);right.setTextColor(on?green:red);}
            toggle.setContentDescription(label+": "+(on?second:first));};
        toggle.setOnCheckedChangeListener((v,on)->{mark.run();change.accept(on);});mark.run();
        left.setOnClickListener(v->toggle.setChecked(false));right.setOnClickListener(v->toggle.setChecked(true));
        row.addView(left,new LinearLayout.LayoutParams(0,-1,1));row.addView(toggle,new LinearLayout.LayoutParams(-2,-1));row.addView(right,new LinearLayout.LayoutParams(0,-1,1));
        return row;
    }
    LinearLayout section(LinearLayout parent){LinearLayout box=a.column();box.setBackground(a.outlined(a.surface,16,a.border(),1));box.setPadding(a.dp(10),a.dp(8),a.dp(10),a.dp(10));a.spaced(parent,box,8);return box;}
    void title(LinearLayout box,String label){TextView t=a.text(label,15);t.setTypeface(a.font,android.graphics.Typeface.BOLD);a.spaced(box,t,4); }
    Button action(int glyph,String label,Runnable click){Button b=a.button(label,click);a.iconLabel(b,glyph,label);b.setContentDescription(label);return b;}
    static String persianDigits(CharSequence text){return local(latin(text.toString()).replaceAll("[^0-9]",""));}
    void converter(){
        LinearLayout body=body(),digits=a.column(),amount=a.column(),tabs=a.row();
        body.setPadding(a.dp(14),a.dp(8),a.dp(14),a.dp(14));
        tabs.setBackground(a.bg(a.dark?0xff24243b:0xffececf8,20));tabs.setPadding(a.dp(4),a.dp(4),a.dp(4),a.dp(4));
        TextView digitsTab=converterTab(tabs,"فارسی به انگلیسی"),amountTab=converterTab(tabs,"مبلغ به حروف");
        ToggleChange select=showAmount->{
            if(digitsTab.isSelected()||amountTab.isSelected()){
                android.view.inputmethod.InputMethodManager ime=(android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if(ime!=null)ime.hideSoftInputFromWindow(body.getWindowToken(),0);
                body.requestFocus();
            }
            digits.setVisibility(showAmount?View.GONE:View.VISIBLE);amount.setVisibility(showAmount?View.VISIBLE:View.GONE);
            markConverterTab(digitsTab,!showAmount);markConverterTab(amountTab,showAmount);
        };
        digitsTab.setOnClickListener(v->{if(!v.isSelected())select.accept(false);});
        amountTab.setOnClickListener(v->{if(!v.isSelected())select.accept(true);});
        a.spaced(body,tabs,0);numbers(digits);money(amount);
        a.spaced(body,digits,12);a.spaced(body,amount,12);select.accept(false);
        active=a.dialog().setTitle(TOOLS[0]).compactHeaderOnly().setHeaderActions(headerBack()).setView(body).show();
    }
    TextView converterTab(LinearLayout tabs,String label){
        Button tab=new Button(a);tab.setText(label);tab.setAllCaps(false);tab.setTypeface(a.font,android.graphics.Typeface.BOLD);
        tab.setTextSize(13);tab.setGravity(android.view.Gravity.CENTER);tab.setPadding(a.dp(4),0,a.dp(4),0);
        tabs.addView(tab,new LinearLayout.LayoutParams(0,a.dp(48),1));return tab;
    }
    void markConverterTab(TextView tab,boolean selected){
        tab.setSelected(selected);tab.setTextColor(selected?0xffffffff:a.ink);
        tab.setBackground(a.pressable(selected?(a.dark?0xff5643a8:0xff5141a3):0x00000000,16,false));
    }
    void converterInput(LinearLayout parent,EditText input,String label,String hint,View unit,Button... tools){
        LinearLayout card=a.column();card.setBackground(a.outlined(a.surface,20,a.border(),1));
        card.setPadding(a.dp(13),a.dp(6),a.dp(13),a.dp(12));a.spaced(parent,card,0);
        converterCaption(card,label,a.ink,tools);
        LinearLayout field=a.row();field.setBackground(a.bg(a.dark?0xff25243a:0xfff1f0fb,13));
        input.setHint(hint);input.setTextSize(21);input.setMinHeight(a.dp(52));input.setPadding(a.dp(12),0,a.dp(12),0);input.setBackground(null);
        field.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        if(unit!=null){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(a.dp(68),a.dp(38));p.setMarginEnd(a.dp(6));field.addView(unit,p);}
        a.spaced(card,field,3);
    }
    void converterCaption(LinearLayout parent,String label,int color,Button... tools){
        LinearLayout line=a.row();TextView caption=a.text(label,13);caption.setTextColor(color);
        caption.setTypeface(a.font,android.graphics.Typeface.BOLD);line.addView(caption,new LinearLayout.LayoutParams(0,-2,1));
        for(Button tool:tools)line.addView(tool,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));
        a.spaced(parent,line,0);
    }
    Button converterIcon(int glyph,String label,boolean onGradient,Runnable click){
        Button icon=a.iconButton(glyph,label,click);icon.setMinWidth(0);icon.setMinimumWidth(0);icon.setPadding(0,0,0,0);
        icon.setBackground(a.pressable(onGradient?0x26ffffff:(a.dark?0xff25243a:0xffececf8),15,false));
        icon.setTextColor(onGradient?0xffeeeeff:a.ink);return icon;
    }
    TextView converterResult(LinearLayout parent,boolean numeric,Button... tools){
        LinearLayout card=a.column();card.setPadding(a.dp(15),a.dp(13),a.dp(15),a.dp(15));
        android.graphics.drawable.GradientDrawable gradient=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TR_BL,new int[]{0xff392775,0xff172642});
        gradient.setCornerRadius(a.dp(22));card.setBackground(gradient);a.spaced(parent,card,10);
        converterCaption(card,numeric?"خروجی انگلیسی":"مبلغ به حروف",0xffe1d7ff,tools);
        TextView result=a.selectableText("",numeric?26:18);result.setTextColor(0xffffffff);result.setHintTextColor(0xffd1c9e7);
        result.setHint(numeric?"منتظر ورود عدد":"منتظر ورود مبلغ");result.setMinHeight(a.dp(45));
        result.setGravity(android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.RIGHT);
        result.setTextDirection(numeric?View.TEXT_DIRECTION_LTR:View.TEXT_DIRECTION_RTL);
        if(numeric)result.setTypeface(android.graphics.Typeface.MONOSPACE,android.graphics.Typeface.BOLD);
        else result.setLineSpacing(a.dp(4),1f);
        a.spaced(card,result,5);return result;
    }
    void converterActionState(Button button,boolean enabled){button.setEnabled(enabled);button.setAlpha(enabled?1f:.55f);}
    void numbers(LinearLayout b){EditText in=a.field("اعداد فارسی","",0,false,false);
        in.setHint("اعداد فارسی");in.setRawInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        in.setFilters(new android.text.InputFilter[]{(source,start,end,dest,dstart,dend)->{
            CharSequence part=source.subSequence(start,end);String digits=persianDigits(part);return digits.contentEquals(part)?null:digits;
        }});
        Button clear=converterIcon(0xf78b,"پاک کردن عدد فارسی",false,()->in.setText(""));
        Button copy=converterIcon(0xf759,"کپی خروجی انگلیسی",true,()->{});
        converterInput(b,in,"عدد فارسی","مثلاً ۱۲۳۴۵۶",null,clear);TextView out=converterResult(b,true,copy);
        copy.setOnClickListener(v->a.copy(out.getText().toString()));
        converterActionState(copy,false);converterActionState(clear,false);
        watch(in,s->{out.setText(latin(s));converterActionState(copy,!s.isEmpty());converterActionState(clear,!s.isEmpty());});
    }
    static void append(StringBuilder b,String s){if(s.isEmpty())return;if(b.length()!=0)b.append(" و ");b.append(s);}
    static String words(String s){StringBuilder result=new StringBuilder();List<String> parts=new ArrayList<>();
        for(int end=s.length(),k=0;end>0;end-=3,k++){
            int n=Integer.parseInt(s.substring(Math.max(0,end-3),end));if(n==0)continue;
            StringBuilder bit=new StringBuilder();if(n!=1||k!=1){append(bit,HUNDREDS[n/100]);int q=n%100;if(q>=20){append(bit,TENS[q/10]);q%=10;}if(q>0)append(bit,SMALL[q]);}
            if(k>0){if(bit.length()>0)bit.append(' ');bit.append(SCALE[k]);}parts.add(bit.toString());
        }
        for(int i=parts.size()-1;i>=0;i--)append(result,parts.get(i));return result.length()==0?SMALL[0]:result.toString();
    }
    static String cleanInput(String raw){return latin(raw).trim().replace('٫','.').replace('−','-');}
    static String moneyWords(String raw,String unit){
        Matcher m=Pattern.compile("^([+-]?)([0-9]{1,21}|[0-9]{1,3}(?:[,٬][0-9]{3})+)?(?:\\.([0-9]{0,6}))?$").matcher(cleanInput(raw));
        if(!m.matches())return "";String whole=m.group(2)==null?"":m.group(2).replaceAll("[,٬]","");String frac=m.group(3)==null?"":m.group(3);
        if(whole.length()>21||(whole.isEmpty()&&frac.isEmpty()))return "";
        frac=frac.replaceAll("0+$","");return (m.group(1).equals("-")&&(whole.matches(".*[1-9].*")||!frac.isEmpty())?"منفی ":"")+words(whole)+(frac.isEmpty()?"":" و "+words(frac)+" "+FRACTION[frac.length()])+" "+name(unit);
    }
    void money(LinearLayout b){List<String> units=new ArrayList<>(a.units);String[] code={a.wordUnit};
        EditText in=a.amountField("مبلغ",6,true);
        Button clear=converterIcon(0xf78b,"پاک کردن مبلغ ورودی",false,()->in.setText(""));
        Button copy=converterIcon(0xf759,"کپی مبلغ به حروف",true,()->{});
        if(units.size()==2&&!units.contains(code[0]))code[0]=units.get(0);
        Button unit=units.size()==2?a.button(name(code[0]),()->{}):null;
        if(unit!=null){
            unit.setMinWidth(0);unit.setMinimumWidth(0);unit.setPadding(a.dp(9),0,a.dp(9),0);
            unit.setBackground(a.pressable(a.dark?0xff304969:0xffd5e8ff,10,false));unit.setTextColor(a.dark?0xffdfedff:0xff244b78);
            unit.setSingleLine(true);unit.setEllipsize(android.text.TextUtils.TruncateAt.END);
        }
        converterInput(b,in,"مبلغ ورودی","مثلاً ۱۲۵٬۰۰۰",unit,clear);
        Spinner currency=unit==null?currency(b,"واحد پول",code[0],false):null;
        TextView out=converterResult(b,false,copy);
        copy.setOnClickListener(v->a.copy(out.getText().toString()));
        Runnable refresh=()->{String raw=in.getText().toString(),s=moneyWords(raw,code[0]);out.setText(s);converterActionState(copy,!s.isEmpty());converterActionState(clear,!raw.isEmpty());in.setError(s.isEmpty()&&!raw.isEmpty()?"حداکثر ۲۱ رقم صحیح و ۶ رقم اعشار":null);};
        if(unit!=null){
            Runnable mark=()->{
                String next=units.get(code[0].equals(units.get(0))?1:0);
                unit.setText(name(code[0]));unit.setContentDescription("واحد مبلغ: "+name(code[0])+"؛ تغییر به "+name(next));
                in.setContentDescription("مبلغ ورودی به "+name(code[0]));
            };mark.run();
            unit.setOnClickListener(v->{code[0]=units.get(code[0].equals(units.get(0))?1:0);a.wordUnit=code[0];a.save();mark.run();refresh.run();});
        }else{
            listen(currency,()->{code[0]=selected(currency,false);a.wordUnit=code[0];a.save();refresh.run();});
        }
        watch(in,s->refresh.run());refresh.run();
    }
    void settings(){LinearLayout b=body();boolean iran=a.units.equals(Arrays.asList("IRT","IRR"));
        Spinner mode=spinner(b,"چیدمان واحدهای شمارش",Arrays.asList("ایران — تومان و ریال","تک‌واحدی","دلخواه — دو یا سه واحد"),iran?0:a.units.size()==1?1:2);
        LinearLayout first=a.column(),other=a.column();b.addView(first);b.addView(other);
        Spinner s1=currency(first,"واحد اول",a.units.get(0),false),s2=currency(other,"واحد دوم",a.units.size()>1?a.units.get(1):"EUR",false),s3=currency(other,"واحد سوم",a.units.size()>2?a.units.get(2):"",true);
        Runnable visibility=()->{int i=mode.getSelectedItemPosition();first.setVisibility(i==0?View.GONE:View.VISIBLE);other.setVisibility(i==2?View.VISIBLE:View.GONE);};listen(mode,visibility);visibility.run();
        b.addView(a.text("تومان و ریال شمارش مشترک دارند. ارزهای دیگر جداگانه‌اند و به هم تبدیل نمی‌شوند.",14));
        b.addView(a.button("ذخیره واحدهای شمارش",()->{List<String> next=new ArrayList<>();int i=mode.getSelectedItemPosition();
            if(i==0)Collections.addAll(next,"IRT","IRR");else {next.add(selected(s1,false));if(i==2){next.add(selected(s2,false));String c=selected(s3,true);if(!c.isEmpty())next.add(c);}}
            if(new HashSet<>(next).size()!=next.size()){a.toast("واحد تکراری انتخاب نکنید.");return;}
            a.units.clear();a.units.addAll(next);a.select(next.contains(a.unit)?a.unit:next.get(0));a.toast("واحدهای شمارش ذخیره شدند");
        }));Spinner pref=currency(b,"واحد پیش‌فرض مبلغ به حروف",a.wordUnit,false);listen(pref,()->{a.wordUnit=selected(pref,false);a.save();});show(TOOLS[3],b);
    }
    static long gregorian(int y,int m,int d){Calendar c=new GregorianCalendar(UTC,Locale.US);c.clear();c.set(y,m-1,d);return c.getTimeInMillis()/DAY;}
    static long today(){Calendar c=Calendar.getInstance();return gregorian(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));}
    // March start of the civil Jalali year; leap cycle breaks are in Jalali years.
    static long newYear(int y){int[] breaks={-61,9,38,199,426,686,756,818,1111,1181,1210,1635,2060,2097,2192,2262,2324,2394,2456,3178};
        int gy=y+621,jp=breaks[0],jump=0,leapJ=-14;
        for(int i=1;i<breaks.length;i++){int jm=breaks[i];jump=jm-jp;if(y<jm)break;leapJ+=(jump/33)*8+(jump%33)/4;jp=jm;}
        int n=y-jp;leapJ+=(n/33)*8+((n%33)+3)/4;if(jump%33==4&&jump-n==4)leapJ++;
        int leapG=gy/4-((gy/100+1)*3)/4-150;return gregorian(gy,3,20+leapJ-leapG);
    }
    static long jalali(int y,int m,int d){return newYear(y)+(m<=7?(m-1)*31:186+(m-7)*30)+d-1;}
    static int[] parts(long date){Calendar c=new GregorianCalendar(UTC);c.setTimeInMillis(date*DAY);int y=c.get(Calendar.YEAR)-621;if(date<newYear(y))y--;
        int offset=(int)(date-newYear(y));return offset<186?new int[]{y,offset/31+1,offset%31+1}:new int[]{y,(offset-186)/30+7,(offset-186)%30+1};}
    static List<String> range(int start,int end){List<String> l=new ArrayList<>();for(int i=start;i<=end;i++)l.add(local(Integer.toString(i)));return l;}
    void datePicker(long initial,DateChange callback){
        LinearLayout b=body();int[] t=parts(initial);int start=Math.max(1,t[0]-120),end=Math.min(3176,t[0]+120);
        Spinner y=spinner(b,"سال",range(start,end),t[0]-start),m=spinner(b,"ماه",Arrays.asList(MONTHS),t[1]-1),d=spinner(b,"روز",range(1,31),t[2]-1);
        Runnable days=()->{int yy=start+y.getSelectedItemPosition(),mm=m.getSelectedItemPosition()+1;int max=mm<=6?31:mm<12?30:(int)(newYear(yy+1)-jalali(yy,12,1));
            if(d.getCount()!=max)items(d,range(1,max),Math.min(max-1,Math.max(0,d.getSelectedItemPosition())));};
        listen(y,days);listen(m,days);days.run();
        Dialog[] picker={null};
        Button now=action(0xf1e2,"امروز",()->{picker[0].dismiss();callback.set(today());});
        picker[0]=a.dialog().setTitle("انتخاب تاریخ شمسی").setHeaderActions(now).setView(b).setNegativeButton("انصراف",null).setPositiveButton("تأیید تاریخ",(dialog,w)->callback.set(jalali(start+y.getSelectedItemPosition(),m.getSelectedItemPosition()+1,d.getSelectedItemPosition()+1))).show();
    }
    interface DateChange{void set(long date);}
    static BigInteger checkRials(String raw,boolean toman){
        Matcher m=Pattern.compile("^([0-9]{1,20}|[0-9]{1,3}(?:[,٬][0-9]{3})+)(?:\\.([0-9]?))?$").matcher(cleanInput(raw));
        if(!m.matches()||(!toman&&m.group(2)!=null))return null;
        String whole=m.group(1).replaceAll("[,٬]","");
        if(whole.length()>20)return null;
        String frac=m.group(2)==null||m.group(2).isEmpty()?"0":m.group(2);
        return number(toman?whole+frac:whole);
    }
    static String checkMoney(BigInteger rial){
        BigInteger[] parts=rial.divideAndRemainder(BigInteger.TEN);
        String toman=words(parts[0].toString());int tenths=parts[1].intValue();
        if(tenths!=0)toman=(parts[0].signum()==0?"":toman+" و ")+SMALL[tenths]+" دهم";
        return words(rial.toString())+" ریال معادل "+toman+" تومان";
    }
    static String signatureDate(int[] p){
        return local(String.format(Locale.US,"%04d/%02d/%02d",p[0],p[1],p[2]));
    }
    static long afterMonths(int[] start,int months){
        int month=start[1]-1+months,y=start[0]+month/12,m=month%12+1;
        long first=jalali(y,m,1),next=m==12?newYear(y+1):jalali(y,m+1,1);
        return first+Math.min(start[2],next-first)-1;
    }
    static String maturity(long now,long due){
        if(now==due)return "امروز سررسید چک است";
        boolean past=due<now;
        int[] start=parts(Math.min(now,due)),end=parts(Math.max(now,due));
        long last=Math.max(now,due);
        int months=(end[0]-start[0])*12+end[1]-start[1];
        if(afterMonths(start,months)>last)months--;
        long days=last-afterMonths(start,months);
        List<String> span=new ArrayList<>();
        if(months>=12)span.add(local(Integer.toString(months/12))+" سال");
        if(months%12!=0)span.add(local(Integer.toString(months%12))+" ماه");
        if(days!=0)span.add(local(Long.toString(days))+" روز");
        String text=android.text.TextUtils.join(" و ",span);
        return past?text+" از سررسید چک گذشته":text+" تا سررسید چک مانده";
    }
    void check(){
        LinearLayout b=body();b.setPadding(0,0,0,0);
        long[] date={Long.MIN_VALUE};boolean[] toman={a.prefs.getBoolean("chekyar_amount_toman",false)};
        CheckPreview preview=new CheckPreview(a);
        TextView maturityBox=a.text("برای نمایش زمان تا سررسید، تاریخ چک را انتخاب کنید",13);
        maturityBox.setGravity(android.view.Gravity.CENTER);
        maturityBox.setPadding(a.dp(10),a.dp(9),a.dp(10),a.dp(9));
        maturityBox.setBackground(a.pressable(a.panel,10,false));
        maturityBox.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        preview.setSignatureDate(signatureDate(parts(today())));
        Button calendar=a.iconButton(0xf1e8,"انتخاب تاریخ",()->datePicker(date[0]==Long.MIN_VALUE?today():date[0],x->{
            date[0]=x;int[] p=parts(x);
            maturityBox.setText(maturity(today(),x));
            preview.setSignatureDate(signatureDate(p));
            String day=words(Integer.toString(p[2]));
            day=day.endsWith("سه")?day.substring(0,day.length()-2)+"سوم":day+(day.endsWith("سی")?"‌ام":"م");
            preview.setDate(local(String.format(Locale.US,"%02d%02d%02d",p[0]%100,p[1],p[2])),day+" "+MONTHS[p[1]-1]+" "+words(Integer.toString(p[0])));
        }));

        EditText amount=a.amountField(toman[0]?"مبلغ چک به تومان":"مبلغ چک به ریال",1,false);
        amount.setHint("۰");amount.setBackground(null);amount.setPadding(a.dp(6),0,a.dp(6),0);
        TextView label=a.text("مبلغ چک",13);
        String[] copyText={""};
        Runnable refresh=()->{
            String raw=amount.getText().toString();BigInteger rial=checkRials(raw,toman[0]);
            String digits=rial==null?"":rial.toString();boolean fits=rial!=null&&digits.length()<=15;
            String result=fits?checkMoney(rial):"";
            preview.setAmount(fits?local(digits):"",result);
            copyText[0]=result;
            preview.setLongClickable(!result.isEmpty());
            amount.setError(rial!=null&&!fits?"قالب چک حداکثر ۱۵ رقم ریالی دارد":!raw.isEmpty()&&rial==null?"مبلغ چک معتبر نیست":null);
        };
        Button unit=a.button(toman[0]?"تومان":"ریال",()->{});
        unit.setTextSize(13);unit.setMinWidth(0);unit.setMinimumWidth(0);unit.setPadding(a.dp(8),0,a.dp(8),0);
        unit.setBackground(a.pressable(a.panel,10,false));unit.setTextColor(a.ink);
        java.util.function.Consumer<Boolean> syncUnit=on->{
            unit.setText(on?"تومان":"ریال");
            unit.setContentDescription(on?"واحد مبلغ: تومان؛ تغییر به ریال":"واحد مبلغ: ریال؛ تغییر به تومان");
            amount.setContentDescription("مبلغ چک به "+unit.getText());
            amount.setRawInputType(android.text.InputType.TYPE_CLASS_NUMBER|(on?android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL:0));
        };
        syncUnit.accept(toman[0]);
        unit.setOnClickListener(v->{
            toman[0]=!toman[0];
            a.prefs.edit().putBoolean("chekyar_amount_toman",toman[0]).apply();
            syncUnit.accept(toman[0]);
            if(amount.hasFocus())((android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).restartInput(amount);
            refresh.run();
        });
        LinearLayout input=a.row();input.setPadding(a.dp(8),0,a.dp(8),0);
        input.setBackground(a.outlined(a.fieldColor(),11,a.border(),1));
        amount.setOnFocusChangeListener((v,focused)->input.setBackground(a.outlined(a.fieldColor(),11,focused?a.accent:a.border(),focused?2:1)));
        input.addView(label);input.addView(amount,new LinearLayout.LayoutParams(0,-1,1));
        input.addView(unit,new LinearLayout.LayoutParams(a.dp(62),a.dp(34)));
        LinearLayout.LayoutParams field=new LinearLayout.LayoutParams(-1,a.dp(46));field.topMargin=a.dp(2);b.addView(input,field);
        preview.setHandwritten(true);
        a.spaced(b,preview,6);
        a.spaced(b,maturityBox,6);
        preview.setOnLongClickListener(v->{if(copyText[0].isEmpty())return false;a.copy(copyText[0]);return true;});
        watch(amount,s->refresh.run());refresh.run();
        int[] selectedFont={CheckPreview.fontIndex(a.prefs.getString("chekyar_font_id",null),
                a.prefs.getInt("chekyar_handwriting_font_v2",0))};
        preview.setHandwritingFont(selectedFont[0]);
        Button fontButton=a.button("Aa",()->new android.app.AlertDialog.Builder(a)
                .setTitle("فونت دست‌نویس چک")
                .setSingleChoiceItems(CheckPreview.FONT_NAMES,selectedFont[0],(dialog,which)->{
                    selectedFont[0]=which;
                    a.prefs.edit().putString("chekyar_font_id",CheckPreview.fontId(which)).apply();
                    preview.setHandwritingFont(which);
                    dialog.dismiss();
                }).setNegativeButton("بستن",null).show());
        fontButton.setContentDescription("انتخاب فونت دست‌نویس چک");
        fontButton.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        fontButton.setTextSize(17);fontButton.setPadding(0,0,0,0);
        fontButton.setLayoutParams(headerActionSize());
        a.tint(fontButton,a.dark?0xff413563:0xffeae1ff,a.dark?0xffece1ff:0xff4d3478);
        Button back=headerBack();
        calendar.setLayoutParams(headerActionSize());
        a.tint(calendar,a.dark?0xff50401f:0xffffe6ad,a.dark?0xffffe5a1:0xff634300);
        active=a.dialog().setTitle(TOOLS[1]).compactHeaderOnly().withoutHeaderBackground().setHeaderActions(calendar,fontButton,back).setView(b).show();
    }
    LinearLayout.LayoutParams headerActionSize(){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(a.dp(44),a.dp(44));p.setMarginStart(a.dp(4));return p;
    }
    Button headerBack(){
        Button back=a.iconButton(0xf138,"بازگشت به ابزارها",this::menu);
        back.setOnTouchListener(null);back.setScaleX(-1);back.setLayoutParams(headerActionSize());
        a.tint(back,a.dark?0xff19493f:0xffc4f5e6,a.dark?0xffb0f9e5:0xff075446);
        return back;
    }
    JSONObject zones(){try(InputStream in=a.getAssets().open("timezones.json");ByteArrayOutputStream out=new ByteArrayOutputStream()){
        byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return new JSONObject(out.toString("UTF-8"));
    }catch(Exception e){return new JSONObject();}}
    static String region(String code){return new Locale("",code).getDisplayCountry(FA);}
    static String searchKey(String s){return s.toLowerCase(Locale.ROOT).replace('ي','ی').replace('ك','ک').replace('أ','ا').replace('آ','ا').replaceAll("[\\s\\p{M}‌-]+","");}
    static String flag(String code){return code.matches("[A-Z]{2}")?new String(new int[]{0x1f1e6+code.charAt(0)-'A',0x1f1e6+code.charAt(1)-'A'},0,2):"";}
    static CharSequence countryLabel(String code){
        String name=region(code)+"  ";android.text.SpannableString label=new android.text.SpannableString(name+flag(code));
        label.setSpan(new android.text.style.RelativeSizeSpan(1.33f),name.length(),label.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);return label;
    }
    static String city(String id){switch(id){case "Asia/Tehran":return "تهران";case "Europe/Istanbul":return "استانبول";case "Europe/London":return "لندن";case "America/New_York":return "نیویورک";case "America/Los_Angeles":return "لس‌آنجلس";default:return id.substring(id.lastIndexOf('/')+1).replace('_',' ');}}
    void world(){
        LinearLayout b=body();JSONObject data=zones();List<String> keys=new ArrayList<>(),labels=new ArrayList<>();
        String featured="IR TR IQ AF PK IN BD LK CN JP KR ID MY TH VN PH SG KZ SA AE QA KW OM JO LB EG MA DZ TN ZA KE NG ET RU UA GB IE FR DE ES PT IT NL BE CH AT SE NO DK FI IS PL CZ SK HU RO BG GR HR RS SI BA AL LT LV EE BY GE AM AZ US CA MX CU DO CR PA BR AR CL CO PE VE EC UY AU NZ";
        for(String code:featured.split(" "))if(data.optJSONArray(code)!=null)keys.add(code);
        Collator fa=Collator.getInstance(FA);Collections.sort(keys,(x,y)->fa.compare(region(x),region(y)));for(String k:keys)labels.add(region(k)+"  "+flag(k));
        if(keys.isEmpty()){
            b.addView(a.text("داده‌های مناطق زمانی در دسترس نیست.",16));
            active=a.dialog().setTitle(TOOLS[2]).compactHeaderOnly().setHeaderActions(headerBack()).setView(b).show();return;
        }
        LinearLayout pair=a.row();pair.setGravity(android.view.Gravity.TOP);b.addView(pair,new LinearLayout.LayoutParams(-1,-2));
        Set<String> available=new HashSet<>(Arrays.asList(TimeZone.getAvailableIDs()));
        class Side {
            final Spinner country,zone;
            final WorldClock clock=new WorldClock(a);
            final List<String> ids=new ArrayList<>();
            Side(String caption,String init){
                LinearLayout card=a.column();card.setPadding(a.dp(6),a.dp(8),a.dp(6),a.dp(8));
                card.setBackground(a.outlined(a.surface,16,a.border(),1));
                LinearLayout.LayoutParams column=new LinearLayout.LayoutParams(0,-2,1);column.setMargins(a.dp(3),0,a.dp(3),0);pair.addView(card,column);
                card.addView(clock,new LinearLayout.LayoutParams(-1,a.dp(134)));
                TextView title=a.text(caption,13);title.setGravity(android.view.Gravity.CENTER);a.spaced(card,title,5);
                country=picker(card,"",labels,Math.max(0,keys.indexOf(init)),keys);country.setContentDescription(caption);
                zone=spinner(card,"",Collections.emptyList(),0);zone.setContentDescription("شهر یا منطقهٔ "+caption);
                ((LinearLayout.LayoutParams)zone.getLayoutParams()).topMargin=a.dp(5);
                update();
            }
            void update(){
                int p=country.getSelectedItemPosition();ids.clear();List<String> cities=new ArrayList<>();
                JSONArray arr=p<0?null:data.optJSONArray(keys.get(p));
                if(arr!=null)for(int i=0;i<arr.length();i++){String id=arr.optString(i);if(available.contains(id)){ids.add(id);cities.add(city(id));}}
                items(zone,cities,0);zone.setVisibility(cities.size()>1?View.VISIBLE:View.GONE);
            }
            TimeZone tz(){int p=zone.getSelectedItemPosition();return p<0||p>=ids.size()?null:TimeZone.getTimeZone(ids.get(p));}
        }
        Side first=new Side("کشور اول","IR"),second=new Side("کشور دوم","TR");
        TextView info=a.text("",15);info.setGravity(android.view.Gravity.CENTER);info.setPadding(a.dp(8),a.dp(10),a.dp(8),a.dp(10));
        info.setBackground(a.bg(a.panel,14));a.spaced(b,info,10);
        Dialog dialog=a.dialog().setTitle(TOOLS[2]).compactHeaderOnly().setHeaderActions(headerBack()).setView(b).show();active=dialog;
        Runnable tick=new Runnable(){public void run(){
            if(!dialog.isShowing())return;
            long now=System.currentTimeMillis();TimeZone x=first.tz(),y=second.tz();first.clock.update(x,now);second.clock.update(y,now);
            String result;
            if(x==null||y==null)result="منطقهٔ زمانی در دسترس نیست.";
            else{
                int delta=(y.getOffset(now)-x.getOffset(now))/60000,h=Math.abs(delta)/60,m=Math.abs(delta)%60;
                String distance=(h>0?local(""+h)+" ساعت":"")+(h>0&&m>0?" و ":"")+(m>0?local(""+m)+" دقیقه":"");
                result=delta==0?"اختلاف ساعت: صفر":"کشور دوم "+distance+" "+(delta>0?"جلوتر از":"عقب‌تر از")+" کشور اول است.";
            }
            if(!result.contentEquals(info.getText()))info.setText(result);
            handler.postDelayed(this,1000-now%1000);
        }};
        Runnable refresh=()->{handler.removeCallbacks(tick);handler.post(tick);};
        listen(first.country,()->{first.update();refresh.run();});listen(second.country,()->{second.update();refresh.run();});
        listen(first.zone,refresh);listen(second.zone,refresh);
        dialog.setOnDismissListener(d->handler.removeCallbacks(tick));refresh.run();
    }
}
