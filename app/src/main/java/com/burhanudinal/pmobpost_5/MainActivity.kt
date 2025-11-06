package com.burhanudinal.pmobpost_5

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.burhanudinal.pmobpost_5.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), PostAdapter.OnPostActionListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter

    private val db by lazy { AppDatabase.getInstance(applicationContext) }
    private val createEditPostLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == RESULT_OK) {
            Toast.makeText(this, "Post diperbarui!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupStoryRecyclerView()
        setupRecyclerView()

        resetDatabaseToDefault()

        db.postDao().getAllPosts().observe(this) { posts ->
            posts?.let { postAdapter.submitList(it) }
        }

        binding.fabAddPost.setOnClickListener {
            val intent = Intent(this, CreateEditPostActivity::class.java)
            createEditPostLauncher.launch(intent)
        }
    }
    private fun setupStoryRecyclerView() {
        storyAdapter = StoryAdapter(this)
        binding.recyclerViewStories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = storyAdapter
        }
        loadDummyStories()
    }
    private fun loadDummyStories() {
        val storyList = listOf(
            Story("jack", "https://i.pravatar.cc/150?img=9"),
            Story("brhaandiin", "https://i.pravatar.cc/150?img=8"),
            Story("azza", "https://i.pravatar.cc/150?img=10"),
            Story("mubarok", "https://i.pravatar.cc/150?img=11"),
            Story("wigati", "https://i.pravatar.cc/150?img=12"),
            Story("ilma", "https://i.pravatar.cc/150?img=14"),
            Story("nabila_sy", "https://i.pravatar.cc/150?img=13")
        )
        storyAdapter.submitList(storyList)
    }
    private fun setupRecyclerView() {
        postAdapter = PostAdapter(this, this)
        binding.recyclerViewPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }
    private fun resetDatabaseToDefault() {
        lifecycleScope.launch(Dispatchers.IO) {
            db.postDao().deleteAllPosts()
            val defaultPosts = listOf(
                Post(
                    username = "jack",
                    profileImageUrl = "https://i.pravatar.cc/150?img=9",
                    postImageUrl = "https://picsum.photos/500/300?random=6",
                    caption = "Liburan ke pantai hari ini 🌊☀️"
                ),
                Post(
                    username = "brhaandiin",
                    profileImageUrl = "https://i.pravatar.cc/150?img=8",
                    postImageUrl = "https://picsum.photos/500/300?random=2",
                    caption = "Ngopi dulu sebelum coding ☕💻"
                ),
                Post(
                    username = "azza",
                    profileImageUrl = "https://i.pravatar.cc/150?img=10",
                    postImageUrl = "https://picsum.photos/500/300?random=7",
                    caption = "Menikmati keindahan di hutan 🌲🍃"
                )
            )
            db.postDao().insertPosts(defaultPosts)
        }
    }

    override fun onEditClick(post: Post) {
        val intent = Intent(this, CreateEditPostActivity::class.java).apply {
            putExtra("postToEdit", post)
        }
        createEditPostLauncher.launch(intent)
    }

    override fun onDeleteClick(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Postingan")
            .setMessage("Apakah Anda yakin ingin menghapus postingan milik ${post.username}?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    db.postDao().deletePost(post)
                }
                Toast.makeText(this, "Hapus ${post.username} ", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
