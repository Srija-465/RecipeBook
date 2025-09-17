package com.example.myrecipebook.myrecipeapp.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.myrecipebook.R
import com.example.myrecipebook.myrecipeapp.data.Recipe
import com.example.myrecipebook.myrecipeapp.ui.viewmodel.RecipeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var recipeViewModel: RecipeViewModel
    private var imageUri: String? = null

    // Persistable read grant
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let {
                // Persist read permission so all screens (and app restarts) can load it
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                imageUri = it.toString()
                findViewById<ImageView>(R.id.recipeImage).setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_recipe)

        recipeViewModel = ViewModelProvider(this)[RecipeViewModel::class.java]

        val titleInput = findViewById<EditText>(R.id.recipeNameInput)
        val ingredientsInput = findViewById<EditText>(R.id.ingredientsEditText)
        val instructionsInput = findViewById<EditText>(R.id.instructionsEditText)
        val imageView = findViewById<ImageView>(R.id.recipeImage)
        val saveBtn = findViewById<Button>(R.id.saveButton)

        imageView.setOnClickListener {
            // SAF picker with persistable grant
            pickImageLauncher.launch(arrayOf("image/*"))
        }

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString()
            val ingredients = ingredientsInput.text.toString()
            val instructions = instructionsInput.text.toString()

            if (title.isNotEmpty() && ingredients.isNotEmpty() && instructions.isNotEmpty()) {
                val recipe = Recipe(
                    title = title,
                    ingredients = ingredients,
                    instructions = instructions,
                    imageUri = imageUri
                )

                CoroutineScope(Dispatchers.IO).launch {
                    recipeViewModel.insert(recipe)
                    withContext(Dispatchers.Main) {
                        setResult(RESULT_OK)
                        finish()
                    }
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
