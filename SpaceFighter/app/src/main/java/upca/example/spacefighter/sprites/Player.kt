package upca.example.spacefighter.sprites

import android.content.Context
import android.graphics.BitmapFactory
import upca.example.spacefighter.R
import upca.example.spacefighter.gameengine.Sprite

class Player : Sprite {

    var isBoosting = false
    val GRAVITY = -10
    val MAX_SPEED = 20
    val MIN_SPEED = 1

    var speed = 20

    constructor(
        context: Context,
        width :  Int,
        height : Int
    ) : super(context, width,height){
        bitmap = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.player
        )

        x = 75
        y = 50
    }

    override fun update(){
        //if(isBoosting) speed +=2
        //else speed -= 5
        //if (speed < MIN_SPEED) speed = MIN_SPEED
        //if (speed > MAX_SPEED) speed = MAX_SPEED
//
        //y -= speed + GRAVITY
        //if (y > height - bitmap!!.height) y = height - bitmap!!.height
        //if (y < 0) y = 0

        super.update()
    }


}