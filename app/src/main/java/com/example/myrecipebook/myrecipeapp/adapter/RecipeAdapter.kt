package com.example.myrecipebook.myrecipeapp.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myrecipebook.R
import com.example.myrecipebook.myrecipeapp.data.Recipe

class RecipeAdapter(
    private var recipes: List<Recipe>,
    private val onItemClick: (Recipe) -> Unit,
    private val onItemLongClick: (Recipe) -> Boolean,
    private val onLikeClick: (Recipe) -> Unit // ✅ new callback for like button
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.recipeTitle)
        val recipeImage: ImageView = itemView.findViewById(R.id.recipeImage)
        val likeButton: ImageButton = itemView.findViewById(R.id.likeButton) // ✅ added
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.recipe_item, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]

        // Title
        holder.titleText.text = recipe.title

        // Image
        if (!recipe.imageUri.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(Uri.parse(recipe.imageUri))
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(holder.recipeImage)
        } else {
            holder.recipeImage.setImageResource(R.drawable.placeholder)
        }

        // Set initial like state
        holder.likeButton.isSelected = recipe.isFavorite

        // Toggle favorite on click
        holder.likeButton.setOnClickListener {
            holder.likeButton.isSelected = !holder.likeButton.isSelected
            val updatedRecipe = recipe.copy(isFavorite = holder.likeButton.isSelected)
            onLikeClick(updatedRecipe)
        }

        // Normal click
        holder.itemView.setOnClickListener { onItemClick(recipe) }

        // Long click (must return Boolean)
        holder.itemView.setOnLongClickListener { onItemLongClick(recipe) }
    }

    override fun getItemCount(): Int = recipes.size

    fun setRecipes(newRecipes: List<Recipe>) {
        this.recipes = newRecipes
        notifyDataSetChanged()
    }
}
