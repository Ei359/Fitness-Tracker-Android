package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.widget.Button


class WelcomeActivity : BaseActivity(){

    override fun onCreate(savedInstanceState: Bundle?){

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_welcome)


        val startButton =
            findViewById<Button>(R.id.startButton)


        startButton.setOnClickListener {


            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )


        }

    }

}