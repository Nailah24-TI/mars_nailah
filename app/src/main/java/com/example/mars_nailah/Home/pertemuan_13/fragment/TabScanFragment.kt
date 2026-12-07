
package com.example.mars_nailah.Home.pertemuan_13.fragment

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.mars_nailah.databinding.FragmentTabScanBinding
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TabScanFragment : Fragment() {

    private var _binding: FragmentTabScanBinding? = null
    private val binding get() = _binding!!

    private lateinit var cameraExecutor: ExecutorService

    private var cameraProvider: ProcessCameraProvider? = null

    private var scanner: BarcodeScanner? = null

    private var isQrDetected = false

    // Izin kamera
    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Izin kamera diperlukan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentTabScanBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Scanner khusus QR Code
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        scanner = BarcodeScanning.getClient(options)

        if (hasCameraPermission()) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun hasCameraPermission(): Boolean {

        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({

            if (_binding == null) return@addListener

            try {

                val provider = cameraProviderFuture.get()
                cameraProvider = provider

                // Preview kamera
                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(
                            binding.previewView.surfaceProvider
                        )
                    }

                // Analisis gambar dari kamera
                val imageAnalyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

                imageAnalyzer.setAnalyzer(cameraExecutor) { imageProxy ->

                    if (isQrDetected) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val mediaImage = imageProxy.image

                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    scanner?.process(image)
                        ?.addOnSuccessListener { barcodes ->

                            val qrCode = barcodes.firstOrNull {
                                !it.rawValue.isNullOrEmpty()
                            }

                            if (qrCode != null && !isQrDetected) {

                                isQrDetected = true

                                val result = qrCode.rawValue

                                activity?.runOnUiThread {

                                    if (_binding != null) {
                                        binding.tvScanResult.text =
                                            "Hasil: $result"
                                    }
                                }
                            }
                        }
                        ?.addOnFailureListener { exception ->

                            Log.e(
                                "TabScan",
                                "Gagal membaca QR Code",
                                exception
                            )
                        }
                        ?.addOnCompleteListener {
                            imageProxy.close()
                        }
                        ?: imageProxy.close()
                }

                // Jalankan kamera
                provider.unbindAll()

                provider.bindToLifecycle(
                    viewLifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalyzer
                )

                binding.tvScanResult.text =
                    "Arahkan kamera ke QR Code"

            } catch (e: Exception) {

                Log.e(
                    "TabScan",
                    "Gagal memulai kamera",
                    e
                )

                Toast.makeText(
                    requireContext(),
                    "Gagal membuka kamera: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        }, ContextCompat.getMainExecutor(requireContext()))
    }

    override fun onDestroyView() {

        cameraProvider?.unbindAll()

        scanner?.close()
        scanner = null

        if (::cameraExecutor.isInitialized) {
            cameraExecutor.shutdown()
        }

        cameraProvider = null

        super.onDestroyView()
        _binding = null
    }
}
