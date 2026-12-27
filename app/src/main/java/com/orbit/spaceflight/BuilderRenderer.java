package com.orbit.spaceflight;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Lightweight procedural 3D vehicle workshop renderer. */
public final class BuilderRenderer implements GLSurfaceView.Renderer {
    private final float[] projection=new float[16],view=new float[16],vp=new float[16],model=new float[16],mvp=new float[16];
    private int program,pos,color,matrix;
    private FloatBuffer cylinder,cone,sphere,grid,fin;
    private int cylinderCount,coneCount,sphereCount,gridCount,finCount;
    private volatile ArrayList<String> parts=new ArrayList<>();
    private volatile float orbitX=-18f,orbitY=24f,zoom=7.5f;

    public void setParts(List<String> value){parts=new ArrayList<>(value);}
    public void orbit(float dx,float dy){orbitY+=dx*.55f;orbitX=Math.max(-65,Math.min(65,orbitX+dy*.45f));}
    public void zoom(float d){zoom=Math.max(4.5f,Math.min(12f,zoom+d));}

    @Override public void onSurfaceCreated(GL10 gl,EGLConfig config){
        GLES20.glClearColor(.018f,.031f,.058f,1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);GLES20.glDisable(GLES20.GL_CULL_FACE);
        String vs="attribute vec3 aPosition; uniform mat4 uMVP; uniform mat4 uModel; varying vec3 vN; varying vec3 vP; void main(){vN=mat3(uModel)*aPosition;vP=aPosition;gl_Position=uMVP*vec4(aPosition,1.0);}";
        String fs="precision mediump float; uniform vec4 uColor; varying vec3 vN; void main(){vec3 n=normalize(vN);float l=.38+.62*max(dot(n,normalize(vec3(-.4,.8,.55))),0.0);gl_FragColor=vec4(uColor.rgb*l,uColor.a);}";
        int v=shader(GLES20.GL_VERTEX_SHADER,vs),f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
        program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);
        pos=GLES20.glGetAttribLocation(program,"aPosition");color=GLES20.glGetUniformLocation(program,"uColor");matrix=GLES20.glGetUniformLocation(program,"uMVP");
        cylinder=buffer(makeCylinder(32));cylinderCount=32*6;
        cone=buffer(makeCone(32));coneCount=32*3;
        sphere=buffer(makeSphere(24,16));sphereCount=24*16*6;
        grid=buffer(makeGrid());gridCount=41*2+41*2;fin=buffer(makeFin());finCount=6;
    }
    private int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
    private FloatBuffer buffer(float[] a){FloatBuffer b=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();b.put(a).position(0);return b;}
    private float[] makeCylinder(int n){float[] a=new float[n*6*3];int k=0;for(int i=0;i<n;i++){double x=2*Math.PI*i/n,y=2*Math.PI*(i+1)/n;float[] p0={(float)Math.cos(x),-1,(float)Math.sin(x)},p1={(float)Math.cos(y),-1,(float)Math.sin(y)},p2={(float)Math.cos(y),1,(float)Math.sin(y)},p3={(float)Math.cos(x),1,(float)Math.sin(x)};for(float q:new float[]{p0[0],p0[1],p0[2],p1[0],p1[1],p1[2],p2[0],p2[1],p2[2],p0[0],p0[1],p0[2],p2[0],p2[1],p2[2],p3[0],p3[1],p3[2]})a[k++]=q;}return a;}
    private float[] makeCone(int n){float[] a=new float[n*9];int k=0;for(int i=0;i<n;i++){double x=2*Math.PI*i/n,y=2*Math.PI*(i+1)/n;a[k++]=0;a[k++]=1;a[k++]=0;a[k++]=(float)Math.cos(x);a[k++]=-1;a[k++]=(float)Math.sin(x);a[k++]=(float)Math.cos(y);a[k++]=-1;a[k++]=(float)Math.sin(y);}return a;}
    private float[] makeSphere(int sl,int st){float[] a=new float[sl*st*18];int k=0;for(int y=0;y<st;y++)for(int x=0;x<sl;x++){float[] p=sp(x,y,sl,st),q=sp(x+1,y,sl,st),r=sp(x,y+1,sl,st),s=sp(x+1,y+1,sl,st);for(float z:new float[]{p[0],p[1],p[2],r[0],r[1],r[2],q[0],q[1],q[2],q[0],q[1],q[2],r[0],r[1],r[2],s[0],s[1],s[2]})a[k++]=z;}return a;}
    private float[] sp(int x,int y,int sl,int st){double a=2*Math.PI*x/sl,b=Math.PI*y/st;return new float[]{(float)(Math.sin(b)*Math.cos(a)),(float)Math.cos(b),(float)(Math.sin(b)*Math.sin(a))};}
    private float[] makeFin(){return new float[]{0,0,0, 0,0,-.55f, 0,.72f,-.35f, 0,0,0, 0,.72f,-.35f, 0,.08f,.18f};}\n    private float[] makeGrid(){float[] a=new float[41*2*3*2];int k=0;for(int i=-20;i<=20;i++){a[k++]=i*.25f;a[k++]=-.02f;a[k++]=-5;a[k++]=i*.25f;a[k++]=-.02f;a[k++]=5;a[k++]=-5;a[k++]=-.02f;a[k++]=i*.25f;a[k++]=5;a[k++]=-.02f;a[k++]=i*.25f;}return a;}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,38,(float)w/Math.max(1,h),.1f,60f);}
    @Override public void onDrawFrame(GL10 gl){
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        Matrix.setLookAtM(view,0,0,2.1f,zoom,0,0,0,0,1,0);
        Matrix.rotateM(view,0,orbitX,1,0,0);Matrix.rotateM(view,0,orbitY,0,1,0);
        Matrix.multiplyMM(vp,0,projection,0,view,0);
        GLES20.glDisable(GLES20.GL_CULL_FACE);Matrix.setIdentityM(model,0);drawRaw(grid,gridCount,GLES20.GL_LINES,0xff243c55);
        ArrayList<String> snapshot=parts;float y=-.9f;
        for(int i=snapshot.size()-1;i>=0;i--){String part=snapshot.get(i);if("STAGE".equals(part))continue;float height=height(part),radius=radius(part);float cy=y+height*.5f;
            if("CAPSULE".equals(part)){draw(sphere,sphereCount,cy,radius,height*.56f,0xffcbd9e6);draw(sphere,sphereCount,cy+height*.24f,radius*.65f,height*.28f,0xff6fa7c9);}
            else if("NOSE".equals(part)){draw(cone,coneCount,cy,radius,height*.5f,0xffd5dde5);}
            else if("ENGINE".equals(part)){draw(cylinder,cylinderCount,cy,radius*.72f,height*.5f,0xff596b7d);draw(cone,coneCount,cy-height*.45f,radius*.58f,height*.35f,0xffdf8b43);}
            else {draw(cylinder,cylinderCount,cy,radius,height*.5f,part.equals("BOOSTER")?0xff8799a9:0xffc3cdd5);if("FINS".equals(part)){draw(cylinder,cylinderCount,cy,radius*1.35f,.07f,0xffd58b45);}}
            y+=height+.035f;
        }
        if(snapshot.isEmpty()){draw(sphere,sphereCount,.0f,.35f,.5f,0xff50677e);}
    }
    private float height(String p){if(p.equals("CAPSULE"))return .72f;if(p.equals("NOSE"))return .48f;if(p.equals("ENGINE"))return .42f;if(p.equals("BOOSTER"))return 1.1f;if(p.equals("FINS"))return .16f;if(p.equals("DECOUPLER"))return .13f;return 1.0f;}
    private float radius(String p){if(p.equals("CAPSULE"))return .38f;if(p.equals("NOSE"))return .32f;if(p.equals("ENGINE"))return .27f;if(p.equals("BOOSTER"))return .43f;if(p.equals("FINS"))return .34f;if(p.equals("DECOUPLER"))return .34f;return .34f;}
    private void draw(FloatBuffer b,int count,float y,float sx,float sy,int c){drawAt(b,count,0,y,0,sx,sy,sx,c);}\n    private void drawAt(FloatBuffer b,int count,float x,float y,float z,float sx,float sy,float sz,int c){Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.scaleM(model,0,sx,sy,sz);drawRaw(b,count,GLES20.GL_TRIANGLES,c);}
    private void drawRaw(FloatBuffer b,int count,int mode,int c){Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES20.glUseProgram(program);GLES20.glUniformMatrix4fv(matrix,1,false,mvp,0);GLES20.glUniform4f(color,((c>>16)&255)/255f,((c>>8)&255)/255f,(c&255)/255f,1);GLES20.glEnableVertexAttribArray(pos);GLES20.glVertexAttribPointer(pos,3,GLES20.GL_FLOAT,false,12,b);GLES20.glDrawArrays(mode,0,count);GLES20.glDisableVertexAttribArray(pos);}
}
