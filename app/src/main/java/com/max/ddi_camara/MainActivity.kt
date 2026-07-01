package com.max.ddi_camara

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    fun lector(view: View) {
        startActivity(Intent(this, LectorActivity::class.java))
    }

    fun camara(view: View) {
        startActivity(Intent(this, FotoActivity::class.java))
    }

}