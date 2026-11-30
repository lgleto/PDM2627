package upca.example.spacefighter.sprites

import android.content.Context
import android.graphics.BitmapFactory
import upca.example.spacefighter.R
import upca.example.spacefighter.gameengine.Sprite

class Boom : Sprite {

    constructor(context: Context, width: Int, heigth : Int) :
            super(context, width, heigth) {
        bitmap = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.boom
        )

        x = -300
        y = -300
    }

    override fun update() {
        super.update()
        x = -300
        y = -300
    }

}