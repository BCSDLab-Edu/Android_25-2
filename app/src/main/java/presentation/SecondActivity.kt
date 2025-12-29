package presentation

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.android_25_2.databinding.ActivitySecondBinding
import androidx.core.net.toUri
import android.Manifest
import com.example.android_25_2.R
import data.WordEntity

class SecondActivity : AppCompatActivity() {

    private lateinit var activityBinding: ActivitySecondBinding
    private lateinit var wordViewModel: WordViewModel
    private var wordId: Int? = null
    private var selectedImageUri: Uri? = null
    lateinit var pickImage: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityBinding = DataBindingUtil.setContentView(this, R.layout.activity_second)

        pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                activityBinding.imageViewPreview.load(it)
            }
        }

        wordViewModel = ViewModelProvider(this)[WordViewModel::class.java]

        wordId = intent.getIntExtra(MainActivity.EXTRA_WORD_ID, -1)
        val existingWord = intent.getStringExtra(MainActivity.EXTRA_WORD)
        val existingMeaning = intent.getStringExtra(MainActivity.EXTRA_MEANING)
        val existingImagePath = intent.getStringExtra(MainActivity.EXTRA_IMAGE_PATH)

        if (wordId != null) {
            activityBinding.editTextWord.setText(existingWord)
            activityBinding.editTextMeaning.setText(existingMeaning)
            existingImagePath?.let {
                activityBinding.imageViewPreview.load(it)
            }
        }

        activityBinding.buttonSelectImage.setOnClickListener {
            permissionCheck()
        }

        activityBinding.buttonSave.setOnClickListener {
            val word = activityBinding.editTextWord.text.toString()
            val meaning = activityBinding.editTextMeaning.text.toString()

            if (word.isEmpty() || meaning.isEmpty()) {
                Toast.makeText(this, R.string.empty_message, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imagePath: String = when {
                selectedImageUri != null -> selectedImageUri.toString()
                existingImagePath != null -> existingImagePath
                else -> ""
            }

            if (wordId != null && wordId != -1) {
                val wordEntity = WordEntity(
                    id = wordId!!,
                    word = word,
                    meaning = meaning,
                    imagePath = imagePath
                )
                wordViewModel.update(wordEntity)
            } else {
                val wordEntity = WordEntity(
                    word = word,
                    meaning = meaning,
                    imagePath = imagePath
                )
                wordViewModel.insert(wordEntity)
            }
            finish()
        }
    }
    private fun permissionCheck() {
        val mediaPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, mediaPermission)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this, arrayOf(mediaPermission), 1000
            )

            if (!ActivityCompat.shouldShowRequestPermissionRationale(this, mediaPermission)) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData("package:${packageName}".toUri())
                startActivity(intent)
            }
        } else {
            pickImage.launch("image/*")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1000) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImage.launch("image/*")
            }
        }
    }
}