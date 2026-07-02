package com.max.ddi_camara

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import android.provider.MediaStore
import android.widget.Toast
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageCapture.OutputFileOptions
import android.annotation.SuppressLint
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import android.content.ContentValues
import android.os.Build
import androidx.camera.video.MediaStoreOutputOptions
import android.widget.ImageView
import android.widget.ImageButton
class FotoActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView

    private lateinit var btnFoto: ImageButton
    private lateinit var btnVideo: ImageButton
    private lateinit var btnCambiar: ImageButton

    private var cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    private var imageCapture: ImageCapture? = null
    private var videoCapture: VideoCapture<Recorder>? = null

    private var recording: Recording? = null
    private lateinit var miniatura: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_foto)

        previewView = findViewById(R.id.viewFinder)

        btnFoto = findViewById(R.id.btnFoto)

        btnVideo = findViewById(R.id.btnVideo)

        btnCambiar = findViewById(R.id.btnCambiar)
        miniatura = findViewById(R.id.imgMiniatura)

        btnFoto.setOnClickListener {
            tomarFoto()
        }

        btnCambiar.setOnClickListener {
            cambiarCamara()
        }
        btnVideo.setOnClickListener {

            grabarVideo()

        }

        verificarPermisos()
        previewView.post {
            Toast.makeText(
                this,
                "${previewView.width} x ${previewView.height}",
                Toast.LENGTH_LONG
            ).show()
        }

    }

    private val permisos = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO
    )

    private fun verificarPermisos() {

        if (permisos.all {
                ContextCompat.checkSelfPermission(this, it) ==
                        PackageManager.PERMISSION_GRANTED
            }) {

            iniciarCamara()

        } else {

            launcher.launch(permisos)

        }
    }

    private val launcher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->

        val concedidos = permisos.values.all { it }

        if (concedidos) {
            iniciarCamara()
        } else {
            Toast.makeText(this,
                "Se requieren permisos",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    private fun iniciarCamara(){

        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build()
            previewView.implementationMode =
                PreviewView.ImplementationMode.COMPATIBLE

            previewView.scaleType =
                PreviewView.ScaleType.FILL_CENTER

            preview.surfaceProvider = previewView.surfaceProvider

            imageCapture = ImageCapture.Builder().build()
            val recorder = Recorder.Builder()
                .setQualitySelector(
                    QualitySelector.from(Quality.HD)
                )
                .build()

            videoCapture = VideoCapture.withOutput(recorder)
            cameraProvider.unbindAll()

            cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageCapture,
                videoCapture
            )

        }, ContextCompat.getMainExecutor(this))

    }
    private fun tomarFoto() {

        val imageCapture = imageCapture ?: return

        val name = "IMG_${System.currentTimeMillis()}"

        val contentValues = android.content.ContentValues().apply {

            put(MediaStore.MediaColumns.DISPLAY_NAME, name)

            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")

            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/DDI_Camara"
            )

        }

        val outputOptions = OutputFileOptions.Builder(
            contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        ).build()

        previewView.alpha = 0.2f

        previewView.animate()
            .alpha(1f)
            .setDuration(120)
            .start()

        imageCapture.takePicture(

            outputOptions,

            ContextCompat.getMainExecutor(this),

            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults: ImageCapture.OutputFileResults
                ) {

                    Toast.makeText(
                        this@FotoActivity,
                        "Fotografía guardada",
                        Toast.LENGTH_SHORT
                    ).show()

                    outputFileResults.savedUri?.let { uri ->
                        miniatura.setImageURI(uri)
                    }

                }

                override fun onError(
                    exception: ImageCaptureException
                ) {

                    Toast.makeText(
                        this@FotoActivity,
                        exception.message,
                        Toast.LENGTH_LONG
                    ).show()

                }

            }

        )

    }
    private fun cambiarCamara(){

        cameraSelector =

            if(cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA){

                CameraSelector.DEFAULT_FRONT_CAMERA

            }else{

                CameraSelector.DEFAULT_BACK_CAMERA

            }

        iniciarCamara()

    }
    @SuppressLint("MissingPermission")
    private fun grabarVideo() {

        val videoCapture = this.videoCapture ?: return

        btnVideo.isEnabled = false

        if (recording != null) {

            recording?.stop()
            recording = null

            btnVideo.setImageResource(android.R.drawable.presence_video_online)

            btnVideo.isEnabled = true

            return
        }

        val name = "VIDEO_${System.currentTimeMillis()}"

        val contentValues = ContentValues().apply {

            put(MediaStore.MediaColumns.DISPLAY_NAME, name)

            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "Movies/DDI_Camara"
                )

            }

        }

        val mediaStoreOutputOptions = MediaStoreOutputOptions
            .Builder(
                contentResolver,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            )
            .setContentValues(contentValues)
            .build()

        recording = videoCapture.output
            .prepareRecording(
                this,
                mediaStoreOutputOptions
            )
            .withAudioEnabled()
            .start(ContextCompat.getMainExecutor(this)) { event ->

                when(event){

                    is VideoRecordEvent.Start -> {

                        btnVideo.setImageResource(
                            android.R.drawable.ic_media_pause
                        )

                        btnVideo.isEnabled = true

                        Toast.makeText(
                            this,
                            "Grabando...",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    is VideoRecordEvent.Finalize -> {

                        btnVideo.setImageResource(
                            android.R.drawable.presence_video_online
                        )

                        btnVideo.isEnabled = true

                        recording = null

                        if(event.hasError()){

                            Toast.makeText(
                                this,
                                "Error: ${event.error}",
                                Toast.LENGTH_LONG
                            ).show()

                        }else{

                            Toast.makeText(
                                this,
                                "Video guardado",
                                Toast.LENGTH_LONG
                            ).show()

                        }
                        if (!event.hasError()) {

                            val uri = event.outputResults.outputUri

                            Toast.makeText(
                                this,
                                "Guardado:a\n$uri",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    }

                }

            }

    }
    override fun onDestroy() {

        super.onDestroy()

        recording?.close()

        recording = null

    }

}