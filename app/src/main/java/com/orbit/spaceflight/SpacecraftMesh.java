package com.orbit.spaceflight;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import java.util.ArrayList;

/** Procedural UV-mapped spacecraft mesh plus a generated aerospace surface texture. */
public final class SpacecraftMesh {
    private static final ArrayList<Float> V=new ArrayList<>();
    private SpacecraftMesh(){}
    private static float[] p(float x,float y,float z,float u,float v){return new float[]{x,y,z,u,v};}
    private static void add(float[] a){for(float f:a)V.add(f);}
    private static void tri(float[] a,float[] b,float[] c){add(a);add(b);add(c);}
    private static void quad(float[] a,float[] b,float[] c,float[] d){tri(a,b,c);tri(a,c,d);}

    public static float[] build(){
        V.clear();
        // Elliptical multi-ring fuselage, nose points forward (+Z).
        float[] z={-.78f,-.61f,-.35f,-.02f,.30f,.55f,.76f};
        float[] rx={.17f,.22f,.24f,.22f,.17f,.10f,.012f};
        float[] ry={.14f,.17f,.18f,.17f,.13f,.08f,.012f};
        int sides=24;
        for(int r=0;r<z.length-1;r++)for(int s=0;s<sides;s++){
            double a=2*Math.PI*s/sides,b=2*Math.PI*(s+1)/sides;
            float[] a0=p((float)Math.cos(a)*rx[r],(float)Math.sin(a)*ry[r],z[r],s/(float)sides,r*.15f);
            float[] b0=p((float)Math.cos(b)*rx[r],(float)Math.sin(b)*ry[r],z[r],(s+1)/(float)sides,r*.15f);
            float[] a1=p((float)Math.cos(a)*rx[r+1],(float)Math.sin(a)*ry[r+1],z[r+1],s/(float)sides,(r+1)*.15f);
            float[] b1=p((float)Math.cos(b)*rx[r+1],(float)Math.sin(b)*ry[r+1],z[r+1],(s+1)/(float)sides,(r+1)*.15f);
            quad(a0,b0,b1,a1);
        }
        wing(-1);wing(1);fin(-1);fin(1);
        ellipsoid(0,.145f,.22f,.105f,.045f,.22f,20,10,.50f,.82f);
        cylinder(-.115f,-.025f,-.69f,.073f,.28f,18);cylinder(.115f,-.025f,-.69f,.073f,.28f,18);
        ellipsoid(0,.18f,-.20f,.035f,.025f,.12f,12,8,.12f,.96f);
        float[] out=new float[V.size()];for(int i=0;i<out.length;i++)out[i]=V.get(i);return out;
    }
    private static void wing(int side){
        float s=side;
        float[][] t={{s*.13f,.015f,-.40f},{s*.88f,-.025f,-.54f},{s*.58f,-.015f,.18f},{s*.22f,.035f,.30f}};
        float[][] b={{s*.13f,-.045f,-.40f},{s*.88f,-.075f,-.54f},{s*.58f,-.055f,.18f},{s*.22f,-.005f,.30f}};
        quad(p(t[0][0],t[0][1],t[0][2],0,.25f),p(t[1][0],t[1][1],t[1][2],1,.25f),p(t[2][0],t[2][1],t[2][2],1,.48f),p(t[3][0],t[3][1],t[3][2],0,.48f));
        quad(p(b[3][0],b[3][1],b[3][2],0,.48f),p(b[2][0],b[2][1],b[2][2],1,.48f),p(b[1][0],b[1][1],b[1][2],1,.25f),p(b[0][0],b[0][1],b[0][2],0,.25f));
        for(int i=0;i<4;i++){int j=(i+1)%4;quad(p(t[i][0],t[i][1],t[i][2],.1f,.1f),p(t[j][0],t[j][1],t[j][2],.9f,.1f),p(b[j][0],b[j][1],b[j][2],.9f,.9f),p(b[i][0],b[i][1],b[i][2],.1f,.9f));}
    }
    private static void fin(int side){
        float s=side;
        float[] a=p(s*.13f,.02f,-.48f,.05f,.50f),b=p(s*.31f,.31f,-.67f,.55f,.50f),c=p(s*.18f,.035f,-.18f,.55f,.72f);
        tri(a,b,c);tri(p(a[0],-.025f,a[2],.05f,.50f),p(c[0],-.025f,c[2],.55f,.72f),b);
    }
    private static void ellipsoid(float cx,float cy,float cz,float rx,float ry,float rz,int slices,int stacks,float v0,float v1){
        for(int y=0;y<stacks;y++)for(int x=0;x<slices;x++){
            quad(ell(cx,cy,cz,rx,ry,rz,x,y,slices,stacks,v0,v1),ell(cx,cy,cz,rx,ry,rz,x,y+1,slices,stacks,v0,v1),ell(cx,cy,cz,rx,ry,rz,x+1,y+1,slices,stacks,v0,v1),ell(cx,cy,cz,rx,ry,rz,x+1,y,slices,stacks,v0,v1));
        }
    }
    private static float[] ell(float cx,float cy,float cz,float rx,float ry,float rz,int x,int y,int sl,int st,float v0,float v1){
        double a=2*Math.PI*x/sl,b=Math.PI*y/st;
        return p(cx+rx*(float)Math.sin(b)*(float)Math.cos(a),cy+ry*(float)Math.cos(b),cz+rz*(float)Math.sin(b)*(float)Math.sin(a),x/(float)sl,v0+(v1-v0)*y/st);
    }
    private static void cylinder(float x,float y,float z,float r,float len,int n){
        for(int i=0;i<n;i++){double a=2*Math.PI*i/n,b=2*Math.PI*(i+1)/n;float x0=x+r*(float)Math.cos(a),y0=y+r*(float)Math.sin(a),x1=x+r*(float)Math.cos(b),y1=y+r*(float)Math.sin(b);
            quad(p(x0,y0,z,.1f,.05f),p(x1,y1,z,.9f,.05f),p(x1,y1,z-len,.9f,.20f),p(x0,y0,z-len,.1f,.20f));}
    }

