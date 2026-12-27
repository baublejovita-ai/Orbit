package com.orbit.spaceflight;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private FrameLayout root;
    private OrbitView game;
    private BuilderView builder;
    private final ArrayList<String> parts = new ArrayList<>();
    private boolean flight = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        showBuilder();
    }

    private TextView label(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextColor(Color.WHITE); t.setTextSize(size);
        t.setGravity(Gravity.CENTER); t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    private void showBuilder() {
        flight = false;
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7,12,25));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, new FrameLayout.LayoutParams(-1,-1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(18,10,18,10);
        top.setBackgroundColor(Color.rgb(13,22,42));
        TextView title = label("ORBIT  /  VEHICLE WORKSHOP",16);
        top.addView(title,new LinearLayout.LayoutParams(0,54,1));
        TextView save = label("SAVE",12);
        save.setPadding(16,0,16,0);
        top.addView(save);
        page.addView(top);

        TextView hint = label("BUILD BOARD     •     TAP A PART TO ADD IT",11);
        hint.setTextColor(0xff9db6d9);
        page.addView(hint,new LinearLayout.LayoutParams(-1,34));

        builder = new BuilderView();
        page.addView(builder,new LinearLayout.LayoutParams(-1,0,1));

        HorizontalScrollView scroller = new HorizontalScrollView(this);
        scroller.setHorizontalScrollBarEnabled(false);
        LinearLayout partsBar = new LinearLayout(this);
        partsBar.setPadding(10,12,10,12);
        partsBar.setBackgroundColor(0xff101c32);
        String[] items = {"CAPSULE","FUEL TANK","ENGINE","BOOSTER","NOSE","FINS","DECOUPLER"};
        for(String item:items) {
            TextView p = label("+  "+item,11);
            p.setPadding(16,0,16,0);
            p.setBackgroundColor(0xff243957);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2,54);
            lp.setMargins(4,0,4,0);
            partsBar.addView(p,lp);
            p.setOnClickListener(v->{parts.add(item);builder.invalidate();});
        }
        scroller.addView(partsBar);
        page.addView(scroller,new LinearLayout.LayoutParams(-1,78));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setPadding(12,8,12,12);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setBackgroundColor(0xff0d1629);
        TextView undo = label("UNDO",12);
        bottom.addView(undo,new LinearLayout.LayoutParams(90,56));
        undo.setOnClickListener(v->{if(!parts.isEmpty()){parts.remove(parts.size()-1);builder.invalidate();}});
        TextView stage = label("＋  NEW STAGE",12);
        bottom.addView(stage,new LinearLayout.LayoutParams(0,56,1));
        stage.setOnClickListener(v->{parts.add("STAGE");builder.invalidate();});
        TextView launch = label("LAUNCH  ▶",13);
        launch.setBackgroundColor(0xff2563eb);
        bottom.addView(launch,new LinearLayout.LayoutParams(130,56));
        launch.setOnClickListener(v->showFlight());
        page.addView(bottom);
        setContentView(root);
    }

    private void showFlight() {
        flight = true;
        root = new FrameLayout(this);
        game = new OrbitView(this);
        root.addView(game);
        TextView hud = label("ORBIT   /   FLIGHT TEST\nDRAG TO STEER  •  HOLD THRUST",11);
        hud.setPadding(20,18,20,18);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);
        root.addView(hud,hp);
        TextView thrust = label("▲\nTHRUST",12);
        thrust.setBackgroundColor(0x883b82f6);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(112,88,Gravity.RIGHT|Gravity.BOTTOM);
        tp.setMargins(0,0,24,24); root.addView(thrust,tp);
        thrust.setOnTouchListener((v,e)->{game.setThrust(e.getAction()!=MotionEvent.ACTION_UP && e.getAction()!=MotionEvent.ACTION_CANCEL);return true;});
        TextView back = label("BUILD",11);
        back.setBackgroundColor(0xaa172943);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(90,48,Gravity.BOTTOM|Gravity.LEFT);
        bp.setMargins(22,0,0,24);root.addView(back,bp);
        back.setOnClickListener(v->{if(game!=null)game.onPause();showBuilder();});
        root.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_MOVE)game.steer(e.getX()/root.getWidth()-.5f,e.getY()/root.getHeight()-.5f);return true;});
        setContentView(root);
    }

    private class BuilderView extends View {
        private final Paint p = new Paint(3);
        BuilderView(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            int w=getWidth(),h=getHeight();
            c.drawColor(0xff080f1e);
            p.setColor(0xff14243b);p.setStrokeWidth(1);
            for(int x=0;x<w;x+=32)c.drawLine(x,0,x,h,p);
            for(int y=0;y<h;y+=32)c.drawLine(0,y,w,y,p);
            p.setColor(0xff58708e);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
            c.drawRect(18,18,w-18,h-18,p);p.setStyle(Paint.Style.FILL);
            p.setColor(0xff8ba4c4);p.setTextSize(12);p.setTypeface(Typeface.MONOSPACE);
            c.drawText("VEHICLE BLUEPRINT  /  STAGE 01",32,44,p);
            float cx=w*.5f, base=h-42, unit=Math.min(46,(h-100)/Math.max(4,parts.size()+1));
            p.setColor(0xffaebed0);p.setStrokeWidth(2);
            c.drawLine(cx,58,cx,base,p);
            int index=0;
            for(String part:parts) {
                if(part.equals("STAGE")) {
                    p.setColor(0xffffb454);c.drawLine(cx-48,base-index*unit,cx+48,base-index*unit,p);
                    p.setTextSize(10);c.drawText("STAGE SEPARATION",cx+58,base-index*unit+4,p);
                    continue;
                }
                float y=base-index*unit;
                float width=part.equals("BOOSTER")?48:part.equals("CAPSULE")?34:part.equals("FINS")?58:part.equals("ENGINE")?28:40;
                float height=part.equals("CAPSULE")?unit*.85f:unit;
                p.setColor(part.equals("ENGINE")?0xffe58b48:part.equals("CAPSULE")?0xffd5e5f4:part.equals("BOOSTER")?0xff8197b3:0xffaebdcb);
                RectF r=new RectF(cx-width/2,y-height,cx+width/2,y);
                c.drawRoundRect(r,7,7,p);
                p.setColor(0xff536b85);p.setStyle(Paint.Style.STROKE);c.drawRoundRect(r,7,7,p);p.setStyle(Paint.Style.FILL);
                p.setColor(0xffdbeafe);p.setTextSize(9);c.drawText(part,cx+width/2+12,y-height/2+3,p);
                if(part.equals("ENGINE")) {
                    p.setColor(0xffffa34d);Path flame=new Path();flame.moveTo(cx-8,y);flame.lineTo(cx,y+18);flame.lineTo(cx+8,y);c.drawPath(flame,p);
                }
                index++;
            }
            if(parts.isEmpty()) {
                p.setColor(0xff91a8c7);p.setTextSize(14);p.setTextAlign(Paint.Align.CENTER);
                c.drawText("YOUR ROCKET",cx,h*.48f,p);
                p.setTextSize(11);c.drawText("Choose parts below to start building",cx,h*.48f+24,p);
                p.setTextAlign(Paint.Align.LEFT);
            }
            p.setColor(0xff6f89aa);p.setTextSize(10);
            c.drawText("PARTS: "+parts.size()+"     •     TAP PARTS BELOW TO STACK",32,h-24,p);
        }
    }

    @Override protected void onResume(){super.onResume();if(game!=null&&flight)game.onResume();}
    @Override protected void onPause(){if(game!=null)game.onPause();super.onPause();}
}
