package com.example.texture_view_crash_reproduce

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.platform.PlatformView
import io.flutter.plugin.platform.PlatformViewFactory
import io.flutter.plugin.common.StandardMessageCodec

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        
        flutterEngine
            .platformViewsController
            .registry
            .registerViewFactory(
                "com.example.texture_view_crash_reproduce/example_view",
                ExampleViewFactory()
            )
    }
}

class ExampleViewFactory : PlatformViewFactory(StandardMessageCodec.INSTANCE) {
    var reuseView: SurfaceView? = null

    override fun create(context: Context, viewId: Int, args: Any?): PlatformView {
        val frame = FrameLayout(context)   

        val reusedView = reuseView ?: SurfaceView(context).apply {
            fun drawFrame(holder: SurfaceHolder, color: Int, text: String) {
                try {
                    val canvas = holder.lockCanvas() ?: return
                    canvas.drawColor(color)
                    val paint = Paint().apply {
                        this.color = Color.WHITE
                        textSize = 24f
                    }
                    canvas.drawText(text, 10f, 40f, paint)
                    holder.unlockCanvasAndPost(canvas)
                } catch (_: Exception) {
                }
            }

            holder.addCallback(object : SurfaceHolder.Callback {
                override fun surfaceCreated(holder: SurfaceHolder) {
                    drawFrame(holder, Color.BLUE, "Created")
                }

                override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                    drawFrame(holder, Color.GREEN, "${width}x${height}")
                }

                override fun surfaceDestroyed(holder: SurfaceHolder) {
                }
            })
        }.also { reuseView = it } 

        reusedView.parent?.let { (it as ViewGroup).removeView(reusedView) }

        frame.addView(reuseView, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))

        return ExampleView(context, frame)
    }
}

class ExampleView(context: Context, private val surfaceView: FrameLayout) : PlatformView {
    private val handler = Handler(Looper.getMainLooper())
    private var disposed = false

    private val container = FrameLayout(context).apply {
        setBackgroundColor(Color.DKGRAY)
    }

    init {
        container.addView(surfaceView, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))

        handler.post { triggerLayoutChanges() }
    }

    private fun triggerLayoutChanges() {
        if (disposed) return

        for (i in 0..3) {
            handler.postDelayed({
                if (!disposed) {
                    surfaceView.layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    container.requestLayout()
                    container.invalidate()
                    surfaceView.requestLayout()
                }
            }, (i * 15).toLong())
        }
    }

    override fun getView(): View = container

    override fun dispose() {
        disposed = true
        handler.removeCallbacksAndMessages(null)
    }
}
