package com.burhanudinal.pmobpost_5

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.burhanudinal.pmobpost_5.databinding.ActivityCreateEditPostBinding // Import View Binding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.apply
import kotlin.collections.isNotEmpty
import kotlin.jvm.java
import kotlin.let
import kotlin.ranges.random
import kotlin.text.isEmpty
import kotlin.text.isNotEmpty
import kotlin.text.trim
import kotlin.toString


class CreateEditPostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEditPostBinding
    private val db by lazy { AppDatabase.getInstance(applicationContext) }

    private var selectedImageUri: Uri? = null
    private var postToEdit: Post? = null

    companion object {
        private const val REQUEST_PERMISSION = 100
    }


    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.imageViewSelected.setImageURI(it)
            binding.imageViewSelected.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEditPostBinding.inflate(layoutInflater)
        setContentView(binding.root)


        postToEdit = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("postToEdit", Post::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("postToEdit")
        }

        if (postToEdit != null) {
            setupEditMode()
        }

        binding.btnChooseImage.setOnClickListener { requestImagePick() }
        binding.btnSave.setOnClickListener { savePost() }
    }

    private fun setupEditMode() {
        binding.tvTitle.text = "Edit Postingan"
        binding.etUsername.setText(postToEdit?.username)
        binding.etCaption.setText(postToEdit?.caption)

        postToEdit?.postImageUrl?.let {
            if (it.isNotEmpty()) {
                selectedImageUri = Uri.parse(it)
                Glide.with(this).load(selectedImageUri).into(binding.imageViewSelected)
                binding.imageViewSelected.visibility = View.VISIBLE
            }
        }
    }

    private fun requestImagePick() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickImage()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(permission), REQUEST_PERMISSION)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            pickImage()
        } else {
            Toast.makeText(this, "Izin penyimpanan dibutuhkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pickImage() {
        pickImageLauncher.launch("image/*")
    }

    private fun savePost() {
        val username = binding.etUsername.text.toString().trim()
        val caption = binding.etCaption.text.toString().trim()

        if (username.isEmpty() || caption.isEmpty()) {
            Toast.makeText(this, "Kolom tidak boleh kosong, harus diisi semua!", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedImageUri == null && postToEdit == null) {
            Toast.makeText(this, "Silakan pilih gambar terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return
        }

        val postImageUrlString = selectedImageUri?.toString() ?: postToEdit?.postImageUrl ?: ""
        val profileImageUrl = "https://i.pravatar.cc/150?img=${(1..10).random()}"

        lifecycleScope.launch(Dispatchers.IO) {
            if (postToEdit == null) {
                val newPost = Post(
                    username = username,
                    profileImageUrl = profileImageUrl,
                    postImageUrl = postImageUrlString,
                    caption = caption
                )
                db.postDao().insertPost(newPost)
            } else {
                val updatedPost = postToEdit!!.apply {
                    this.username = username
                    this.caption = caption
                    this.postImageUrl = postImageUrlString
                }
                db.postDao().updatePost(updatedPost)
            }

            withContext(Dispatchers.Main) {
                finish()
            }
        }
    }

}