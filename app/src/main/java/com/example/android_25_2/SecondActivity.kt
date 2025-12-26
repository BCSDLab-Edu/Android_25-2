package com.example.android_25_2

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.example.android_25_2.databinding.ActivitySecondBinding

class SecondActivity : AppCompatActivity() {

    private lateinit var activityBinding: ActivitySecondBinding
    private lateinit var wordViewModel: WordViewModel
    private var wordId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityBinding = DataBindingUtil.setContentView(this, R.layout.activity_second)

        wordViewModel = ViewModelProvider(this)[WordViewModel::class.java]

        wordId = intent.getIntExtra("WORD_ID", -1)
        if (wordId == -1) {
            wordId = null
        }
        val existingWord = intent.getStringExtra("WORD")
        val existingMeaning = intent.getStringExtra("MEANING")

        if (wordId != null) {
            activityBinding.editTextWord.setText(existingWord)
            activityBinding.editTextMeaning.setText(existingMeaning)
        }
        activityBinding.buttonSave.setOnClickListener {
            val word = activityBinding.editTextWord.text.toString()
            val meaning = activityBinding.editTextMeaning.text.toString()

            if (word.isEmpty() || meaning.isEmpty()) {
                Toast.makeText(this, R.string.empty_message, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (wordId != null) {
                val wordEntity = WordEntity(
                    id = wordId!!,
                    word = word,
                    meaning = meaning
                )
                wordViewModel.update(wordEntity)
            } else {
                val wordEntity = WordEntity(word = word, meaning = meaning)
                wordViewModel.insert(wordEntity)
            }

            finish()
        }
    }
}