package com.vishesh.noidamap;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.Region;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private MapView map;
    private TextView selectedTitle, selectedSub;
    private EditText search;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(247,248,245));
        getWindow().setNavigationBarColor(Color.rgb(247,248,245));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(247,248,245));
        root.setPadding(dp(18), dp(12), dp(18), dp(8));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView mark = new TextView(this);
        mark.setText("N");
        mark.setTextColor(Color.WHITE);
        mark.setTextSize(18);
        mark.setTypeface(null, 1);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(Color.rgb(26,83,68), 14));
        top.addView(mark, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12),0,0,0);
        TextView title = new TextView(this);
        title.setText("NOIDA");
        title.setTextColor(Color.rgb(26,43,38));
        title.setTextSize(21);
        title.setLetterSpacing(.13f);
        title.setTypeface(null,1);
        TextView sub = new TextView(this);
        sub.setText("SECTOR ATLAS  ·  OFFLINE");
        sub.setTextColor(Color.rgb(112,127,119));
        sub.setTextSize(10);
        sub.setLetterSpacing(.12f);
        titles.addView(title); titles.addView(sub);
        top.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = new TextView(this);
        badge.setText("NO INTERNET");
        badge.setTextSize(9);
        badge.setTextColor(Color.rgb(39,105,81));
        badge.setPadding(dp(10),dp(7),dp(10),dp(7));
        badge.setBackground(round(Color.rgb(226,239,230), 20));
        top.addView(badge);
        root.addView(top);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("Search a sector  ·  e.g. 62, 18A, 150");
        search.setHintTextColor(Color.rgb(145,155,149));
        search.setTextColor(Color.rgb(35,52,45));
        search.setPadding(dp(16),0,dp(14),0);
        search.setCompoundDrawablePadding(dp(10));
        search.setBackground(round(Color.WHITE, 15));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(52));
        sp.topMargin=dp(18); sp.bottomMargin=dp(12);
        root.addView(search,sp);

        LinearLayout mapHeader = new LinearLayout(this);
        mapHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView mapLabel = new TextView(this);
        mapLabel.setText("SECTOR BOUNDARIES");
        mapLabel.setTextColor(Color.rgb(87,105,96));
        mapLabel.setTextSize(10);
        mapLabel.setLetterSpacing(.13f);
        mapLabel.setTypeface(null,1);
        mapHeader.addView(mapLabel,new LinearLayout.LayoutParams(0,dp(30),1));
        CheckBox labels = new CheckBox(this);
        labels.setText("Labels");
        labels.setTextSize(12);
        labels.setTextColor(Color.rgb(75,91,82));
        labels.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.rgb(40,105,82)));
        labels.setChecked(false);
        map.showLabels = false;
        mapHeader.addView(labels);
        root.addView(mapHeader);

        map = new MapView(this);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1,0,1);
        mp.topMargin=dp(4); mp.bottomMargin=dp(12);
        map.setBackground(round(Color.rgb(250,251,248), 20));
        map.setClipToOutline(true);
        root.addView(map,mp);
        labels.setOnCheckedChangeListener((v, checked)->{map.showLabels=checked;map.invalidate();});

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(16),dp(13),dp(16),dp(13));
        info.setBackground(round(Color.WHITE,16));
        selectedTitle = new TextView(this);
        selectedTitle.setText("Explore Noida");
        selectedTitle.setTextColor(Color.rgb(29,53,43));
        selectedTitle.setTextSize(16);
        selectedTitle.setTypeface(null,1);
        selectedSub = new TextView(this);
        selectedSub.setText("Tap any sector on the map to see its details");
        selectedSub.setTextColor(Color.rgb(119,132,124));
        selectedSub.setTextSize(12);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1,-2);
        ip.bottomMargin=dp(8);
        info.addView(selectedTitle); info.addView(selectedSub);
        root.addView(info,ip);

        TextView foot = new TextView(this);
        foot.setText("MAP DATA  ·  ESRI LIVING ATLAS     •     STORED ON DEVICE");
        foot.setTextColor(Color.rgb(148,158,151));
        foot.setTextSize(9);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0,dp(7),0,0);
        root.addView(foot);

        setContentView(root);
        root.setOnApplyWindowInsetsListener((v, insets) -> { android.graphics.Insets bars = insets.getSystemWindowInsets(); v.setPadding(dp(18), dp(12)+bars.top, dp(18), dp(8)+bars.bottom); return insets; });
        map.load();
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){map.query=s.toString().trim().toLowerCase(Locale.ROOT);map.invalidate();}
            public void afterTextChanged(Editable e){}
        });
        search.setOnEditorActionListener((v,a,event)->{
            String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
            for(Sector s:map.sectors) if(s.name.toLowerCase(Locale.ROOT).equals(q)){map.focus(s);break;}
            if(map.selected==null && !q.isEmpty()) for(Sector s:map.sectors) if(s.name.toLowerCase(Locale.ROOT).startsWith(q)){map.focus(s);break;}
            ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);
            return true;
        });
    }
    void showSector(Sector s) {
        selectedTitle.setText("Sector " + s.name);
        selectedSub.setText("Noida, Uttar Pradesh  ·  Polygon boundary");
    }
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    android.graphics.drawable.GradientDrawable round(int c,int r){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(c); d.setCornerRadius(dp(r)); return d;
    }

    class Sector {
        String name; ArrayList<float[]> pts=new ArrayList<>(); Path path=new Path(); Region region=new Region(); float cx,cy;
        Sector(String n){name=n;}
    }

    class MapView extends View {
        ArrayList<Sector> sectors=new ArrayList<>();
        Paint fill=new Paint(3), stroke=new Paint(3), text=new Paint(3), dot=new Paint(3);
        Sector selected; String query=""; boolean showLabels=true;
        float minX=Double.POSITIVE_INFINITY>0?Float.MAX_VALUE:0, minY=Float.MAX_VALUE, maxX=-Float.MAX_VALUE,maxY=-Float.MAX_VALUE;
        float scale=1, tx=0,ty=0, baseScale=1, baseX=0,baseY=0, downX,downY,lastX,lastY;
        ScaleGestureDetector pinch;
        MapView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            fill.setColor(Color.rgb(235,241,235)); fill.setStyle(Paint.Style.FILL);
            stroke.setColor(Color.rgb(166,184,172)); stroke.setStrokeWidth(dp(1)); stroke.setStyle(Paint.Style.STROKE);
            text.setColor(Color.rgb(79,103,88)); text.setTextAlign(Paint.Align.CENTER); text.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            dot.setColor(Color.rgb(31,100,75)); dot.setStyle(Paint.Style.FILL);
            pinch=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
                public boolean onScale(ScaleGestureDetector d){float old=scale;scale=Math.max(1,Math.min(12,scale*d.getScaleFactor()));float f=scale/old;tx=d.getFocusX()-(d.getFocusX()-tx)*f;ty=d.getFocusY()-(d.getFocusY()-ty)*f;invalidate();return true;}
            });
        }
        void load(){
            new Thread(()->{
                try{
                    InputStream in=getAssets().open("noida.geojson"); ByteArrayOutputStream out=new ByteArrayOutputStream();
                    byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);
                    JSONObject root=new JSONObject(out.toString("UTF-8"));JSONArray fs=root.getJSONArray("features");
                    for(int i=0;i<fs.length();i++){
                        JSONObject f=fs.getJSONObject(i), p=f.optJSONObject("properties"); if(p==null)continue;
                        String name=p.optString("sectornumber",p.optString("Sector_No",p.optString("name","")));
                        if(name.isEmpty()||name.equals("null"))continue;
                        JSONObject g=f.optJSONObject("geometry"); if(g==null)continue;
                        JSONArray coords=g.optJSONArray("coordinates"); if(coords==null||coords.length()==0)continue;
                        Sector s=new Sector(name);
                        JSONArray ring=coords.optJSONArray(0); if(ring!=null && ring.length()>0 && ring.optJSONArray(0)!=null && ring.optJSONArray(0).optJSONArray(0)!=null) ring=ring.optJSONArray(0); if(ring==null)continue;
                        double sx=0,sy=0;int count=0;
                        for(int j=0;j<ring.length();j++){JSONArray xy=ring.getJSONArray(j);float x=(float)xy.getDouble(0),y=(float)xy.getDouble(1);s.pts.add(new float[]{x,y});sx+=x;sy+=y;count++;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}
                        if(count>0){s.cx=(float)(sx/count);s.cy=(float)(sy/count);sectors.add(s);}
                    }
                    Collections.sort(sectors,(a,b)->a.name.compareToIgnoreCase(b.name));
                    post(()->{fit();invalidate();});
                }catch(Exception e){post(()->{selectedTitle.setText("Map data unavailable");selectedSub.setText("The offline sector file could not be read.");});}
            }).start();
        }
        void fit(){
            if(sectors.isEmpty()||getWidth()==0||getHeight()==0)return;
            float pad=dp(28), w=getWidth()-2*pad,h=getHeight()-2*pad;
            float sx=w/(maxX-minX),sy=h/(maxY-minY);baseScale=Math.min(sx,sy);
            scale=1;tx=pad+(w-(maxX-minX)*baseScale)/2-minX*baseScale;
            ty=pad+(h-(maxY-minY)*baseScale)/2+maxY*baseScale;
            baseX=tx;baseY=ty;
            for(Sector s:sectors){s.path.reset();for(int i=0;i<s.pts.size();i++){float[] p=s.pts.get(i);float x=tx+p[0]*baseScale,y=ty-p[1]*baseScale;if(i==0)s.path.moveTo(x,y);else s.path.lineTo(x,y);}s.path.close(); RectF bounds=new RectF(); s.path.computeBounds(bounds,true); Region clip=new Region((int)Math.floor(bounds.left)-2,(int)Math.floor(bounds.top)-2,(int)Math.ceil(bounds.right)+2,(int)Math.ceil(bounds.bottom)+2); s.region.setPath(s.path,clip);}
        }
        protected void onSizeChanged(int w,int h,int ow,int oh){if(!sectors.isEmpty())fit();}
        protected void onDraw(Canvas c){
            super.onDraw(c);c.drawColor(Color.rgb(250,251,248));
            if(sectors.isEmpty()){text.setTextSize(dp(14));c.drawText("Preparing offline sector map…",getWidth()/2f,getHeight()/2f,text);return;}
            c.save();c.translate(tx-baseX,ty-baseY);c.scale(scale,scale,0,0);
            for(Sector s:sectors){
                boolean match=query.isEmpty()||s.name.toLowerCase(Locale.ROOT).contains(query);
                fill.setColor(s==selected?Color.rgb(196,224,207):(match?Color.rgb(235,241,235):Color.rgb(244,246,242)));
                c.drawPath(s.path,fill);
                stroke.setColor(s==selected?Color.rgb(30,105,75):Color.rgb(164,183,170));
                stroke.setStrokeWidth((s==selected?2.2f:0.85f)/scale*getResources().getDisplayMetrics().density);
                c.drawPath(s.path,stroke);
                if(showLabels && (scale>0.72f)){
                    text.setColor(s==selected?Color.rgb(25,79,58):Color.rgb(89,111,96));
                    text.setTextSize(Math.max(dp(7),Math.min(dp(11),dp(10)/scale)));
                    c.drawText(s.name,tx+s.cx*baseScale,ty-s.cy*baseScale,text);
                }
            }
            c.restore();
            text.setTextAlign(Paint.Align.LEFT);text.setTextSize(dp(10));text.setColor(Color.rgb(124,140,129));
            c.drawText(sectors.size()+" mapped areas",dp(14),getHeight()-dp(14),text);text.setTextAlign(Paint.Align.CENTER);
        }
        void select(Sector s){selected=s;showSector(s);invalidate();}
        void focus(Sector s){select(s);float x=tx+s.cx*baseScale,y=ty-s.cy*baseScale;float target=Math.max(2.0f,Math.min(4.0f,Math.min(getWidth(),getHeight())/Math.max(dp(80),Math.min(getWidth(),getHeight())*.42f)));float old=scale;scale=target;tx=getWidth()/2f-(getWidth()/2f-tx)*target/old;ty=getHeight()/2f-(getHeight()/2f-ty)*target/old;float nx=tx-baseX+x*target/old-x,ny=ty-baseY+y*target/old-y;tx+=getWidth()/2f-nx;ty+=getHeight()/2f-ny;invalidate();}
        public boolean onTouchEvent(android.view.MotionEvent e){
            pinch.onTouchEvent(e);
            if(e.getAction()==MotionEvent.ACTION_DOWN){downX=lastX=e.getX();downY=lastY=e.getY();return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE && !pinch.isInProgress()){
                float dx=e.getX()-lastX,dy=e.getY()-lastY;
                if(Math.abs(e.getX()-downX)+Math.abs(e.getY()-downY)>dp(5)){tx+=dx;ty+=dy;}
                lastX=e.getX();lastY=e.getY();invalidate();return true;
            }
            if(e.getAction()==MotionEvent.ACTION_UP){
                if(Math.abs(e.getX()-downX)+Math.abs(e.getY()-downY)<dp(9)){
                    float x=(e.getX()-(tx-baseX))/scale,y=(e.getY()-(ty-baseY))/scale;
                    for(int i=sectors.size()-1;i>=0;i--)if(sectors.get(i).region.contains((int)x,(int)y)){select(sectors.get(i));break;}
                }
                performClick();return true;
            }
            return true;
        }
        public boolean performClick(){super.performClick();return true;}
    }
}
