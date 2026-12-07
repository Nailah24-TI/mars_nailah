
package com.example.mars_nailah.Home.pertemuan_13.fragment

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mars_nailah.databinding.FragmentTabQrcodeBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

class TabQrcodeFragment : Fragment() {

    private var _binding: FragmentTabQrcodeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentTabQrcodeBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGenerate.setOnClickListener {

            val text = binding.edtQrInput.text
                ?.toString()
                ?.trim()
                .orEmpty()

            if (text.isEmpty()) {
                binding.edtQrInput.error = "Teks tidak boleh kosong"
                return@setOnClickListener
            }

            try {
                val qrBitmap = createQR(text)
                binding.ivQrCode.setImageBitmap(qrBitmap)

                Toast.makeText(
                    requireContext(),
                    "QR Code berhasil dibuat!",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal membuat QR Code: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun createQR(text: String): Bitmap {

        val size = 500

        val writer = QRCodeWriter()

        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 1
        )

        val matrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            size,
            size,
            hints
        )

        return Bitmap.createBitmap(
            size,
            size,
            Bitmap.Config.RGB_565
        ).apply {

            for (x in 0 until size) {
                for (y in 0 until size) {

                    setPixel(
                        x,
                        y,
                        if (matrix.get(x, y)) {
                            Color.BLACK
                        } else {
                            Color.WHITE
                        }
                    )
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
