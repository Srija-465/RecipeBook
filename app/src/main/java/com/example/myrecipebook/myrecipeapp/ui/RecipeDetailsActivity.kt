package com.example.myrecipebook.myrecipeapp.ui

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.myrecipebook.R
import com.example.myrecipebook.myrecipeapp.ui.viewmodel.RecipeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class RecipeDetailsActivity : AppCompatActivity() {

    private lateinit var recipeViewModel: RecipeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.each_recipe_details)

        recipeViewModel = ViewModelProvider(this)[RecipeViewModel::class.java]

        val recipeId = intent.getIntExtra("RECIPE_ID", -1)
        val titleText = findViewById<TextView>(R.id.recipeTitle)
        val imageView = findViewById<ImageView>(R.id.recipeImage)
        val ingredientsContainer = findViewById<LinearLayout>(R.id.ingredientsContainer)
        val instructionsContainer = findViewById<LinearLayout>(R.id.instructionsContainer)

        if (recipeId != -1) {
            lifecycleScope.launch {
                val recipe = recipeViewModel.getRecipeById(recipeId)
                recipe?.let {
                    titleText.text = it.title

                    if (!it.imageUri.isNullOrEmpty()) {
                        Glide.with(this@RecipeDetailsActivity)
                            .load(it.imageUri) // String works fine
                            .placeholder(R.drawable.placeholder)
                            .error(R.drawable.placeholder)
                            .into(imageView)
                    } else {
                        imageView.setImageResource(R.drawable.placeholder)
                    }

                    ingredientsContainer.removeAllViews()
                    ingredientsContainer.addView(TextView(this@RecipeDetailsActivity).apply {
                        text = it.ingredients
                        textSize = 16f
                        setPadding(8, 8, 8, 8)
                    })

                    instructionsContainer.removeAllViews()
                    instructionsContainer.addView(TextView(this@RecipeDetailsActivity).apply {
                        text = it.instructions
                        textSize = 16f
                        setPadding(8, 8, 8, 8)
                    })
                }
            }
        }
    }
}
