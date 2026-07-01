package com.max.ddi_camara

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class FotoActivity : AppCompatActivity() {

    private lateinit var imgFoto: ImageView
    private lateinit var btnTomar: Button

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_foto)

        imgFoto = findViewById(R.id.imgFoto)

        btnTomar = findViewById(R.id.btnTomar)

        btnTomar.setOnClickListener {

            abrirCamara()

        }

    }

    private fun abrirCamara() {

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        launcher.launch(intent)

    }

    private val launcher = registerForActivityResult(

        ActivityResultContracts.StartActivityForResult()

    ) { result ->

        if (result.resultCode == RESULT_OK) {

            val bitmap = result.data?.extras?.get("data") as Bitmap

            imgFoto.setImageBitmap(bitmap)

            Toast.makeText(
                this,
                "Fotografía tomada correctamente",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Toast.makeText(
                this,
                "Captura cancelada",
                Toast.LENGTH_SHORT
            ).show()

        }

    }

}