package com.orbit.spaceflight;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Procedural OpenGL rocket workshop preview. */
public final class BuilderRenderer implements GLSurfaceView.Renderer {
    private final float[] projection=new float[16], view=new float[16], vp=new float[16], model=new float[16], mvp=new float[16];
    private int program, positionHandle, colorHandle, matrixHandle;
    private FloatBuffer cylinder, cone, sphere, grid, fin, stars;
    private int cylinderCount, coneCount, sphereCount, gridCount, starCount;
    private volatile ArrayList<String> parts=new ArrayList<>();
    private volatile float orbitX=-12f, orbitY=22f, zoom=7.4f;
    private volatile boolean showcase=false;

    public void setParts(List<String> value){parts=new ArrayList<>(value);}
    public void setShowcase(boolean value){showcase=value;orbitX=-8f;zoom=value?8.8f:7.4f;}
    public void orbit(float dx,float dy){orbitY+=dx*.55f;orbitX=Math.max(-55f,Math.min(55f,orbitX+dy*.45f));}
    public void zoom(float d){zoom=Math.max(4.5f,Math.min(12f,zoom+d));}

    @Override public void onSurfaceCreated(GL10 gl,EGLConfig config){
        GLES20.glClearColor(.018f,.031f,.058f,1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        String vs="attribute vec3 aPosition; uniform mat4 uMVP; varying vec3 vNormal; void main(){vNormal=normalize(vec3(aPosition.x,aPosition.y*.32,aPosition.z));gl_PointSize=2.0;gl_Position=uMVP*vec4(aPosition,1.0);}";
        String fs="precision mediump float; uniform vec4 uColor; varying vec3 vNormal; void main(){vec3 n=normalize(vNormal);vec3 l=normalize(vec3(-.48,.72,.62));float d=max(dot(n,l),0.0);float s=pow(max(dot(reflect(-l,n),vec3(0.0,0.0,1.0)),0.0),20.0)*.24;vec3 base=uColor.rgb*(.30+.70*d);gl_FragColor=vec4(base+vec3(s),uColor.a);}";
        int v=shader(GLES20.GL_VERTEX_SHADER,vs), f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
        program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);
        positionHandle=GLES20.glGetAttribLocation(program,"aPosition");
        colorHandle=GLES20.glGetUniformLocation(program,"uColor");
        matrixHandle=GLES20.glGetUniformLocation(program,"uMVP");
        cylinder=buffer(makeCylinder(48));cylinderCount=48*12;
        cone=buffer(makeCone(48));coneCount=48*6;
        sphere=buffer(makeSphere(28,18));sphereCount=28*18*6;
        grid=buffer(makeGrid());gridCount=41*4;
        stars=buffer(makeStars(260));starCount=260;
        fin=buffer(makeFin());
    }
    private int shader(int type,String source){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,source);GLES20.glCompileShader(s);return s;}
    private FloatBuffer buffer(float[] data){FloatBuffer b=ByteBuffer.allocateDirect(data.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();b.put(data).position(0);return b;}
    // Closed meshes: side walls plus top and bottom faces prevent the open-shell gaps
    // that were visible around stacked tanks and engine sections.
    private float[] makeCylinder(int n){
        float[] out=new float[n*36];int k=0;
        for(int i=0;i<n;i++){
            double a=2*Math.PI*i/n,b=2*Math.PI*(i+1)/n;
            float x0=(float)Math.cos(a),z0=(float)Math.sin(a),x1=(float)Math.cos(b),z1=(float)Math.sin(b);
            float[] q={x0,-1,z0,x1,-1,z1,x1,1,z1,x0,-1,z0,x1,1,z1,x0,1,z0,
                       0,-1,0,x1,-1,z1,x0,-1,z0,
                       0,1,0,x0,1,z0,x1,1,z1};
            for(float value:q)out[k++]=value;
        }
        return out;
    }
    private float[] makeCone(int n){
        float[] out=new float[n*18];int k=0;
        for(int i=0;i<n;i++){
            double a=2*Math.PI*i/n,b=2*Math.PI*(i+1)/n;
            float x0=(float)Math.cos(a),z0=(float)Math.sin(a),x1=(float)Math.cos(b),z1=(float)Math.sin(b);
            float[] q={0,1,0,x0,-1,z0,x1,-1,z1, 0,-1,0,x1,-1,z1,x0,-1,z0};
            for(float value:q)out[k++]=value;
        }
        return out;
    }
    private float[] makeSphere(int sl,int st){
        float[] out=new float[sl*st*18];int k=0;
        for(int y=0;y<st;y++)for(int x=0;x<sl;x++){
            float[] a=point(x,y,sl,st),b=point(x+1,y,sl,st),c=point(x,y+1,sl,st),d=point(x+1,y+1,sl,st);
            float[] q={a[0],a[1],a[2],c[0],c[1],c[2],b[0],b[1],b[2],b[0],b[1],b[2],c[0],c[1],c[2],d[0],d[1],d[2]};
            for(float f:q)out[k++]=f;
        }return out;
    }
    private float[] point(int x,int y,int sl,int st){double a=2*Math.PI*x/sl,b=Math.PI*y/st;return new float[]{(float)(Math.sin(b)*Math.cos(a)),(float)Math.cos(b),(float)(Math.sin(b)*Math.sin(a))};}
    private float[] makeFin(){return new float[]{-.08f,0,0,-.08f,0,-.58f,-.08f,.72f,-.35f,.08f,0,0,.08f,.72f,-.35f,.08f,0,-.58f,-.08f,0,0,-.08f,0,-.58f,.08f,0,-.58f,-.08f,0,0,.08f,0,-.58f,.08f,0,0,-.08f,0,-.58f,-.08f,.72f,-.35f,.08f,.72f,-.35f,-.08f,0,-.58f,.08f,.72f,-.35f,.08f,0,-.58f,-.08f,.72f,-.35f,-.08f,0,0,.08f,0,0,-.08f,.72f,-.35f,.08f,0,0,.08f,.72f,-.35f};}
    private float[] makeStars(int count){Random random=new Random(42);float[] out=new float[count*3];for(int i=0;i<count;i++){out[i*3]=(random.nextFloat()-.5f)*14f;out[i*3+1]=(random.nextFloat()-.5f)*9f;out[i*3+2]=-3f-random.nextFloat()*10f;}return out;}
    private float[] makeGrid(){
        float[] out=new float[41*12];int k=0;
        for(int i=-20;i<=20;i++){
            out[k++]=i*.25f;out[k++]=-1.32f;out[k++]=-5;out[k++]=i*.25f;out[k++]=-1.32f;out[k++]=5;
            out[k++]=-5;out[k++]=-1.32f;out[k++]=i*.25f;out[k++]=5;out[k++]=-1.32f;out[k++]=i*.25f;
        }return out;
    }
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,38,(float)w/Math.max(1,h),.1f,60f);}
    @Override public void onDrawFrame(GL10 gl){
        if(showcase)orbitY+=0.10f;
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        Matrix.setLookAtM(view,0,0,2.1f,zoom,0,0,0,0,1,0);
        Matrix.rotateM(view,0,orbitX,1,0,0);Matrix.rotateM(view,0,orbitY,0,1,0);
        Matrix.multiplyMM(vp,0,projection,0,view,0);
        Matrix.setIdentityM(model,0);
        drawRaw(stars,starCount,GLES20.GL_POINTS,0xff7d9ab9);
        if(showcase){
            // A distant blue world gives the title screen a proper space-scene backdrop.
            drawAt(sphere,sphereCount,2.25f,-.95f,-4.8f,1.72f,1.72f,1.72f,0xff183c66);
            drawAt(sphere,sphereCount,2.18f,-.88f,-4.88f,1.63f,1.63f,1.63f,0xff3976a8);
            drawAt(sphere,sphereCount,2.05f,-.76f,-4.96f,1.54f,1.54f,1.54f,0xff244d78);
        }else{
            drawRaw(grid,gridCount,GLES20.GL_LINES,0xff243c55);
        }
        ArrayList<String> snapshot=parts;
        float y=-1.05f;
        for(int i=snapshot.size()-1;i>=0;i--){
            String part=snapshot.get(i);
            if("STAGE".equals(part))continue;
            float h=height(part),r=radius(part),cy=y+h*.5f;
            if(part.equals("CAPSULE")){
                draw(sphere,sphereCount,cy,r,h*.56f,0xffdce5ec);
                drawAt(sphere,sphereCount,0,cy+h*.18f,.315f,.11f,.075f,.045f,0xff17344c);
                drawAt(sphere,sphereCount,0,cy+h*.18f,.382f,.045f,.035f,.025f,0xff77b9d8);
                draw(cylinder,cylinderCount,cy-h*.34f,r*1.03f,.035f,0xff9aaab7);
            }else if(part.equals("NOSE")){
                draw(cone,coneCount,cy,r,h*.5f,0xffdbe3e9);
                draw(cylinder,cylinderCount,cy-h*.43f,r*1.02f,.035f,0xffd28a43);
            }else if(part.equals("ENGINE")){
                // Layered turbopump housing, thermal skirt and a flared bell nozzle.
                draw(cylinder,cylinderCount,cy+h*.25f,r*.76f,h*.22f,0xff687987);
                draw(cylinder,cylinderCount,cy+h*.04f,r*.84f,.055f,0xffb5c0c8);
                draw(cylinder,cylinderCount,cy-h*.08f,r*.78f,h*.16f,0xff465967);
                Matrix.setIdentityM(model,0);Matrix.translateM(model,0,0,cy-h*.31f,0);
                Matrix.rotateM(model,0,180,1,0,0);Matrix.scaleM(model,0,r*.78f,h*.27f,r*.78f);
                drawRaw(cone,coneCount,GLES20.GL_TRIANGLES,0xffbd7540);
                draw(cylinder,cylinderCount,cy-h*.46f,r*.72f,.045f,0xff263746);
                draw(cylinder,cylinderCount,cy-h*.40f,r*.79f,.035f,0xffd49a5b);
            }else if(part.equals("BOOSTER")){
                drawAt(cylinder,cylinderCount,-.50f,cy,0,r*.47f,h*.5f,r*.47f,0xff8a9baa);
                drawAt(cylinder,cylinderCount,.50f,cy,0,r*.47f,h*.5f,r*.47f,0xff8a9baa);
                drawAt(cone,coneCount,-.50f,cy+h*.47f,0,r*.47f,h*.20f,r*.47f,0xffb7c4ce);
                drawAt(cone,coneCount,.50f,cy+h*.47f,0,r*.47f,h*.20f,r*.47f,0xffb7c4ce);
            }else{
                int body=part.equals("DECOUPLER")?0xff66798a:0xffc6d0d8;
                draw(cylinder,cylinderCount,cy,r,h*.5f,body);
                if(part.equals("FUEL TANK")){
                    // Rounded tank shoulders and two raised orange interstage bands.
                    drawAt(sphere,sphereCount,0,cy-h*.47f,0,r*.98f,.10f,r*.98f,0xffaebbc5);
                    drawAt(sphere,sphereCount,0,cy+h*.47f,0,r*.98f,.10f,r*.98f,0xffd7dfe5);
                    draw(cylinder,cylinderCount,cy-h*.37f,r*1.035f,.035f,0xffe18e43);
                    draw(cylinder,cylinderCount,cy+h*.37f,r*1.035f,.035f,0xffe18e43);
                    draw(cylinder,cylinderCount,cy,r*1.008f,.012f,0xff8e9ba8);
                    for(int panel=0;panel<4;panel++){
                        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,0,cy,0);
                        Matrix.rotateM(model,0,panel*90,0,1,0);
                        Matrix.translateM(model,0,r*.995f,0,0);
                        Matrix.scaleM(model,0,.012f,h*.34f,.012f);
                        drawRaw(cylinder,cylinderCount,GLES20.GL_TRIANGLES,0xff8293a1);
                    }
                }
                if(part.equals("DECOUPLER"))draw(cylinder,cylinderCount,cy,r*1.12f,.045f,0xffd18a42);
                if(part.equals("FINS")){
                    for(int f=0;f<4;f++){
                        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,0,cy-h*.35f,0);
                        Matrix.rotateM(model,0,f*90,0,1,0);Matrix.scaleM(model,0,r*1.7f,h*.65f,r*.35f);
                        drawRaw(fin,24,GLES20.GL_TRIANGLES,0xffaebdca);
                    }
                }
            }
            y+=h+.035f;
        }
        if(snapshot.isEmpty())draw(sphere,sphereCount,0,.35f,.5f,0xff50677e);
    }
    private float height(String p){if(p.equals("CAPSULE"))return .72f;if(p.equals("NOSE"))return .48f;if(p.equals("ENGINE"))return .42f;if(p.equals("BOOSTER"))return 1.1f;if(p.equals("FINS"))return .16f;if(p.equals("DECOUPLER"))return .13f;return 1f;}
    private float radius(String p){if(p.equals("CAPSULE"))return .38f;if(p.equals("NOSE"))return .32f;if(p.equals("ENGINE"))return .27f;if(p.equals("BOOSTER"))return .43f;if(p.equals("FINS"))return .34f;if(p.equals("DECOUPLER"))return .34f;return .34f;}
    private void draw(FloatBuffer b,int count,float y,float sx,float sy,int c){drawAt(b,count,0,y,0,sx,sy,sx,c);}
    private void drawAt(FloatBuffer b,int count,float x,float y,float z,float sx,float sy,float sz,int c){
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.scaleM(model,0,sx,sy,sz);drawRaw(b,count,GLES20.GL_TRIANGLES,c);
    }
    private void drawRaw(FloatBuffer b,int count,int mode,int c){
        Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(matrixHandle,1,false,mvp,0);
        GLES20.glUniform4f(colorHandle,((c>>16)&255)/255f,((c>>8)&255)/255f,(c&255)/255f,1);
        GLES20.glEnableVertexAttribArray(positionHandle);GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,12,b);
        GLES20.glDrawArrays(mode,0,count);GLES20.glDisableVertexAttribArray(positionHandle);
    }
}
