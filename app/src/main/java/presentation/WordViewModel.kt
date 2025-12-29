package presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import data.WordDao
import data.WordDatabase
import data.WordEntity
import kotlinx.coroutines.launch

class WordViewModel(application: Application) : AndroidViewModel(application) {

    private val wordDao: WordDao
    val allWords: LiveData<List<WordEntity>>

    init {
        val database = WordDatabase.getDatabase(application)
        wordDao = database.wordDao()
        allWords = wordDao.getAll()
    }

    fun insert(word: WordEntity) = viewModelScope.launch {
        wordDao.insert(word)
    }

    fun update(word: WordEntity) = viewModelScope.launch {
        wordDao.update(word)
    }

    fun delete(word: WordEntity) = viewModelScope.launch {
        wordDao.delete(word)
    }
}