    /** Procedural 512px aerospace albedo map: ceramic, graphite, titanium and orange service markings. */
    public static Bitmap createTexture(){
        Bitmap bm=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bm);c.drawColor(Color.rgb(190,195,198));Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.rgb(218,220,216));c.drawRect(0,0,512,250,p);
        p.setColor(Color.rgb(52,61,70));c.drawRect(0,250,512,350,p);
        p.setColor(Color.rgb(130,143,151));c.drawRect(0,350,512,512,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(Color.rgb(115,125,128));
        for(int x=12;x<512;x+=32)c.drawLine(x,0,x,512,p);
        for(int y=12;y<512;y+=32)c.drawLine(0,y,512,y,p);
        p.setStrokeWidth(1);p.setColor(Color.rgb(235,237,232));
        for(int x=16;x<512;x+=32)for(int y=16;y<512;y+=32)c.drawCircle(x,y,2,p);
        p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(225,126,42));c.drawRect(8,238,504,245,p);c.drawRect(8,356,504,362,p);
        p.setColor(Color.rgb(35,43,50));c.drawRect(24,72,148,106,p);c.drawRect(364,72,488,106,p);
        p.setColor(Color.rgb(220,225,225));c.drawRect(28,76,144,102,p);c.drawRect(368,76,484,102,p);
        p.setColor(Color.rgb(42,52,60));c.drawRect(24,390,488,430,p);p.setColor(Color.rgb(205,211,211));p.setStrokeWidth(2);
        for(int x=32;x<488;x+=24)c.drawLine(x,394,x,426,p);
        p.setColor(Color.rgb(30,39,47));for(int i=0;i<12;i++){int x=20+i*40;c.drawCircle(x,30,3,p);c.drawCircle(x,470,3,p);}
        return bm;
    }
}