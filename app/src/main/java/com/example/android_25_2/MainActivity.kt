package com.example.android_25_2

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.android_25_2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var activityBinding: ActivityMainBinding
    private lateinit var wordViewModel: WordViewModel
    private lateinit var adapter: WordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        activityBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(activityBinding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        wordViewModel = ViewModelProvider(this)[WordViewModel::class.java]
        adapter = WordAdapter()
        activityBinding.recyclerView.adapter = adapter
        activityBinding.recyclerView.layoutManager = LinearLayoutManager(this)

        activityBinding.buttonAdd.setOnClickListener {
            startActivity(Intent(this, SecondActivity::class.java))
        }

        wordViewModel.allWords.observe(this) { words ->
            adapter.setWords(words)
        }

        adapter.setOnWordItemClickListener(object : WordAdapter.OnWordItemClickListener{
            override fun onWordItemClick(position: Int, word: WordEntity) {
                adapter.moveToTop(position)
                activityBinding.recyclerView.scrollToPosition(0)
            }

            override fun onEditButtonClick(word: WordEntity) {
                val intent = Intent(this@MainActivity, SecondActivity::class.java)
                intent.putExtra("WORD_ID", word.id)
                intent.putExtra("WORD", word.word)
                intent.putExtra("MEANING", word.meaning)
                startActivity(intent)
            }

            override fun onDeleteButtonClick(word: WordEntity) {
                wordViewModel.delete(word)
            }
        })

        activityBinding.buttonAdd.setOnClickListener{
            startActivity(Intent(this, SecondActivity::class.java))
        }

        wordViewModel.allWords.observe(this) {words ->
            adapter.setWords(words)
        }
    }
}