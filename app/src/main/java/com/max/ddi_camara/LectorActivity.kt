package com.max.ddi_camara

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.integration.android.IntentIntegrator

class LectorActivity : AppCompatActivity() {

    private lateinit var codigo: EditText
    private lateinit var descripcion: EditText
    private lateinit var txtRegistros: TextView

    private lateinit var btnEscanear: Button
    private lateinit var btnRegistrar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnLimpiar: Button

    private val registros = mutableListOf<Registro>()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lector)

        codigo = findViewById(R.id.edtCodigo)
        descripcion = findViewById(R.id.edtDescripcion)

        txtRegistros = findViewById(R.id.txtRegistros)

        btnEscanear = findViewById(R.id.btnEscanear)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        btnEliminar = findViewById(R.id.btnEliminar)
        btnLimpiar = findViewById(R.id.btnLimpiar)

        btnEscanear.setOnClickListener {
            escanearCodigo()
        }

        btnRegistrar.setOnClickListener {
            guardarRegistro()
        }

        btnEliminar.setOnClickListener {
            eliminarRegistro()
        }

        btnLimpiar.setOnClickListener {
            limpiar()
        }

    }

    private fun escanearCodigo() {

        val integrator = IntentIntegrator(this)

        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)
        integrator.setPrompt("Escanee un código")
        integrator.setBeepEnabled(true)
        integrator.setCameraId(0)

        integrator.initiateScan()

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {

        val result = IntentIntegrator.parseActivityResult(requestCode,resultCode,data)

        if(result!=null){

            if(result.contents==null){

                Toast.makeText(this,"Cancelado",Toast.LENGTH_SHORT).show()

            }else{

                codigo.setText(result.contents)

            }

        }else{

            super.onActivityResult(requestCode,resultCode,data)

        }

    }

    private fun guardarRegistro(){

        val c = codigo.text.toString()
        val d = descripcion.text.toString()

        if(c.isEmpty() || d.isEmpty()){

            Toast.makeText(this,"Complete los datos",Toast.LENGTH_SHORT).show()

            return

        }

        registros.add(Registro(c,d))

        mostrarRegistros()

        Toast.makeText(this,"Registro guardado",Toast.LENGTH_SHORT).show()

        limpiar()

    }

    private fun eliminarRegistro(){

        val c = codigo.text.toString()

        val eliminado = registros.removeIf {

            it.codigo == c

        }

        if(eliminado){

            Toast.makeText(this,"Registro eliminado",Toast.LENGTH_SHORT).show()

        }else{

            Toast.makeText(this,"No existe",Toast.LENGTH_SHORT).show()

        }

        mostrarRegistros()

        limpiar()

    }

    private fun mostrarRegistros(){

        val texto = StringBuilder()

        registros.forEach {

            texto.append("Código: ${it.codigo}\n")

            texto.append("Descripción: ${it.descripcion}\n\n")

        }

        txtRegistros.text = texto.toString()

    }

    private fun limpiar(){

        codigo.setText("")
        descripcion.setText("")
        codigo.requestFocus()

    }

}