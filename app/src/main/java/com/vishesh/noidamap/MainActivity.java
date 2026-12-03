package com.vishesh.noidamap;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

public final class MainActivity extends Activity {
    private MapCanvas map;
    private EditText search;
    private TextView selectedTitle, selectedMeta, count;
    private CheckBox labels;
    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private int color(String s) { return Color.parseColor(s); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(color("#F5F7F3"));
        getWindow().setNavigationBarColor(color("#F5F7F3"));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(color("#F5F7F3"));
        root.setPadding(dp(18), dp(12), dp(18), dp(8));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView monogram = new TextView(this);
        monogram.setText("N"); monogram.setTextColor(Color.WHITE); monogram.setTextSize(20);
        monogram.setTypeface(null, 1); monogram.setGravity(Gravity.CENTER);
        monogram.setBackground(shape("#174F3D", 15));
        header.addView(monogram, new LinearLayout.LayoutParams(dp(46), dp(46)));
        LinearLayout heading = new LinearLayout(this); heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(12), 0, 0, 0);
        TextView name = new TextView(this); name.setText("NOIDA"); name.setTextSize(22);
        name.setTextColor(color("#18372B")); name.setTypeface(null, 1); name.setLetterSpacing(.12f);
        TextView tagline = new TextView(this); tagline.setText("SECTOR ATLAS  /  OFFLINE"); tagline.setTextSize(9);
        tagline.setTextColor(color("#75877C")); tagline.setLetterSpacing(.14f);
        heading.addView(name); heading.addView(tagline);
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        TextView offline = new TextView(this); offline.setText("●  OFFLINE READY"); offline.setTextSize(9);
        offline.setTextColor(color("#23694C")); offline.setPadding(dp(10), dp(8), dp(10), dp(8));
        offline.setBackground(shape("#E4F0E7", 22)); header.addView(offline);
        root.addView(header);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setBackground(shape("#FFFFFF", 15));
        searchRow.setPadding(dp(14), 0, dp(10), 0);
        TextView glass = new TextView(this); glass.setText("⌕"); glass.setTextSize(25);
        glass.setTextColor(color("#668074")); searchRow.addView(glass);
        search = new EditText(this); search.setSingleLine(true); search.setTextSize(14);
        search.setTextColor(color("#203C30")); search.setHintTextColor(color("#9AA79F"));
        search.setHint("Find a sector  ·  62, 18A, 150");
        search.setBackgroundColor(Color.TRANSPARENT); search.setPadding(dp(10), 0, dp(4), 0);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchRow.addView(search, new LinearLayout.LayoutParams(0, dp(54), 1));
        TextView clear = new TextView(this); clear.setText("×"); clear.setTextSize(22);
        clear.setTextColor(color("#829188")); clear.setGravity(Gravity.CENTER);
        searchRow.addView(clear, new LinearLayout.LayoutParams(dp(30), dp(44)));
        clear.setOnClickListener(v -> { search.setText(""); search.clearFocus(); });
        LinearLayout.LayoutParams srp = new LinearLayout.LayoutParams(-1, dp(54));
        srp.topMargin = dp(18); srp.bottomMargin = dp(10); root.addView(searchRow, srp);

        LinearLayout mapHeader = new LinearLayout(this); mapHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView mapLabel = new TextView(this); mapLabel.setText("EXPLORE SECTORS");
        mapLabel.setTextColor(color("#526C5D")); mapLabel.setTextSize(10);
        mapLabel.setTypeface(null, 1); mapLabel.setLetterSpacing(.13f);
        mapHeader.addView(mapLabel, new LinearLayout.LayoutParams(0, dp(32), 1));
        labels = new CheckBox(this); labels.setText("Sector labels"); labels.setTextSize(11);
        labels.setTextColor(color("#526C5D")); labels.setButtonTintList(android.content.res.ColorStateList.valueOf(color("#286B4D")));
        labels.setChecked(false); mapHeader.addView(labels); root.addView(mapHeader);

