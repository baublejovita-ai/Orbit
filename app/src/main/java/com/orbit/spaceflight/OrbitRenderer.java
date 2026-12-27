package com.orbit.spaceflight;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class OrbitRenderer implements GLSurfaceView.Renderer {
    private final ArrayList<String> buildParts;
    public OrbitRenderer(){this(new ArrayList<String>());}
    public OrbitRenderer(List<String> parts){buildParts=new ArrayList<>(parts);}
    private final float[] projection=new float[16], view=new float[16], vp=new float[16], model=new float[16], mvp=new float[16];
    private int program, posHandle, colorHandle, matrixHandle;
    private FloatBuffer sphere, ship, stars;
    private int sphereCount, starCount;
    private volatile float yaw=0,pitch=0,speed=0,altitude=0,fuel=100;
    private double worldX=0, worldY=6371000.0, velocityX=0, velocityY=0;
    private static final double PLANET_RADIUS=6371000.0, GRAVITATIONAL_PARAMETER=3.986004418e14, THRUST_ACCELERATION=19.5;
    private volatile boolean thrust=false;
    private float travel=0;

    private int shipProgram, shipPosHandle, shipUvHandle, shipMatrixHandle, shipTextureHandle;
    private FloatBuffer detailedShip;
    private int detailedShipCount, shipTexture;
    private void initDetailedShip() {
        String vs="attribute vec3 aPosition; attribute vec2 aUV; uniform mat4 uMVP; varying vec2 vUV; void main(){vUV=aUV;gl_Position=uMVP*vec4(aPosition,1.0);}";
        String fs="precision mediump float; varying vec2 vUV; uniform sampler2D uTexture; void main(){gl_FragColor=texture2D(uTexture,vUV);}";
        int v=shader(GLES20.GL_VERTEX_SHADER,vs),f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
        shipProgram=GLES20.glCreateProgram();GLES20.glAttachShader(shipProgram,v);GLES20.glAttachShader(shipProgram,f);GLES20.glLinkProgram(shipProgram);
        shipPosHandle=GLES20.glGetAttribLocation(shipProgram,"aPosition");shipUvHandle=GLES20.glGetAttribLocation(shipProgram,"aUV");
        shipMatrixHandle=GLES20.glGetUniformLocation(shipProgram,"uMVP");shipTextureHandle=GLES20.glGetUniformLocation(shipProgram,"uTexture");
        float[] data=SpacecraftMesh.build(buildParts);detailedShipCount=data.length/5;
        detailedShip=ByteBuffer.allocateDirect(data.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();detailedShip.put(data).position(0);
        android.graphics.Bitmap bitmap=SpacecraftMesh.createTexture();int[] tex=new int[1];GLES20.glGenTextures(1,tex,0);shipTexture=tex[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,shipTexture);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR_MIPMAP_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_REPEAT);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_REPEAT);
        android.opengl.GLUtils.texImage2D(GLES20.GL_TEXTURE_2D,0,bitmap,0);GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);bitmap.recycle();
    }
    private synchronized void drawDetailedShip() {
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,(float)Math.sin(yaw)*.65f,(float)Math.sin(pitch)*.5f,-1.7f);
        Matrix.rotateM(model,0,-pitch*28,1,0,0);Matrix.rotateM(model,0,-yaw*28,0,1,0);Matrix.scaleM(model,0,.78f,.78f,.78f);
        Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES20.glUseProgram(shipProgram);GLES20.glUniformMatrix4fv(shipMatrixHandle,1,false,mvp,0);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,shipTexture);GLES20.glUniform1i(shipTextureHandle,0);
        detailedShip.position(0);GLES20.glEnableVertexAttribArray(shipPosHandle);GLES20.glVertexAttribPointer(shipPosHandle,3,GLES20.GL_FLOAT,false,20,detailedShip);
        detailedShip.position(3);GLES20.glEnableVertexAttribArray(shipUvHandle);GLES20.glVertexAttribPointer(shipUvHandle,2,GLES20.GL_FLOAT,false,20,detailedShip);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,detailedShipCount);GLES20.glDisableVertexAttribArray(shipPosHandle);GLES20.glDisableVertexAttribArray(shipUvHandle);
    }

    private final String vertex="attribute vec3 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPosition,1.0);}";
    private final String fragment="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
    public void steer(float x,float y){yaw+=x*2.8f;pitch=Math.max(-1.1f,Math.min(1.1f,pitch+y*2.8f));}
    public void setThrust(boolean b){thrust=b&&fuel>0;}
    public synchronized boolean stage(){
        if(buildParts.size()<2)return false;
        int cut=-1;
        for(int i=buildParts.size()-1;i>=0;i--){if(buildParts.get(i).equals("DECOUPLER")){cut=i;break;}}
        if(cut>=0){while(buildParts.size()>cut)buildParts.remove(buildParts.size()-1);}
        else {buildParts.remove(buildParts.size()-1);}
        float[] data=SpacecraftMesh.build(buildParts);
        detailedShipCount=data.length/5;
        detailedShip=ByteBuffer.allocateDirect(data.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        detailedShip.put(data).position(0);
        thrust=false;
        return true;
    }
    public float getAltitude(){return altitude;}
    public float getSpeed(){return speed;}
    public float getFuel(){return fuel;}
    @Override public void onSurfaceCreated(GL10 gl,EGLConfig config){
        GLES20.glClearColor(0.008f,0.015f,0.045f,1);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        int vs=shader(GLES20.GL_VERTEX_SHADER,vertex),fs=shader(GLES20.GL_FRAGMENT_SHADER,fragment);
        program=GLES20.glCreateProgram();GLES20.glAttachShader(program,vs);GLES20.glAttachShader(program,fs);GLES20.glLinkProgram(program);
        posHandle=GLES20.glGetAttribLocation(program,"aPosition");colorHandle=GLES20.glGetUniformLocation(program,"uColor");matrixHandle=GLES20.glGetUniformLocation(program,"uMVP");
        initDetailedShip();
        sphere=buffer(makeSphere(1,24,16));sphereCount=24*16*6;
        ship=buffer(new float[]{0,0.12f,0.55f,-0.22f,-0.12f,-0.35f,0.22f,-0.12f,-0.35f, 0,0.12f,0.55f,0,-0.18f,-0.5f,-0.22f,-0.12f,-0.35f, 0,0.12f,0.55f,0.22f,-0.12f,-0.35f,0,-0.18f,-0.5f});
        Random r=new Random(8);float[] s=new float[900*3];for(int i=0;i<900;i++){s[i*3]=(r.nextFloat()-.5f)*35;s[i*3+1]=(r.nextFloat()-.5f)*22;s[i*3+2]=-r.nextFloat()*45-3;}stars=buffer(s);starCount=900;
    }
    private int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
    private FloatBuffer buffer(float[] a){FloatBuffer b=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();b.put(a).position(0);return b;}
    private float[] makeSphere(float radius,int slices,int stacks){
        float[] out=new float[slices*stacks*6*3];int k=0;
        for(int y=0;y<stacks;y++)for(int x=0;x<slices;x++){
            float[] p1=point(x,y,slices,stacks,radius),p2=point(x+1,y,slices,stacks,radius),p3=point(x,y+1,slices,stacks,radius),p4=point(x+1,y+1,slices,stacks,radius);
            for(float v:p1)out[k++]=v;for(float v:p3)out[k++]=v;for(float v:p2)out[k++]=v;for(float v:p2)out[k++]=v;for(float v:p3)out[k++]=v;for(float v:p4)out[k++]=v;
        }return out;
    }
    private float[] point(int x,int y,int sl,int st,float r){double a=2*Math.PI*x/sl,b=Math.PI*y/st;return new float[]{(float)(r*Math.sin(b)*Math.cos(a)),(float)(r*Math.cos(b)),(float)(r*Math.sin(b)*Math.sin(a))};}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,65,(float)w/Math.max(1,h),0.1f,100f);}
    @Override public void onDrawFrame(GL10 gl){
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        // 2D Newtonian flight: gravity points toward the planet centre, thrust follows vehicle attitude.
        final double dt=1.0/60.0;
        double radius=Math.sqrt(worldX*worldX+worldY*worldY);
        radius=Math.max(PLANET_RADIUS,radius);
        double gravityScale=-GRAVITATIONAL_PARAMETER/(radius*radius*radius);
        double ax=gravityScale*worldX;
        double ay=gravityScale*worldY;
        if(thrust&&fuel>0){
            double thrustX=Math.sin(pitch)*Math.cos(yaw);
            double thrustY=Math.cos(pitch);
            ax+=THRUST_ACCELERATION*thrustX;
            ay+=THRUST_ACCELERATION*thrustY;
            fuel=Math.max(0,fuel-0.42f*(float)dt);
            if(fuel<=0)thrust=false;
        }
        double currentSpeed=Math.sqrt(velocityX*velocityX+velocityY*velocityY);
        if(currentSpeed>0&&radius-PLANET_RADIUS<120000.0){
            double density=Math.exp(-Math.max(0,radius-PLANET_RADIUS)/8500.0);
            double drag=0.5*1.225*0.35*density*currentSpeed*currentSpeed/12000.0;
            ax-=drag*velocityX/currentSpeed;
            ay-=drag*velocityY/currentSpeed;
        }
        velocityX+=ax*dt;velocityY+=ay*dt;
        worldX+=velocityX*dt;worldY+=velocityY*dt;
        radius=Math.sqrt(worldX*worldX+worldY*worldY);
        if(radius<PLANET_RADIUS){
            double nx=worldX/Math.max(1.0,radius),ny=worldY/Math.max(1.0,radius);
            worldX=nx*PLANET_RADIUS;worldY=ny*PLANET_RADIUS;
            double radialVelocity=velocityX*nx+velocityY*ny;
            if(radialVelocity<0){velocityX-=radialVelocity*nx;velocityY-=radialVelocity*ny;}
        }
        altitude=(float)Math.max(0.0,Math.sqrt(worldX*worldX+worldY*worldY)-PLANET_RADIUS);
        speed=(float)Math.sqrt(velocityX*velocityX+velocityY*velocityY);
        travel+=speed*(float)dt/180f;
        Matrix.setLookAtM(view,0,0,0,4,0,0,0,0,1,0);Matrix.multiplyMM(vp,0,projection,0,view,0);
        draw(stars,starCount,GLES20.GL_POINTS,0,0,0,1,0.65f,0.9f,1);
        draw(sphere,sphereCount,GLES20.GL_TRIANGLES,-3.1f+(float)Math.sin(travel)*.2f,-1.1f,-12,2.1f,0.13f,0.42f,0.85f);
        draw(sphere,sphereCount,GLES20.GL_TRIANGLES,-3.1f,-1.1f,-12,2.08f,0.08f,0.22f,0.58f);
        drawDetailedShip();
        if(thrust){Matrix.setIdentityM(model,0);Matrix.translateM(model,0,(float)Math.sin(yaw)*.65f,(float)Math.sin(pitch)*.5f,-2.35f);Matrix.scaleM(model,0,.13f,.13f,.55f);draw(sphere,sphereCount,GLES20.GL_TRIANGLES,0,0,-2.35f,.13f,1,.38f,.06f);}
    }
    private void draw(FloatBuffer b,int count,int mode,float x,float y,float z,float scale,float r,float g,float bl){Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.scaleM(model,0,scale,scale,scale);drawRaw(b,count,model,r,g,bl,1);}
    private void drawRaw(FloatBuffer b,int count,float[] m,float r,float g,float bl,float a){Matrix.multiplyMM(mvp,0,vp,0,m,0);GLES20.glUseProgram(program);GLES20.glUniformMatrix4fv(matrixHandle,1,false,mvp,0);GLES20.glUniform4f(colorHandle,r,g,bl,a);GLES20.glEnableVertexAttribArray(posHandle);GLES20.glVertexAttribPointer(posHandle,3,GLES20.GL_FLOAT,false,12,b);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,count);GLES20.glDisableVertexAttribArray(posHandle);}
}
