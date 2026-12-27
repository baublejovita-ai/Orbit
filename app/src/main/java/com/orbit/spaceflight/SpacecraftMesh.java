package com.orbit.spaceflight;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import java.util.ArrayList;\nimport java.util.List;\nimport java.util.Arrays;

/** Procedural UV-mapped spacecraft mesh plus a generated aerospace surface texture. */
public final class SpacecraftMesh {
    private static final ArrayList<Float> V=new ArrayList<>();
    private SpacecraftMesh(){}
    private static float[] p(float x,float y,float z,float u,float v){return new float[]{x,y,z,u,v};}
    private static void add(float[] a){for(float f:a)V.add(f);}
    private static void tri(float[] a,float[] b,float[] c){add(a);add(b);add(c);}
    private static void quad(float[] a,float[] b,float[] c,float[] d){tri(a,b,c);tri(a,c,d);}

    public static float[] build(){return build(Arrays.asList("NOSE","CAPSULE","FUEL TANK","FUEL TANK","ENGINE"));}
    public static float[] build(List<String> selected){
        V.clear();
        List<String> parts=selected==null||selected.isEmpty()?Arrays.asList("NOSE","CAPSULE","FUEL TANK","FUEL TANK","ENGINE"):selected;
        float y=-1.05f;
        for(int i=parts.size()-1;i>=0;i--){
            String part=parts.get(i);if("STAGE".equals(part))continue;
            float h=part.equals("CAPSULE")?.52f:part.equals("NOSE")?.45f:part.equals("ENGINE")?.45f:part.equals("DECOUPLER")?.14f:part.equals("FINS")?.18f:part.equals("BOOSTER")?.88f:.75f;
            float r=part.equals("CAPSULE")?.20f:part.equals("NOSE")?.20f:part.equals("ENGINE")?.15f:part.equals("BOOSTER")?.09f:.205f;
            if(part.equals("CAPSULE")){
                ellipsoid(0,y+h*.52f,0,r,h*.48f,r,24,14,.12f,.40f);
                ellipsoid(0,y+h*.56f,.175f,.07f,.055f,.025f,18,10,.78f,.94f);
            }else if(part.equals("NOSE")){
                rocketCone(y,y+h,r,32,.56f,.76f);
                rocketTube(y,y+.035f,r*1.03f,32,.82f,.86f);
            }else if(part.equals("ENGINE")){
                rocketTube(y+.10f,y+h*.75f,r*.78f,28,.25f,.40f);
                rocketCone(y,y+.31f,r*.68f,28,.40f,.48f);
                rocketTube(y+.04f,y+.08f,r*.80f,28,.62f,.68f);
            }else if(part.equals("BOOSTER")){
                for(int side=-1;side<=1;side+=2){
                    rocketTube(y,y+h*.86f,r,20,.18f,.42f,side*.30f);
                    rocketCone(y+h*.86f,y+h,r,20,.42f,.55f,side*.30f);
                }
            }else if(part.equals("FINS")){
                for(int f=0;f<4;f++)rocketFinAt(y,f*(float)Math.PI/2);
            }else{
                rocketTube(y,y+h,r,32,.05f,.43f);
                if(part.equals("FUEL TANK")){
                    rocketTube(y+.035f,y+.075f,r*1.04f,32,.82f,.86f);
                    rocketTube(y+h-.075f,y+h-.035f,r*1.04f,32,.87f,.91f);
                    rocketTube(y+h*.5f,y+h*.5f+.012f,r*1.01f,32,.92f,.96f);
                }
                if(part.equals("DECOUPLER"))rocketTube(y+h*.42f,y+h*.58f,r*1.12f,32,.62f,.68f);
            }
            y+=h+.025f;
        }
        return toArray();
    }
    private static float[] toArray(){float[] out=new float[V.size()];for(int i=0;i<out.length;i++)out[i]=V.get(i);return out;}
    private static void rocketTube(float y0,float y1,float r,int sides,float v0,float v1){rocketTube(y0,y1,r,sides,v0,v1,0);}
    private static void rocketTube(float y0,float y1,float r,int sides,float v0,float v1,float offsetX){
        for(int i=0;i<sides;i++){double a=2*Math.PI*i/sides,b=2*Math.PI*(i+1)/sides;
            float[] p0=p(offsetX+(float)Math.cos(a)*r,y0,(float)Math.sin(a)*r,i/(float)sides,v0);
            float[] p1=p(offsetX+(float)Math.cos(b)*r,y0,(float)Math.sin(b)*r,(i+1)/(float)sides,v0);
            float[] p2=p(offsetX+(float)Math.cos(b)*r,y1,(float)Math.sin(b)*r,(i+1)/(float)sides,v1);
            float[] p3=p(offsetX+(float)Math.cos(a)*r,y1,(float)Math.sin(a)*r,i/(float)sides,v1);
            quad(p0,p1,p2,p3);
        }
    }
    private static void rocketCone(float baseY,float tipY,float r,int sides,float v0,float v1){rocketCone(baseY,tipY,r,sides,v0,v1,0);}
    private static void rocketCone(float baseY,float tipY,float r,int sides,float v0,float v1,float offsetX){
        for(int i=0;i<sides;i++){double a=2*Math.PI*i/sides,b=2*Math.PI*(i+1)/sides;
            tri(p(offsetX+(float)Math.cos(a)*r,baseY,(float)Math.sin(a)*r,i/(float)sides,v0),
                p(offsetX+(float)Math.cos(b)*r,baseY,(float)Math.sin(b)*r,(i+1)/(float)sides,v0),
                p(offsetX,tipY,0,(i+.5f)/sides,v1));
        }
    }
    private static void rocketFin(float angle){rocketFinAt(-.48f,angle);}\n    private static void rocketFinAt(float baseY,float angle){
        float ca=(float)Math.cos(angle),sa=(float)Math.sin(angle);
        float[][] q={{.14f,baseY,-.08f},{.34f,baseY-.30f,-.18f},{.20f,baseY+.14f,-.10f}};
        float[][] v=new float[3][3];
        for(int i=0;i<3;i++){float x=q[i][0],z=q[i][2];v[i][0]=x*ca-z*sa;v[i][1]=q[i][1];v[i][2]=x*sa+z*ca;}
        tri(p(v[0][0],v[0][1],v[0][2],.04f,.20f),p(v[1][0],v[1][1],v[1][2],.24f,.20f),p(v[2][0],v[2][1],v[2][2],.12f,.45f));
        tri(p(v[0][0],v[0][1]-.035f,v[0][2],.04f,.20f),p(v[2][0],v[2][1]-.035f,v[2][2],.12f,.45f),p(v[1][0],v[1][1]-.035f,v[1][2],.24f,.20f));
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