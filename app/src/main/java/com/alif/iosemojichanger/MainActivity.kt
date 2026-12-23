package com.alif.iosemojichanger

import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var preview: ImageView
    private lateinit var emojiLabel: TextView
    private var chosenEmoji = "🥰"
    private var sourceBitmap: Bitmap? = null
    private val emojis = listOf("🥰","❤️","😂","😭","😍","🥹","🔥","✨","🫶","😘","😎","🤍","💯","🙏","😊","🎉","💖","😈","🌸","⭐")

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.openInputStream(it)?.use { stream ->
                    sourceBitmap = BitmapFactory.decodeStream(stream)
                    preview.setImageBitmap(sourceBitmap)
                    preview.visibility = View.VISIBLE
                }
            } catch (_: Exception) {
                Toast.makeText(this, "Gagal membuka gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(246, 247, 251))
        }
        val title = TextView(this).apply {
            text = "iOS Emoji Changer"
            textSize = 25f; setTextColor(Color.rgb(24, 35, 58)); typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "Pilih emoji, tempel ke gambar, lalu bagikan."
            textSize = 14f; setTextColor(Color.GRAY); setPadding(0, 8, 0, 18)
        }
        val pick = Button(this).apply {
            text = "Pilih foto / gambar"
            setOnClickListener { imagePicker.launch("image/*") }
        }
        preview = ImageView(this).apply {
            visibility = View.GONE
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.WHITE)
        }
        val emojiTitle = TextView(this).apply {
            text = "Pilih emoji"
            textSize = 16f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(24, 35, 58)); setPadding(0, 18, 0, 8)
        }
        val grid = GridLayout(this).apply { columnCount = 5 }
        emojis.forEach { e ->
            val b = TextView(this).apply {
                text = e; textSize = 30f; gravity = Gravity.CENTER
                setPadding(5, 8, 5, 8)
                setOnClickListener { chosenEmoji = e; emojiLabel.text = "Emoji dipilih: $e" }
            }
            grid.addView(b, GridLayout.LayoutParams().apply {
                width = 0; height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
        emojiLabel = TextView(this).apply {
            text = "Emoji dipilih: $chosenEmoji"; textSize = 14f
            setTextColor(Color.DKGRAY); setPadding(0, 8, 0, 12)
        }
        val save = Button(this).apply {
            text = "Buat gambar emoji & bagikan"
            setOnClickListener { createAndShare() }
        }
        val note = TextView(this).apply {
            text = "Catatan: emoji pada gambar menjadi stiker gambar. Bentuk emoji yang ditampilkan saat memilih mengikuti font emoji perangkat; ini belum mengganti font sistem atau emoji teks di aplikasi lain."
            textSize = 12f; setTextColor(Color.GRAY); setPadding(0, 12, 0, 0)
        }
        root.addView(title); root.addView(subtitle); root.addView(pick)
        root.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(emojiTitle); root.addView(grid); root.addView(emojiLabel); root.addView(save); root.addView(note)
        setContentView(root)
    }

    private fun createAndShare() {
        val original = sourceBitmap
        if (original == null) {
            Toast.makeText(this, "Pilih gambar terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        val mutable = original.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutable)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = mutable.width * 0.18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT
            setShadowLayer(5f, 1f, 2f, Color.argb(100, 0, 0, 0))
        }
        canvas.drawText(chosenEmoji, mutable.width * 0.5f, mutable.height * 0.52f, paint)
        val out = File(cacheDir, "ios_emoji_${System.currentTimeMillis()}.png")
        FileOutputStream(out).use { mutable.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.provider", out)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(share, "Bagikan gambar"))
    }
}
