package com.orbit.spaceflight;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.util.ArrayList;
import java.util.List;

public class OrbitView extends GLSurfaceView {
    private final OrbitRenderer renderer;
    public OrbitView(Context context) { this(context,new ArrayList<String>()); }
    public OrbitView(Context context,List<String> parts) {
        super(context);
        setEGLContextClientVersion(2);
        renderer = new OrbitRenderer(parts);
        setRenderer(renderer);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }
    public void steer(float x,float y){renderer.steer(x,y);}
    public void setThrust(boolean on){renderer.setThrust(on);}
    public boolean stage(){return renderer.stage();}
    public float getAltitude(){return renderer.getAltitude();}
    public float getSpeed(){return renderer.getSpeed();}
    public float getFuel(){return renderer.getFuel();}
}
