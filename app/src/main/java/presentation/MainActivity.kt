package presentation

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.example.android_25_2.R
import com.example.android_25_2.databinding.ActivityMainBinding
import data.WordEntity

class MainActivity : AppCompatActivity() {

    private lateinit var activityBinding: ActivityMainBinding
    private lateinit var wordViewModel: WordViewModel
    private lateinit var adapter: WordAdapter
    companion object {
        const val EXTRA_WORD_ID = "WORD_ID"
        const val EXTRA_WORD = "WORD"
        const val EXTRA_MEANING = "MEANING"
        const val EXTRA_IMAGE_PATH = "IMAGE_PATH"
    }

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
                showSelectedWord(word)
            }

            override fun onEditButtonClick(word: WordEntity) {
                val intent = Intent(this@MainActivity, SecondActivity::class.java)
                intent.putExtra(EXTRA_WORD_ID, word.id)
                intent.putExtra(EXTRA_WORD, word.word)
                intent.putExtra(EXTRA_MEANING, word.meaning)
                intent.putExtra(EXTRA_IMAGE_PATH, word.imagePath)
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
    private fun showSelectedWord(word: WordEntity) {
        activityBinding.textViewSelectedWord.visibility = View.VISIBLE
        activityBinding.textViewSelectedMeaning.visibility = View.VISIBLE

        activityBinding.textViewSelectedWord.text = word.word
        activityBinding.textViewSelectedMeaning.text = word.meaning

        word.imagePath.let {
            activityBinding.imageViewSelected.load(it)
            activityBinding.imageViewSelected.visibility = View.VISIBLE
        }
    }
}