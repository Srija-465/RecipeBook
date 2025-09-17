package com.example.myrecipebook.myrecipeapp.ui



import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myrecipebook.R
import com.example.myrecipebook.myrecipeapp.adapter.RecipeAdapter
import com.example.myrecipebook.myrecipeapp.data.Recipe
import com.example.myrecipebook.myrecipeapp.ui.viewmodel.RecipeViewModel
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var recipeViewModel: RecipeViewModel
    private lateinit var adapter: RecipeAdapter

    private val addRecipeLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                loadRecipes()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recipeViewModel = ViewModelProvider(this)[RecipeViewModel::class.java]

        val recyclerView = findViewById<RecyclerView>(R.id.recipesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize adapter with like callback
        adapter = RecipeAdapter(
            recipes = emptyList(),
            onItemClick = { recipe ->
                val intent = Intent(this, RecipeDetailsActivity::class.java)
                intent.putExtra("RECIPE_ID", recipe.id)
                startActivity(intent)
            },
            onItemLongClick = { recipe ->
                showDeleteConfirmationDialog(recipe)
                true
            },
            onLikeClick = { updatedRecipe ->
                // Update database when like is clicked
                CoroutineScope(Dispatchers.IO).launch {
                    recipeViewModel.update(updatedRecipe)
                    withContext(Dispatchers.Main) {
                        loadRecipes() // refresh list
                    }
                }
            }
        )

        recyclerView.adapter = adapter

        findViewById<ExtendedFloatingActionButton>(R.id.addRecipeButton).setOnClickListener {
            val intent = Intent(this, AddRecipeActivity::class.java)
            addRecipeLauncher.launch(intent)
        }

        loadRecipes()
    }

    private fun loadRecipes() {
        CoroutineScope(Dispatchers.IO).launch {
            val recipes = recipeViewModel.getAllRecipes()
            withContext(Dispatchers.Main) {
                adapter.setRecipes(recipes)
            }
        }
    }

    private fun showDeleteConfirmationDialog(recipe: Recipe) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Delete Recipe")
            .setMessage("Do you want to delete this recipe? \n'${recipe.title}'")
            .setPositiveButton("Yes") { _, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    recipeViewModel.delete(recipe)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Recipe deleted!", Toast.LENGTH_SHORT).show()
                        loadRecipes()
                    }
                }
            }
            .setNegativeButton("No", null)
            .create()
        dialog.show()
    }
}
