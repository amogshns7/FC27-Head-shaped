package com.example.game

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Stadium
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight native OpenGL ES 2.0 match renderer. The match simulation remains MatchEngine;
 * this view renders its live actor and ball state as a perspective 3D scene.
 */
@Composable
fun ThreeDMatchCanvas(engine: MatchEngine, stadium: Stadium, modifier: Modifier = Modifier) {
  AndroidView(
    modifier = modifier,
    factory = { context ->
      GLSurfaceView(context).apply {
        setEGLContextClientVersion(2)
        setRenderer(ThreeDRenderer(engine, stadium))
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        preserveEGLContextOnPause = true
      }
    },
    update = { },
  )
}

private class ThreeDRenderer(
  private val engine: MatchEngine,
  private val stadium: Stadium,
) : GLSurfaceView.Renderer {
  private val vertexShader = """
    attribute vec3 aPosition;
    uniform mat4 uMvp;
    void main() { gl_Position = uMvp * vec4(aPosition, 1.0); }
  """
  private val fragmentShader = """
    precision mediump float;
    uniform vec4 uColor;
    void main() { gl_FragColor = uColor; }
  """
  private var program = 0
  private var positionHandle = 0
  private var mvpHandle = 0
  private var colorHandle = 0
  private val projection = FloatArray(16)
  private val view = FloatArray(16)
  private val vp = FloatArray(16)
  private val model = FloatArray(16)
  private val mvp = FloatArray(16)
  private var width = 1
  private var height = 1
  private val sphere = sphereVertices(14, 18)
  private val pitch = floatArrayOf(
    -9f,0f,-5f, 9f,0f,-5f, 9f,0f,5f,
    -9f,0f,-5f, 9f,0f,5f, -9f,0f,5f
  )
  private val lineVertices = buildList<Float> {
    fun line(x1:Float,z1:Float,x2:Float,z2:Float) {
      add(x1);add(0.025f);add(z1); add(x2);add(0.025f);add(z2)
    }
    line(0f,-5f,0f,5f); line(-9f,-5f,-9f,5f); line(9f,-5f,9f,5f)
    line(-9f,-5f,9f,-5f); line(-9f,5f,9f,5f)
    line(-9f,-2.1f,-6.6f,-2.1f); line(-6.6f,-2.1f,-6.6f,2.1f); line(-6.6f,2.1f,-9f,2.1f)
    line(9f,-2.1f,6.6f,-2.1f); line(6.6f,-2.1f,6.6f,2.1f); line(6.6f,2.1f,9f,2.1f)
  }.toFloatArray()

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    GLES20.glClearColor(0.025f, 0.055f, 0.09f, 1f)
    GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    GLES20.glEnable(GLES20.GL_CULL_FACE)
    program = GLES20.glCreateProgram().also {
      val vs = compile(GLES20.GL_VERTEX_SHADER, vertexShader)
      val fs = compile(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
      GLES20.glAttachShader(it, vs); GLES20.glAttachShader(it, fs); GLES20.glLinkProgram(it)
    }
    positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
    mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
    colorHandle = GLES20.glGetUniformLocation(program, "uColor")
    Matrix.setLookAtM(view, 0, 0f, 10.8f, 15.8f, 0f, 0f, 0f, 0f, 1f, 0f)
  }

  override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) {
    width = w; height = h
    GLES20.glViewport(0, 0, w, h)
    Matrix.perspectiveM(projection, 0, 43f, w.toFloat() / h.coerceAtLeast(1), 0.1f, 80f)
    Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
  }

  override fun onDrawFrame(gl: GL10?) {
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
    GLES20.glUseProgram(program)
    draw(pitch, 6, floatArrayOf(0.08f,0.34f,0.17f,1f), identity())
    // Alternating turf bands provide readable depth cues.
    for (i in 0 until 12) {
      val x = -9f + i * 1.5f
      draw(rect(x, -5f, x + 1.5f, 5f, 0.012f), 6,
        if (i % 2 == 0) floatArrayOf(0.10f,0.40f,0.19f,1f) else floatArrayOf(0.07f,0.31f,0.15f,1f), identity())
    }
    draw(lineVertices, lineVertices.size / 3, floatArrayOf(0.88f,0.94f,0.89f,1f), identity())
    // Stadium tiers behind the field.
    for (row in 0..3) {
      val z = -6.2f - row * 0.55f
      draw(rect(-10f,z,10f,z+0.42f,0.2f+row*0.12f),6,
        floatArrayOf(0.10f+row*0.025f,0.14f,0.22f,1f), identity())
    }
    engine.allActors.forEach { actor ->
      if (actor.x > -50f) {
        val x = (actor.x - 500f) / 55f
        val z = if (actor.isKeeper) (if (actor.isHome) 3.4f else -3.4f) else if (actor.isHome) 1.1f else -1.1f
        val jump = (PitchWorld.GROUND_Y - actor.y) / 95f
        val teamColor = if (actor.isHome) floatArrayOf(0.10f,0.36f,0.95f,1f) else floatArrayOf(0.88f,0.12f,0.13f,1f)
        // Legs, torso, head and hair are separate lit-color 3D primitives.
        sphereAt(x-0.11f,0.42f+jump,z,0.10f,0.42f,0.12f, floatArrayOf(0.07f,0.08f,0.11f,1f))
        sphereAt(x+0.11f,0.42f+jump,z,0.10f,0.42f,0.12f, floatArrayOf(0.07f,0.08f,0.11f,1f))
        sphereAt(x,1.02f+jump,z,0.34f,0.48f,0.20f,teamColor)
        sphereAt(x,1.72f+jump,z,0.30f,0.30f,0.30f,floatArrayOf(0.72f,0.48f,0.32f,1f))
        sphereAt(x,1.96f+jump,z-0.015f,0.31f,0.13f,0.31f,floatArrayOf(0.08f,0.055f,0.04f,1f))
      }
    }
    val bx = (engine.ball.x - 500f) / 55f
    val bz = 0f
    sphereAt(bx, 0.22f + (PitchWorld.GROUND_Y-engine.ball.y)/120f, bz, 0.22f,0.22f,0.22f,floatArrayOf(0.96f,0.97f,0.93f,1f))
  }

  private fun sphereAt(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,color:FloatArray) {
    val m = identity()
    Matrix.translateM(m,0,x,y,z); Matrix.scaleM(m,0,sx,sy,sz)
    draw(sphere, sphere.size/3, color, m)
  }
  private fun identity() = FloatArray(16).also { Matrix.setIdentityM(it,0) }
  private fun rect(l:Float,b:Float,r:Float,t:Float,y:Float):FloatArray =
    floatArrayOf(l,y,b,r,y,b,r,y,t,l,y,b,r,y,t,l,y,t)
  private fun draw(vertices:FloatArray,count:Int,color:FloatArray,transform:FloatArray) {
    Matrix.multiplyMM(mvp,0,vp,0,transform,0)
    val buffer = ByteBuffer.allocateDirect(vertices.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    buffer.put(vertices).position(0)
    GLES20.glEnableVertexAttribArray(positionHandle)
    GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,12,buffer)
    GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0)
    GLES20.glUniform4fv(colorHandle,1,color,0)
    GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,count)
    GLES20.glDisableVertexAttribArray(positionHandle)
  }
  private fun compile(type:Int,source:String):Int = GLES20.glCreateShader(type).also {
    GLES20.glShaderSource(it,source); GLES20.glCompileShader(it)
  }
  private fun sphereVertices(lat:Int,lon:Int):FloatArray {
    val out=ArrayList<Float>()
    for(i in 0 until lat) {
      val a0=Math.PI*i/lat; val a1=Math.PI*(i+1)/lat
      for(j in 0 until lon) {
        val b0=2*Math.PI*j/lon; val b1=2*Math.PI*(j+1)/lon
        fun p(a:Double,b:Double) { out.add((sin(a)*cos(b)).toFloat());out.add(cos(a).toFloat());out.add((sin(a)*sin(b)).toFloat()) }
        p(a0,b0);p(a1,b0);p(a1,b1);p(a0,b0);p(a1,b1);p(a0,b1)
      }
    }
    return out.toFloatArray()
  }
}
