package presentation

import android.view.ViewGroup
import android.view.LayoutInflater
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.android_25_2.databinding.ItemBinding
import data.WordEntity

class WordAdapter: RecyclerView.Adapter<WordAdapter.WordViewHolder>(){

    private var words = emptyList<WordEntity>()

    interface OnWordItemClickListener {
        fun onWordItemClick(position: Int, word: WordEntity)
        fun onEditButtonClick(word: WordEntity)
        fun onDeleteButtonClick(word: WordEntity)
    }

    private var listener: OnWordItemClickListener? = null
    fun setOnWordItemClickListener(listener: OnWordItemClickListener) {
        this.listener = listener
    }

    inner class WordViewHolder(val binding: ItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val binding = ItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val word = words[position]
        holder.binding.word = word
        holder.binding.executePendingBindings()

        word.imagePath?.let { path ->
            holder.binding.imageView.load(path)
        }

        holder.binding.root.setOnClickListener {
            listener?.onWordItemClick(holder.adapterPosition, word)
        }

        holder.binding.buttonEdit.setOnClickListener {
            listener?.onEditButtonClick(word)
        }

        holder.binding.buttonDelete.setOnClickListener {
            listener?.onDeleteButtonClick(word)
        }
    }

    override fun getItemCount() = words.size

    fun setWords(newWords: List<WordEntity>) {
        this.words = newWords
        notifyDataSetChanged()
    }

    fun getWord(position: Int): WordEntity {
        return words[position]
    }

    fun moveToTop(position: Int) {
        val word = words[position]
        val currentList = words.toMutableList()
        currentList.removeAt(position)
        currentList.add(0, word)
        words = currentList

        notifyItemMoved(position, 0)
    }
}