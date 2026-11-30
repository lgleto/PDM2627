package upca.example.spacefighter.gameengine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import upca.example.spacefighter.R
import upca.example.spacefighter.sprites.Boom
import upca.example.spacefighter.sprites.Enemy
import upca.example.spacefighter.sprites.Player
import upca.example.spacefighter.sprites.Star

class GameView : SurfaceView, Runnable {

    private var isPlaying = false
    private var gameThread : Thread? = null
    lateinit var surfaceHolder : SurfaceHolder
    lateinit var canvas : Canvas
    private var sprites = arrayListOf<Sprite>()

    private lateinit var soundPool: SoundPool
    private var soundIdExplosion: Int = 0

    private var score : Int = 0
    private val scorePaint = Paint().apply {
        color = Color.GREEN
        textSize = 60f
    }

    constructor(context: Context, width : Int, height: Int) : super(context){
        surfaceHolder = holder

        sprites.add(Player(context, width, height))
        sprites.add(Boom(context,width,height))

        for (index in 0..2){
            sprites.add(
                Enemy(
                    context, width, height
                )
            )
        }

        for (index in 0..99){
            sprites.add(
                Star(
                    context,
                    width,
                    height
                )
            )
        }

        val audioAttributes = AudioAttributes.Builder()
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()
        soundIdExplosion = soundPool.load(context, R.raw.explosion, 1)

    }

    constructor(context: Context?) : super(context)
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes)

    override fun run() {
        while(isPlaying){
            update()
            draw()
            control()
        }
    }

    fun resume(){
        isPlaying = true
        gameThread = Thread(this)
        gameThread!!.start()
    }

    fun pause(){
        isPlaying = false
        gameThread!!.join()
        gameThread = null
    }

    fun update(){
        val player = sprites.filter { s ->
            s is Player
        }.first()

        val boom = sprites.filter { s ->
            s is Boom
        }.first()

        for ( s in sprites){
            s.update()
            if (s is Enemy){
                if (Rect.intersects(s.collisionBox, player.collisionBox)){

                    boom.x = s.x
                    boom.y = s.y

                    s.x = -300

                     soundPool.play(soundIdExplosion, 1f, 1f, 0, 0, 1f)

                    score += 1
                }
            }
        }
    }

    fun draw(){
        if (surfaceHolder.surface.isValid){
            canvas = surfaceHolder.lockCanvas()

            canvas.drawColor(Color.BLACK)
            for(s in sprites) {
                s.draw(canvas)
            }

            canvas.drawText("Score: $score", 30f, 80f, scorePaint)

            surfaceHolder.unlockCanvasAndPost(canvas)
        }
    }

    fun control(){
        Thread.sleep(17)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {

        var x = event.x
        var y = event.y

        when(event.action){
            MotionEvent.ACTION_DOWN,  MotionEvent.ACTION_MOVE  -> {
                for (s in sprites) {
                    if (s is Player){
                        s.isBoosting = true
                        s.x = x.toInt()
                        s.y = y.toInt()
                    }
                    if (s is Enemy){
                        s.isBoosting = true
                    }
                    if (s is Star){
                        s.isBoosting = true
                    }
                }
            }

            MotionEvent.ACTION_UP -> {
                for (s in sprites) {
                    if (s is Player){
                        s.isBoosting = false
                    }
                    if (s is Enemy){
                        s.isBoosting = false
                    }
                    if (s is Star){
                        s.isBoosting = false
                    }
                }
            }
        }
        return true
    }
}