
package com.example.mars_nailah.Home.pertemuan_13.fragment

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.mars_nailah.databinding.FragmentTabCaptureBinding
import java.io.File

class TabCaptureFragment : Fragment() {

    private var _binding: FragmentTabCaptureBinding? = null
    private val binding get() = _binding!!

    private var currentPhotoUri: Uri? = null

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val cameraGranted =
                permissions[Manifest.permission.CAMERA] == true ||
                        hasCameraPermission()

            val storageGranted =
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                        permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true

            if (cameraGranted && storageGranted) {
                openCamera()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Izin kamera dan penyimpanan diperlukan",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                currentPhotoUri?.let { uri ->
                    binding.ivCapturedImage.setImageURI(uri)

                    Toast.makeText(
                        requireContext(),
                        "Foto berhasil disimpan ke Galeri",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Pengambilan foto dibatalkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabCaptureBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCapture.setOnClickListener {
            checkPermissionsAndOpenCamera()
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun checkPermissionsAndOpenCamera() {
        val permissions = mutableListOf(Manifest.permission.CAMERA)

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(
                requireContext(), it
            ) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            openCamera()
        } else {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun openCamera() {
        try {
            currentPhotoUri = createGalleryPhotoUri()

            val uri = currentPhotoUri ?: return

            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, uri)

                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                clipData = ClipData.newRawUri("Captured Photo", uri)
            }

            cameraLauncher.launch(intent)

        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Gagal membuka kamera: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createGalleryPhotoUri(): Uri {
        val folderName = "TestCaptures"

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "IMG_${System.currentTimeMillis()}.jpg"
            )
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/$folderName"
                )
            } else {
                val folder = File(
                    Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES
                    ),
                    folderName
                )

                if (!folder.exists()) {
                    folder.mkdirs()
                }

                put(
                    MediaStore.Images.Media.DATA,
                    File(
                        folder,
                        "IMG_${System.currentTimeMillis()}.jpg"
                    ).absolutePath
                )
            }
        }

        return requireContext().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ) ?: throw RuntimeException("Gagal membuat URI foto")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
