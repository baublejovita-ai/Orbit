package com.orbit.spaceflight;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private FrameLayout root;
    private OrbitView game;
    private BuilderView builder;
    private final ArrayList<String> parts = new ArrayList<>();
    private boolean flight = false;
    private int selectedPart = -1;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        prefs=getSharedPreferences("orbit_vehicle",MODE_PRIVATE);
        String saved=prefs.getString("parts","");
        if(!saved.isEmpty()) parts.addAll(Arrays.asList(saved.split("\\|")));
        else {parts.add("NOSE");parts.add("CAPSULE");parts.add("FUEL TANK");parts.add("FUEL TANK");parts.add("ENGINE");saveParts();}
        showBuilder();
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);return d;
    }
    private TextView text(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;
    }
    private void saveParts(){prefs.edit().putString("parts",android.text.TextUtils.join("|",parts)).apply();}
    private void sync(){if(builder!=null)builder.setParts(parts);saveParts();}
    private void showBuilder(){
        flight=false;
        root=new FrameLayout(this);root.setBackgroundColor(0xff080e19);
        LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page,new FrameLayout.LayoutParams(-1,-1));

        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(18),0,dp(18),0);
        header.setBackgroundColor(0xff0c1727);
        TextView brand=text("ORBIT",20,0xfff1f6fc,true);
        header.addView(brand,new LinearLayout.LayoutParams(-2,dp(58)));
        TextView sub=text("  /  VEHICLE WORKSHOP",11,0xff829bb7,true);
        header.addView(sub,new LinearLayout.LayoutParams(0,dp(58),1));
        TextView save=text("SAVE",11,0xffdcecff,true);save.setPadding(dp(15),0,dp(15),0);save.setBackground(bg(0xff182b42,0xff29435f,12));
        header.addView(save,new LinearLayout.LayoutParams(-2,dp(38)));
        save.setOnClickListener(v->{saveParts();Toast.makeText(this,"Vehicle saved",Toast.LENGTH_SHORT).show();});
        page.addView(header);

        LinearLayout previewHead=new LinearLayout(this);previewHead.setGravity(Gravity.CENTER_VERTICAL);previewHead.setPadding(dp(18),0,dp(18),0);
        TextView label=text("ASSEMBLY VIEW",10,0xff91a9c5,true);previewHead.addView(label,new LinearLayout.LayoutParams(0,dp(34),1));
        TextView hint=text("DRAG TO ORBIT  •  PINCH TO ZOOM",9,0xff607e9e,false);previewHead.addView(hint);
        page.addView(previewHead);

        FrameLayout stage=new FrameLayout(this);stage.setBackground(bg(0xff0b1727,0xff20364e,16));
        LinearLayout.LayoutParams stageLp=new LinearLayout.LayoutParams(-1,0,1);stageLp.setMargins(dp(12),0,dp(12),dp(10));page.addView(stage,stageLp);
        builder=new BuilderView();builder.setParts(parts);stage.addView(builder,new FrameLayout.LayoutParams(-1,-1));
        TextView tag=text("3D LIVE PREVIEW",9,0xffb5cbe2,true);tag.setPadding(dp(11),dp(6),dp(11),dp(6));tag.setBackground(bg(0xcc142943,0xff35516d,9));
        FrameLayout.LayoutParams tagLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);tagLp.setMargins(dp(12),dp(12),0,0);stage.addView(tag,tagLp);
        TextView count=text(parts.size()+" PARTS",10,0xffc7d9ec,true);count.setPadding(dp(10),dp(6),dp(10),dp(6));count.setBackground(bg(0xcc142943,0,9));
        FrameLayout.LayoutParams countLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);countLp.setMargins(0,dp(12),dp(12),0);stage.addView(count,countLp);

        // Stack editor: select any placed component, then move it or remove it.
        LinearLayout stackHeader=new LinearLayout(this);stackHeader.setGravity(Gravity.CENTER_VERTICAL);stackHeader.setPadding(dp(18),0,dp(18),0);
        TextView stackLabel=text("VEHICLE STACK",10,0xffa8bfd8,true);stackHeader.addView(stackLabel,new LinearLayout.LayoutParams(0,dp(26),1));
        TextView stackHint=text("TOP → BOTTOM",9,0xff607e9e,true);stackHeader.addView(stackHint);page.addView(stackHeader);
        HorizontalScrollView stackScroll=new HorizontalScrollView(this);stackScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout stackRow=new LinearLayout(this);stackRow.setGravity(Gravity.CENTER_VERTICAL);stackRow.setPadding(dp(12),dp(2),dp(12),dp(6));
        for(int i=0;i<parts.size();i++){
            final int index=i;String part=parts.get(i);
            TextView chip=text((i+1)+"  "+part,9,selectedPart==i?Color.WHITE:0xffc4d5e6,true);
            chip.setPadding(dp(12),0,dp(12),0);chip.setBackground(bg(selectedPart==i?0xff245b91:0xff14253a,selectedPart==i?0xff69a9f6:0xff29425e,9));
            LinearLayout.LayoutParams chipLp=new LinearLayout.LayoutParams(-2,dp(34));chipLp.setMargins(0,0,dp(6),0);stackRow.addView(chip,chipLp);
            chip.setOnClickListener(v->{selectedPart=index;showBuilder();});
        }
        if(parts.isEmpty()){
            TextView empty=text("Add parts below to start your stack",9,0xff7189a3,false);stackRow.addView(empty,new LinearLayout.LayoutParams(-1,dp(34)));
        }
        stackScroll.addView(stackRow);page.addView(stackScroll,new LinearLayout.LayoutParams(-1,dp(42)));
        LinearLayout stackActions=new LinearLayout(this);stackActions.setGravity(Gravity.CENTER_VERTICAL);stackActions.setPadding(dp(12),0,dp(12),dp(7));
        TextView moveUp=text("MOVE UP",9,0xffdce8f5,true);moveUp.setBackground(bg(0xff18283b,0xff30465e,9));
        stackActions.addView(moveUp,new LinearLayout.LayoutParams(0,dp(32),1));
        TextView moveDown=text("MOVE DOWN",9,0xffdce8f5,true);moveDown.setBackground(bg(0xff18283b,0xff30465e,9));
        LinearLayout.LayoutParams downLp=new LinearLayout.LayoutParams(0,dp(32),1);downLp.setMargins(dp(6),0,0,0);stackActions.addView(moveDown,downLp);
        TextView removePart=text("REMOVE",9,0xffffc5bd,true);removePart.setBackground(bg(0xff35232a,0xff70404a,9));
        LinearLayout.LayoutParams removeLp=new LinearLayout.LayoutParams(0,dp(32),1);removeLp.setMargins(dp(6),0,0,0);stackActions.addView(removePart,removeLp);
        moveUp.setOnClickListener(v->{if(selectedPart>0&&selectedPart<parts.size()){Collections.swap(parts,selectedPart,selectedPart-1);selectedPart--;sync();showBuilder();}});
        moveDown.setOnClickListener(v->{if(selectedPart>=0&&selectedPart<parts.size()-1){Collections.swap(parts,selectedPart,selectedPart+1);selectedPart++;sync();showBuilder();}});
        removePart.setOnClickListener(v->{if(selectedPart>=0&&selectedPart<parts.size()){parts.remove(selectedPart);selectedPart=Math.min(selectedPart,parts.size()-1);sync();showBuilder();}});
        moveUp.setAlpha(selectedPart>0?1f:.38f);moveDown.setAlpha(selectedPart>=0&&selectedPart<parts.size()-1?1f:.38f);removePart.setAlpha(selectedPart>=0?1f:.38f);
        page.addView(stackActions);

        LinearLayout trayTitle=new LinearLayout(this);trayTitle.setGravity(Gravity.CENTER_VERTICAL);trayTitle.setPadding(dp(18),0,dp(18),0);
        TextView partsTitle=text("PARTS CATALOG",10,0xffa8bfd8,true);trayTitle.addView(partsTitle,new LinearLayout.LayoutParams(0,dp(28),1));
        TextView instruction=text("TAP TO ATTACH",9,0xff607e9e,true);trayTitle.addView(instruction);
        page.addView(trayTitle);
        HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tray=new LinearLayout(this);tray.setPadding(dp(12),dp(3),dp(12),dp(12));tray.setGravity(Gravity.CENTER_VERTICAL);
        String[][] items={{"COMMAND","CAPSULE"},{"TANK","FUEL TANK"},{"ENGINE","ENGINE"},{"BOOSTER","BOOSTER"},{"NOSE","NOSE"},{"FINS","FINS"},{"SEPARATOR","DECOUPLER"}};
        for(String[] item:items){
            LinearLayout tile=new LinearLayout(this);tile.setOrientation(LinearLayout.VERTICAL);tile.setGravity(Gravity.CENTER);
            tile.setBackground(bg(0xff14253a,0xff29425e,12));
            LinearLayout.LayoutParams tileLp=new LinearLayout.LayoutParams(dp(96),dp(66));tileLp.setMargins(0,0,dp(8),0);tray.addView(tile,tileLp);
            TextView glyph=text(item[0].equals("ENGINE")?"◉":item[0].equals("CAPSULE")?"◒":item[0].equals("FINS")?"⌁":item[0].equals("NOSE")?"△":item[0].equals("SEPARATOR")?"⊞":"▤",20,0xff8fc5ed,true);
            tile.addView(glyph,new LinearLayout.LayoutParams(-1,dp(34)));
            TextView name=text(item[0],9,0xffdce8f5,true);tile.addView(name);
            tile.setOnClickListener(v->{parts.add(item[1]);selectedPart=parts.size()-1;sync();showBuilder();});
        }
        scroll.addView(tray);page.addView(scroll,new LinearLayout.LayoutParams(-1,dp(82)));

        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);actions.setPadding(dp(12),dp(8),dp(12),dp(10));actions.setBackgroundColor(0xff0c1727);
        TextView undo=text("UNDO",10,0xffd3e2f1,true);undo.setBackground(bg(0xff18283b,0xff30465e,11));
        actions.addView(undo,new LinearLayout.LayoutParams(dp(72),dp(46)));
        undo.setOnClickListener(v->{if(!parts.isEmpty()){parts.remove(parts.size()-1);selectedPart=Math.min(selectedPart,parts.size()-1);sync();showBuilder();}});
        TextView clear=text("CLEAR",10,0xffb7c8da,true);LinearLayout.LayoutParams clearLp=new LinearLayout.LayoutParams(dp(72),dp(46));clearLp.setMargins(dp(7),0,0,0);actions.addView(clear,clearLp);
        clear.setBackground(bg(0xff18283b,0xff30465e,11));clear.setOnClickListener(v->{parts.clear();selectedPart=-1;sync();showBuilder();});
        TextView spacer=text("VEHICLE DESIGN",9,0xff607e9e,true);actions.addView(spacer,new LinearLayout.LayoutParams(0,dp(46),1));
        TextView launch=text("LAUNCH  ↗",12,Color.WHITE,true);launch.setBackground(bg(0xff2475d8,0xff4a9cff,11));
        actions.addView(launch,new LinearLayout.LayoutParams(dp(126),dp(46)));launch.setOnClickListener(v->showFlight());
        page.addView(actions);
        setContentView(root);
    }

    private void showFlight(){
        if(builder!=null)builder.onPause();
        flight=true;root=new FrameLayout(this);game=new OrbitView(this,parts);root.addView(game);
        TextView hud=text("ORBIT  /  FLIGHT TEST\nDRAG TO STEER  •  HOLD THRUST",11,Color.WHITE,true);hud.setPadding(dp(18),dp(16),dp(18),dp(16));
        root.addView(hud,new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT));
        TextView thrust=text("▲\nTHRUST",12,Color.WHITE,true);thrust.setBackground(bg(0xaa246dd0,0xff69a9f6,14));
        FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(dp(112),dp(84),Gravity.RIGHT|Gravity.BOTTOM);tp.setMargins(0,0,dp(22),dp(22));root.addView(thrust,tp);
        thrust.setOnTouchListener((v,e)->{game.setThrust(e.getAction()!=MotionEvent.ACTION_UP&&e.getAction()!=MotionEvent.ACTION_CANCEL);return true;});
        TextView back=text("←  WORKSHOP",10,Color.WHITE,true);back.setPadding(dp(12),0,dp(12),0);back.setBackground(bg(0xaa172943,0xff3d5874,12));
        FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-2,dp(46),Gravity.BOTTOM|Gravity.LEFT);bp.setMargins(dp(20),0,0,dp(22));root.addView(back,bp);
        back.setOnClickListener(v->{if(game!=null)game.onPause();showBuilder();});
        root.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_MOVE)game.steer(e.getX()/root.getWidth()-.5f,e.getY()/root.getHeight()-.5f);return true;});
        setContentView(root);
    }

    private class BuilderView extends android.opengl.GLSurfaceView {
        private final BuilderRenderer renderer;
        private float lastX,lastY,lastSpan;
        BuilderView(){super(MainActivity.this);setEGLContextClientVersion(2);renderer=new BuilderRenderer();setRenderer(renderer);setRenderMode(RENDERMODE_CONTINUOUSLY);}
        void setParts(List<String> value){renderer.setParts(value);}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getPointerCount()==1){
                if(e.getAction()==MotionEvent.ACTION_DOWN){lastX=e.getX();lastY=e.getY();return true;}
                if(e.getAction()==MotionEvent.ACTION_MOVE){renderer.orbit(e.getX()-lastX,e.getY()-lastY);lastX=e.getX();lastY=e.getY();return true;}
            } else if(e.getPointerCount()>=2){
                float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1),span=(float)Math.sqrt(dx*dx+dy*dy);
                if(e.getAction()==MotionEvent.ACTION_MOVE){if(lastSpan>0)renderer.zoom((lastSpan-span)*.012f);lastSpan=span;return true;}
                if(e.getAction()==MotionEvent.ACTION_POINTER_DOWN){lastSpan=span;return true;}
            }
            if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)lastSpan=0;
            return true;
        }
    }
    @Override protected void onResume(){super.onResume();if(game!=null&&flight)game.onResume();if(builder!=null&&!flight)builder.onResume();}
    @Override protected void onPause(){if(game!=null)game.onPause();if(builder!=null)builder.onPause();super.onPause();}
}