package com.orbit.spaceflight;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private OrbitView game;
    private float downX, downY;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        FrameLayout root = new FrameLayout(this);
        game = new OrbitView(this);
        root.addView(game);
        TextView hud = new TextView(this);
        hud.setText("ORBIT   /   FLIGHT TEST 01\nDRAG TO STEER     •     HOLD TO THRUST");
        hud.setTextColor(Color.WHITE);
        hud.setTextSize(12);
        hud.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hud.setPadding(28, 22, 28, 22);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT);
        root.addView(hud, hp);
        TextView thrust = new TextView(this);
        thrust.setText("▲\nTHRUST");
        thrust.setGravity(Gravity.CENTER);
        thrust.setTextColor(Color.WHITE);
        thrust.setTextSize(12);
        thrust.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        thrust.setBackgroundColor(0x553B82F6);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(112, 88, Gravity.RIGHT | Gravity.BOTTOM);
        tp.setMargins(0,0,28,28);
        root.addView(thrust,tp);
        thrust.setOnTouchListener((v,e)->{ game.setThrust(e.getAction()!=MotionEvent.ACTION_UP && e.getAction()!=MotionEvent.ACTION_CANCEL); return true; });
        root.setOnTouchListener((v,e)->{
            if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE){game.steer((e.getX()-downX)/Math.max(1,root.getWidth()),(e.getY()-downY)/Math.max(1,root.getHeight()));downX=e.getX();downY=e.getY();return true;}
            return true;
        });
        setContentView(root);
    }
    @Override protected void onResume(){super.onResume();if(game!=null)game.onResume();}
    @Override protected void onPause(){if(game!=null)game.onPause();super.onPause();}
}
