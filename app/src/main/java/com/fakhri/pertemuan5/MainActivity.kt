package com.fakhri.pertemuan5

import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Toast
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import com.fakhri.pertemuan5.databinding.ActivityMainBinding
import com.fakhri.pertemuan5.databinding.DialogBinding

class MainActivity : AppCompatActivity() {

    private lateinit var tlAdapter: AdapterTl
    private lateinit var hlAdapter: AdapterHl
    private lateinit var tlList: MutableList<ItemTl>
    private lateinit var binding: ActivityMainBinding
    private var imagePreview: android.widget.ImageView? = null
    private var selectedImageUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            imagePreview?.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tlList = mutableListOf(
            ItemTl("cristiano", R.drawable.cr_pp, R.drawable.cr_post, "Goal in UCL Final"),
            ItemTl("goyounjung", R.drawable.gyj_pp, R.drawable.gyj_post, "Pemotretan Hari Ini"),
            ItemTl("nickyboyyy07", R.drawable.kiboy_pp, R.drawable.kiboy_post, "MSC Champion 2023"),
            ItemTl("realmadrid", R.drawable.rm_pp, R.drawable.rm_post, "UCL Champion 2018"),
            ItemTl("onic.esports", R.drawable.onic_pp, R.drawable.onic_post, "MPL Champion S16")
        )

        val hlList = listOf(
            ItemHl("cristiano", R.drawable.cr_pp),
            ItemHl("goyounjung", R.drawable.gyj_pp),
            ItemHl("nickyboyyy07", R.drawable.kiboy_pp),
            ItemHl("realmadrid", R.drawable.rm_pp),
            ItemHl("onic.esports", R.drawable.onic_pp)
        )

        tlAdapter = AdapterTl(tlList,
            onEdit = { post -> showEditDialog(post) },
            onDelete = { post ->
                val index = tlList.indexOf(post)
                if (index != -1) {
                    tlList.removeAt(index)
                    tlAdapter.notifyItemRemoved(index)
                    Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
                }
            }
        )

        hlAdapter = AdapterHl(hlList)

        binding.apply {
            recyclerViewTl.adapter = tlAdapter
            recyclerViewTl.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.VERTICAL, false)

            recyclerViewHl.adapter = hlAdapter
            recyclerViewHl.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)

            btnAddPost.setOnClickListener { showAddDialog() }
        }
    }

    private fun showAddDialog() {
        val addBinding = DialogBinding.inflate(LayoutInflater.from(this))
        imagePreview = addBinding.imagePreview
        selectedImageUri = null

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Post Baru")
            .setView(addBinding.root)
            .create()

        addBinding.apply {
            imagePreview.setImageResource(R.drawable.cr_post)
            btnSelectImage.setOnClickListener {
                galleryLauncher.launch("image/*")
            }
            btnSavePost.setOnClickListener {
                val username = inputUsername.text.toString().trim()
                val caption = inputCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {
                    val newPost = ItemTl(
                        username = username,
                        profileImage = R.drawable.cr_pp,
                        postImage = R.drawable.cr_post,
                        caption = caption,
                        postImageUri = selectedImageUri
                    )
                    tlList.add(0, newPost)
                    tlAdapter.notifyItemInserted(0)
                    binding.recyclerViewTl.scrollToPosition(0)
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@MainActivity, "Isi semua kolom terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun showEditDialog(post: ItemTl) {
        val editBinding = DialogBinding.inflate(LayoutInflater.from(this))
        imagePreview = editBinding.imagePreview
        editBinding.inputUsername.setText(post.username)
        editBinding.inputCaption.setText(post.caption)

        if (post.postImageUri != null) {
            imagePreview?.setImageURI(post.postImageUri)
        } else {
            imagePreview?.setImageResource(post.postImage)
        }

        selectedImageUri = null

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Post")
            .setView(editBinding.root)
            .create()

        editBinding.apply {
            btnSelectImage.setOnClickListener {
                galleryLauncher.launch("image/*")
            }
            btnSavePost.setOnClickListener {
                val newUsername = inputUsername.text.toString().trim()
                val newCaption = inputCaption.text.toString().trim()

                if (newUsername.isNotEmpty() && newCaption.isNotEmpty()) {
                    val index = tlList.indexOf(post)
                    if (index != -1) {
                        tlList[index] = post.copy(
                            username = newUsername,
                            caption = newCaption,
                            postImageUri = selectedImageUri ?: post.postImageUri
                        )
                        tlAdapter.notifyItemChanged(index)
                        dialog.dismiss()
                        Toast.makeText(this@MainActivity, "Post diperbarui", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Isi semua kolom terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}