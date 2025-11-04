package com.example.mysocialapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mysocialapp.databinding.ActivityMainBinding // Import View Binding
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

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)


        setupStoryRecyclerView()
        setupRecyclerView()


        db.postDao().getAllPosts().observe(this) { posts ->
            posts?.let {
                postAdapter.submitList(it)
            }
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
            Story("sept.en", "https://i.pravatar.cc/150?img=1"),
            Story("rendi_ryu", "https://i.pravatar.cc/150?img=2"),
            Story("robbi_akbar", "https://i.pravatar.cc/150?img=3"),
            Story("irfan_12", "https://i.pravatar.cc/150?img=4"),
            Story("mely_34", "https://i.pravatar.cc/150?img=5"),
            Story("yoga_gntg", "https://i.pravatar.cc/150?img=6")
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


    override fun onEditClick(post: Post) {
        val intent = Intent(this, CreateEditPostActivity::class.java).apply {
            putExtra("postToEdit", post) // Kirim data Post
        }
        createEditPostLauncher.launch(intent)
    }

    override fun onDeleteClick(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Postingan")
            .setMessage("Apakah Anda yakin ingin menghapus postingan ini?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    db.postDao().deletePost(post)
                }
                Toast.makeText(this, "Postingan dihapus!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}