        FrameLayout mapFrame = new FrameLayout(this);
        mapFrame.setBackground(shape("#FCFDF9", 20));
        if (android.os.Build.VERSION.SDK_INT >= 21) mapFrame.setClipToOutline(true);
        map = new MapCanvas(this);
        mapFrame.addView(map, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout controls = new LinearLayout(this); controls.setOrientation(LinearLayout.VERTICAL);
        controls.setBackground(shape("#FFFFFF", 14)); controls.setElevation(dp(3));
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(42), -2, Gravity.RIGHT | Gravity.TOP);
        cp.setMargins(0, dp(12), dp(12), 0);
        String[] symbols = {"+", "−", "⌖"};
        for (int i=0;i<symbols.length;i++) {
            final int action=i; TextView b = new TextView(this); b.setText(symbols[i]); b.setTextSize(i==2?19:22);
            b.setTextColor(color("#285D45")); b.setGravity(Gravity.CENTER);
            controls.addView(b, new LinearLayout.LayoutParams(dp(42), dp(42)));
            if (i<2) { View line = new View(this); line.setBackgroundColor(color("#EEF1EC")); controls.addView(line,new LinearLayout.LayoutParams(-1,dp(1))); }
            b.setOnClickListener(v -> { if(action==0) map.zoomBy(1.35f); else if(action==1) map.zoomBy(.74f); else map.resetView(); });
            b.setContentDescription(action==0?"Zoom in":action==1?"Zoom out":"Reset map view");
        }
        mapFrame.addView(controls, cp);
        LinearLayout.LayoutParams mfp = new LinearLayout.LayoutParams(-1, 0, 1f);
        mfp.topMargin=dp(4); mfp.bottomMargin=dp(12); root.addView(mapFrame,mfp);

        LinearLayout detail = new LinearLayout(this); detail.setOrientation(LinearLayout.VERTICAL);
        detail.setPadding(dp(16), dp(13), dp(16), dp(13)); detail.setBackground(shape("#FFFFFF", 16));
        LinearLayout detailTop = new LinearLayout(this); detailTop.setGravity(Gravity.CENTER_VERTICAL);
        selectedTitle = new TextView(this); selectedTitle.setText("Choose a sector");
        selectedTitle.setTextSize(16); selectedTitle.setTypeface(null,1); selectedTitle.setTextColor(color("#1B3B2D"));
        detailTop.addView(selectedTitle,new LinearLayout.LayoutParams(0,-2,1));
        TextView hint = new TextView(this); hint.setText("MAP DETAIL"); hint.setTextSize(9);
        hint.setTextColor(color("#819187")); hint.setLetterSpacing(.1f); detailTop.addView(hint);
        selectedMeta = new TextView(this); selectedMeta.setText("Tap a boundary or search by sector number");
        selectedMeta.setTextSize(12); selectedMeta.setTextColor(color("#7B8A81"));
        detail.addView(detailTop); detail.addView(selectedMeta);
        root.addView(detail);

