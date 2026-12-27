package com.orbit.spaceflight;

import android.content.Context;
import android.opengl.GLSurfaceView;

public class OrbitView extends GLSurfaceView {
    private final OrbitRenderer renderer;
    public OrbitView(Context context) {
        super(context);
        setEGLContextClientVersion(2);
        renderer = new OrbitRenderer();
        setRenderer(renderer);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }
    public void steer(float x,float y){renderer.steer(x,y);}
    public void setThrust(boolean on){renderer.setThrust(on);}
}