        count = new TextView(this); count.setText("LOADING OFFLINE MAP DATA…");
        count.setTextSize(9); count.setTextColor(color("#96A199")); count.setGravity(Gravity.CENTER);
        count.setPadding(0,dp(8),0,0); root.addView(count);
        setContentView(root);
        labels.setOnCheckedChangeListener((button, checked) -> { map.showLabels=checked; map.invalidate(); });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int n) { map.query=s.toString().trim().toLowerCase(Locale.ROOT); map.invalidate(); }
            public void afterTextChanged(Editable e) {}
        });
        search.setOnEditorActionListener((v, action, event) -> {
            String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
            if (!q.isEmpty()) {
                Sector match=map.find(q);
                if(match!=null) { map.focus(match); hideKeyboard(); }
                else { selectedTitle.setText("No matching sector"); selectedMeta.setText("Try a sector number such as 62 or 150"); }
            }
            return true;
        });
        map.load();
    }

    private void hideKeyboard() {
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);
        search.clearFocus();
    }
    private GradientDrawable shape(String hex,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color(hex)); d.setCornerRadius(dp(radius)); return d;
    }
    private void showSector(Sector s) {
        selectedTitle.setText("Sector " + s.name);
        selectedMeta.setText("Noida, Uttar Pradesh  ·  Official mapped boundary");
    }

    private final class Sector {
        final String name; final ArrayList<float[]> coordinates=new ArrayList<>();
        final Path path=new Path(); final Region hit=new Region(); float cx,cy,centerLon,centerLat;
        Sector(String n){name=n;}
    }

    private final class MapCanvas extends View {
        final ArrayList<Sector> sectors=new ArrayList<>();
        final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG), edge=new Paint(Paint.ANTI_ALIAS_FLAG),
                label=new Paint(Paint.ANTI_ALIAS_FLAG), hintPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
        final ScaleGestureDetector scaleDetector;
        float minLon=Float.MAX_VALUE,maxLon=-Float.MAX_VALUE,minLat=Float.MAX_VALUE,maxLat=-Float.MAX_VALUE;
        float zoom=1, panX=0, panY=0, downX,downY,lastX,lastY;
        boolean showLabels=false, loading=true, moved=false;
        String query="";
        Sector selected;
        MapCanvas(Context c) {
            super(c); setBackgroundColor(color("#FCFDF9"));
            fill.setStyle(Paint.Style.FILL); edge.setStyle(Paint.Style.STROKE);
            label.setTextAlign(Paint.Align.CENTER); label.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            hintPaint.setTextAlign(Paint.Align.CENTER); hintPaint.setColor(color("#809086"));
            scaleDetector=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
                @Override public boolean onScale(ScaleGestureDetector d){
                    float old=zoom, next=Math.max(1f,Math.min(8f,zoom*d.getScaleFactor()));
                    float factor=next/old; panX=d.getFocusX()-(d.getFocusX()-panX)*factor;
                    panY=d.getFocusY()-(d.getFocusY()-panY)*factor; zoom=next; invalidate(); return true;
                }
            });
            setFocusable(true); setContentDescription("Noida sector map. Pan to move, pinch to zoom, tap a sector to select.");
        }
        void load() {
            new Thread(() -> {
                try {
                    StringBuilder json=new StringBuilder();
                    try(InputStream in=getAssets().open("noida.geojson"); BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"))) {
                        String line; while((line=r.readLine())!=null) json.append(line);
                    }
                    JSONObject root=new JSONObject(json.toString());
                    JSONArray features=root.getJSONArray("features");
                    for(int i=0;i<features.length();i++) {
                        JSONObject feature=features.getJSONObject(i), props=feature.optJSONObject("properties");
                        if(props==null) continue;
                        String n=first(props,"sectornumber","Sector_No","sector_no","name","Name");
                        if(n.isEmpty()) continue;
                        JSONObject geom=feature.optJSONObject("geometry"); if(geom==null) continue;
                        Sector sector=new Sector(n);
                        JSONArray polygons=geom.optJSONArray("coordinates"); if(polygons==null) continue;
                        String type=geom.optString("type","");
                        if("Polygon".equalsIgnoreCase(type)) addRing(sector,polygons.optJSONArray(0));
                        else if("MultiPolygon".equalsIgnoreCase(type)) {
                            for(int p=0;p<polygons.length();p++) { JSONArray poly=polygons.optJSONArray(p); if(poly!=null) addRing(sector,poly.optJSONArray(0)); }
                        }
                        if(sector.coordinates.size()<3) continue;
                        float sx=0,sy=0;
                        for(float[] xy:sector.coordinates) { sx+=xy[0]; sy+=xy[1]; }
                        sector.centerLon=sx/sector.coordinates.size(); sector.centerLat=sy/sector.coordinates.size();
                        sectors.add(sector);
                    }
                    sectors.sort((a,b)->a.name.compareToIgnoreCase(b.name));
                    post(() -> { loading=false; rebuildPaths(); count.setText(sectors.size()+" SECTORS  ·  STORED ON THIS DEVICE"); invalidate(); });
                } catch(Exception ex) {
                    post(() -> { loading=false; count.setText("MAP DATA COULD NOT BE LOADED"); selectedTitle.setText("Offline map unavailable"); selectedMeta.setText(ex.getClass().getSimpleName()+": "+String.valueOf(ex.getMessage())); invalidate(); });
                }
            },"NoidaMapDataLoader").start();
        }
        String first(JSONObject o,String... keys) {
            for(String k:keys) { Object v=o.opt(k); if(v!=null && v!=JSONObject.NULL) { String s=String.valueOf(v).trim(); if(!s.isEmpty() && !"null".equalsIgnoreCase(s)) return s; } }
            return "";
        }
        void addRing(Sector s,JSONArray ring) {
            if(ring==null) return;
            for(int i=0;i<ring.length();i++) {
                JSONArray xy=ring.optJSONArray(i); if(xy==null || xy.length()<2) continue;
                float lon=(float)xy.optDouble(0,Double.NaN),lat=(float)xy.optDouble(1,Double.NaN);
                if(!Float.isFinite(lon)||!Float.isFinite(lat)) continue;
                s.coordinates.add(new float[]{lon,lat});
                minLon=Math.min(minLon,lon);maxLon=Math.max(maxLon,lon);
                minLat=Math.min(minLat,lat);maxLat=Math.max(maxLat,lat);
            }
        }
        void rebuildPaths() {
            if(getWidth()<=0||getHeight()<=0||sectors.isEmpty()||maxLon<=minLon||maxLat<=minLat) return;
            float pad=dp(24), w=Math.max(1,getWidth()-2*pad),h=Math.max(1,getHeight()-2*pad);
            float aspect=(maxLon-minLon)/(maxLat-minLat);
            float sx=w/(maxLon-minLon), sy=h/(maxLat-minLat);
            float factor=Math.min(sx,sy);
            float drawW=(maxLon-minLon)*factor,drawH=(maxLat-minLat)*factor;
            float left=(getWidth()-drawW)/2f, top=(getHeight()-drawH)/2f;
            for(Sector s:sectors) {
                s.path.reset();
                for(int i=0;i<s.coordinates.size();i++) {
                    float[] p=s.coordinates.get(i);
                    float x=left+(p[0]-minLon)*factor, y=top+(maxLat-p[1])*factor;
                    if(i==0)s.path.moveTo(x,y);else s.path.lineTo(x,y);
                }
                s.path.close(); RectF bounds=new RectF();s.path.computeBounds(bounds,true);
                Region clip=new Region((int)bounds.left-2,(int)bounds.top-2,(int)bounds.right+3,(int)bounds.bottom+3);
                s.hit.setPath(s.path,clip);
                s.cx=left+(s.centerLon-minLon)*factor; s.cy=top+(maxLat-s.centerLat)*factor;
            }
            panX=0;panY=0;zoom=1;
        }
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){if(!sectors.isEmpty()) rebuildPaths();}
        void zoomBy(float factor){float next=Math.max(1f,Math.min(8f,zoom*factor));float f=next/zoom;panX=getWidth()/2f-(getWidth()/2f-panX)*f;panY=getHeight()/2f-(getHeight()/2f-panY)*f;zoom=next;invalidate();}
        void resetView(){zoom=1;panX=0;panY=0;invalidate();}
        Sector find(String q) {
            for(Sector s:sectors) if(s.name.equalsIgnoreCase(q)) return s;
            for(Sector s:sectors) if(s.name.toLowerCase(Locale.ROOT).startsWith(q)) return s;
            for(Sector s:sectors) if(s.name.toLowerCase(Locale.ROOT).contains(q)) return s;
            return null;
        }
        void focus(Sector s) {
            selected=s; showSector(s); zoom=2.6f;
            panX=getWidth()/2f-s.cx*zoom; panY=getHeight()/2f-s.cy*zoom; invalidate();
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if(loading) { hintPaint.setTextSize(dp(14));canvas.drawText("Preparing your offline map…",getWidth()/2f,getHeight()/2f,hintPaint);return; }
            if(sectors.isEmpty()) { hintPaint.setTextSize(dp(14));canvas.drawText("No sector boundaries available",getWidth()/2f,getHeight()/2f,hintPaint);return; }
            canvas.save();canvas.translate(panX,panY);canvas.scale(zoom,zoom);
            for(Sector s:sectors) {
                boolean match=query.isEmpty()||s.name.toLowerCase(Locale.ROOT).contains(query);
                fill.setColor(s==selected?color("#C8E4D0"):(match?color("#E8F0E8"):color("#F2F4EF")));
                edge.setColor(s==selected?color("#246A4A"):color("#A9BBAA"));
                edge.setStrokeWidth((s==selected?2.2f:0.9f)/zoom);
                canvas.drawPath(s.path,fill);canvas.drawPath(s.path,edge);
                if(showLabels) {
                    label.setColor(s==selected?color("#164C34"):color("#657E6C"));
                    label.setTextSize(dp(10)/zoom);
                    canvas.drawText(s.name,s.cx,s.cy,label);
                }
            }
            canvas.restore();
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            scaleDetector.onTouchEvent(e);
            switch(e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX=lastX=e.getX();downY=lastY=e.getY();moved=false;return true;
                case MotionEvent.ACTION_POINTER_DOWN: moved=true;return true;
                case MotionEvent.ACTION_MOVE:
                    if(!scaleDetector.isInProgress() && e.getPointerCount()==1) {
                        float dx=e.getX()-lastX,dy=e.getY()-lastY;
                        if(Math.abs(e.getX()-downX)+Math.abs(e.getY()-downY)>dp(4)) moved=true;
                        if(moved){panX+=dx;panY+=dy;invalidate();}
                        lastX=e.getX();lastY=e.getY();
                    } return true;
                case MotionEvent.ACTION_UP:
                    if(!moved && !scaleDetector.isInProgress()) {
                        float x=(e.getX()-panX)/zoom,y=(e.getY()-panY)/zoom;
                        for(int i=sectors.size()-1;i>=0;i--) if(sectors.get(i).hit.contains(Math.round(x),Math.round(y))) {
                            selected=sectors.get(i);showSector(selected);invalidate();break;
                        }
                    }
                    performClick();return true;
                case MotionEvent.ACTION_CANCEL:return true;
            }
            return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
