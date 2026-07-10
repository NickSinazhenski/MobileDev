package com.example.cocktaillab

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.WindowCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class RecipeType {
    CLASSIC,
    CUSTOM
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}

data class CocktailRecipe(
    val id: Long,
    val name: String,
    val type: RecipeType,
    val ingredients: List<String>,
    val instructions: String,
    val difficulty: Difficulty,
    val isUnlocked: Boolean
)

class CocktailRepository(context: Context) {
    private val file = File(context.filesDir, "cocktail_recipes.json")

    fun loadRecipes(): MutableList<CocktailRecipe> {
        if (!file.exists()) {
            val starter = starterRecipes().toMutableList()
            saveRecipes(starter)
            return starter
        }

        return runCatching {
            val array = JSONArray(file.readText())
            val savedRecipes = MutableList(array.length()) { index ->
                val item = array.getJSONObject(index)
                CocktailRecipe(
                    id = item.getLong("id"),
                    name = item.getString("name"),
                    type = RecipeType.valueOf(item.getString("type")),
                    ingredients = item.getJSONArray("ingredients").toStringList(),
                    instructions = item.getString("instructions"),
                    difficulty = Difficulty.valueOf(item.getString("difficulty")),
                    isUnlocked = item.getBoolean("isUnlocked")
                )
            }
            mergeStarterRecipes(savedRecipes)
        }.getOrElse {
            starterRecipes().toMutableList()
        }
    }

    fun saveRecipes(recipes: List<CocktailRecipe>) {
        val array = JSONArray()
        recipes.forEach { recipe ->
            array.put(
                JSONObject()
                    .put("id", recipe.id)
                    .put("name", recipe.name)
                    .put("type", recipe.type.name)
                    .put("ingredients", JSONArray(recipe.ingredients))
                    .put("instructions", recipe.instructions)
                    .put("difficulty", recipe.difficulty.name)
                    .put("isUnlocked", recipe.isUnlocked)
            )
        }
        file.writeText(array.toString(2))
    }

    private fun JSONArray.toStringList(): List<String> {
        return List(length()) { index -> getString(index) }
    }

    private fun mergeStarterRecipes(savedRecipes: MutableList<CocktailRecipe>): MutableList<CocktailRecipe> {
        val existingNames = savedRecipes.map { it.name.lowercase() }.toSet()
        val newRecipes = starterRecipes().filter { it.name.lowercase() !in existingNames }
        if (newRecipes.isNotEmpty()) {
            savedRecipes.addAll(newRecipes)
            saveRecipes(savedRecipes)
        }
        return savedRecipes
    }

    private fun starterRecipes(): List<CocktailRecipe> {
        return listOf(
            CocktailRecipe(
                id = 101L,
                name = "Mojito",
                type = RecipeType.CLASSIC,
                ingredients = listOf("white rum", "lime", "mint", "sugar", "soda"),
                instructions = "Muddle mint, lime and sugar, add rum and ice, then top with soda.",
                difficulty = Difficulty.EASY,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 102L,
                name = "Gin Tonic",
                type = RecipeType.CLASSIC,
                ingredients = listOf("gin", "tonic", "lime"),
                instructions = "Pour gin over ice, add tonic, and garnish with lime.",
                difficulty = Difficulty.EASY,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 103L,
                name = "Sex on the Beach",
                type = RecipeType.CLASSIC,
                ingredients = listOf("vodka", "peach schnapps", "orange juice", "cranberry juice"),
                instructions = "Shake all ingredients with ice and pour into a tall glass.",
                difficulty = Difficulty.EASY,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 104L,
                name = "Bloody Mary",
                type = RecipeType.CLASSIC,
                ingredients = listOf("vodka", "tomato juice", "lemon", "tabasco", "salt", "pepper"),
                instructions = "Stir vodka, tomato juice, lemon and spices with ice.",
                difficulty = Difficulty.MEDIUM,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 105L,
                name = "Irish Coffee",
                type = RecipeType.CLASSIC,
                ingredients = listOf("irish whiskey", "coffee", "sugar", "cream"),
                instructions = "Mix hot coffee with whiskey and sugar, then float cream on top.",
                difficulty = Difficulty.MEDIUM,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 106L,
                name = "Margarita",
                type = RecipeType.CLASSIC,
                ingredients = listOf("tequila", "triple sec", "lime", "salt"),
                instructions = "Shake tequila, triple sec and lime with ice. Serve with a salted rim.",
                difficulty = Difficulty.MEDIUM,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 107L,
                name = "Daiquiri",
                type = RecipeType.CLASSIC,
                ingredients = listOf("white rum", "lime", "sugar"),
                instructions = "Shake rum, lime and sugar with ice, then strain.",
                difficulty = Difficulty.EASY,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 108L,
                name = "Pina Colada",
                type = RecipeType.CLASSIC,
                ingredients = listOf("white rum", "pineapple juice", "coconut cream"),
                instructions = "Blend rum, pineapple juice and coconut cream with ice.",
                difficulty = Difficulty.MEDIUM,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 109L,
                name = "Mint Spark",
                type = RecipeType.CUSTOM,
                ingredients = listOf("lime", "mint", "soda"),
                instructions = "Muddle lime with mint, add ice, then top with soda.",
                difficulty = Difficulty.EASY,
                isUnlocked = true
            ),
            CocktailRecipe(
                id = 110L,
                name = "Berry Fresh",
                type = RecipeType.CUSTOM,
                ingredients = listOf("strawberry", "lemon", "soda"),
                instructions = "Shake strawberry and lemon with ice, then add soda.",
                difficulty = Difficulty.EASY,
                isUnlocked = false
            ),
            CocktailRecipe(
                id = 111L,
                name = "Coffee Night",
                type = RecipeType.CUSTOM,
                ingredients = listOf("coffee", "cream", "vanilla"),
                instructions = "Stir cold coffee with cream and vanilla over ice.",
                difficulty = Difficulty.MEDIUM,
                isUnlocked = false
            )
        )
    }
}

class MainActivity : Activity() {
    private lateinit var repository: CocktailRepository
    private lateinit var recipes: MutableList<CocktailRecipe>
    private var screen = "recipes"
    private var selectedId = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        makeMainScreenEdgeToEdge(window)

        repository = CocktailRepository(applicationContext)
        recipes = repository.loadRecipes()

        screen = savedInstanceState?.getString("screen") ?: "recipes"
        selectedId = savedInstanceState?.getLong("selectedId") ?: -1L
        showCurrentScreen()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("screen", screen)
        outState.putLong("selectedId", selectedId)
        super.onSaveInstanceState(outState)
    }

    private fun showCurrentScreen() {
        when (screen) {
            "details" -> {
                val recipe = findSelectedRecipe()
                if (recipe == null) {
                    showRecipes()
                } else {
                    showDetails(recipe)
                }
            }
            "edit" -> showEdit(findSelectedRecipe())
            "mix" -> showMixLab()
            else -> showRecipes()
        }
    }

    private fun showRecipes() {
        screen = "recipes"
        val root = verticalRoot()
        root.addView(toolbar("Cocktail Lab"))

        val content = LinearLayout(this).vertical().withPadding(16)
        content.addView(title("Recipe book"))
        content.addView(text("${recipes.count { it.isUnlocked }} of ${recipes.size} recipes unlocked"))
        content.addView(text("Types: Classic and Custom"))

        val actions = LinearLayout(this).horizontal()
        actions.addView(button("Add recipe") {
            selectedId = -1L
            showEdit(null)
        })
        actions.addView(button("Mix Lab") {
            showMixLab()
        })
        content.addView(actions)

        recipes.forEach { recipe ->
            content.addView(recipeCard(recipe))
        }

        root.addView(scroll(content))
        setContentView(root)
    }

    private fun recipeCard(recipe: CocktailRecipe): View {
        val card = LinearLayout(this).vertical().withPadding(14)
        card.setBackgroundColor(Color.WHITE)
        card.setOnClickListener {
            selectedId = recipe.id
            showDetails(recipe)
        }

        card.addView(title(recipe.name))
        card.addView(text("${recipe.type.label()} | ${recipe.difficulty.label()} | ${if (recipe.isUnlocked) "Unlocked" else "Locked"}"))
        if (recipe.isUnlocked) {
            card.addView(text(recipe.ingredients.joinToString(", ")))
        } else {
            card.addView(text("Ingredients hidden until unlocked."))
        }
        card.addView(button("Delete") {
            recipes.remove(recipe)
            saveAndRefreshList()
        })
        card.layoutParams = LinearLayout.LayoutParams(match(), wrap()).apply {
            setMargins(0, 10.dp(), 0, 10.dp())
        }
        return card
    }

    private fun showDetails(recipe: CocktailRecipe) {
        screen = "details"
        selectedId = recipe.id

        val root = verticalRoot()
        root.addView(toolbar("Recipe Details", true) { showRecipes() })

        val content = LinearLayout(this).vertical().withPadding(16)
        content.addView(bigTitle(recipe.name))
        content.addView(detail("Type", recipe.type.label()))
        content.addView(detail("Difficulty", recipe.difficulty.label()))
        content.addView(detail("Status", if (recipe.isUnlocked) "Unlocked" else "Locked"))
        if (recipe.isUnlocked) {
            content.addView(detail("Ingredients", recipe.ingredients.joinToString(", ")))
            content.addView(detail("Instructions", recipe.instructions))
        } else {
            content.addView(detail("Ingredients", "Hidden. Find the right mix in Mix Lab to unlock this recipe."))
            content.addView(detail("Instructions", "Locked until the recipe is discovered."))
        }

        val actions = LinearLayout(this).horizontal()
        actions.addView(button("Edit") { showEdit(recipe) })
        actions.addView(button("Delete") {
            recipes.remove(recipe)
            saveAndRefreshList()
        })
        content.addView(actions)

        root.addView(scroll(content))
        setContentView(root)
    }

    private fun showEdit(recipe: CocktailRecipe?) {
        screen = "edit"
        selectedId = recipe?.id ?: -1L

        val root = verticalRoot()
        root.addView(toolbar(if (recipe == null) "Add Recipe" else "Edit Recipe", true) {
            if (recipe == null) showRecipes() else showDetails(recipe)
        })

        val content = LinearLayout(this).vertical().withPadding(16)
        val name = editText("Name", recipe?.name.orEmpty())
        val ingredients = editText("Ingredients, separated by comma", recipe?.ingredients?.joinToString(", ").orEmpty())
        val instructions = editText("Instructions", recipe?.instructions.orEmpty())
        val typeSpinner = spinner(RecipeType.entries.map { it.label() }, recipe?.type?.ordinal ?: 0)
        val difficultySpinner = spinner(Difficulty.entries.map { it.label() }, recipe?.difficulty?.ordinal ?: 0)

        content.addView(label("Name"))
        content.addView(name)
        content.addView(label("Type"))
        content.addView(typeSpinner)
        if (recipe != null) {
            typeSpinner.isEnabled = false
            content.addView(text("Type is fixed after creation."))
        }
        content.addView(label("Ingredients"))
        content.addView(ingredients)
        content.addView(label("Instructions"))
        content.addView(instructions)
        content.addView(label("Difficulty"))
        content.addView(difficultySpinner)

        content.addView(button("Save") {
            val parsedIngredients = ingredients.text.toString()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            if (name.text.isBlank() || parsedIngredients.isEmpty() || instructions.text.isBlank()) {
                Toast.makeText(this, "Fill name, ingredients and instructions.", Toast.LENGTH_SHORT).show()
                return@button
            }

            val saved = CocktailRecipe(
                id = recipe?.id ?: System.currentTimeMillis(),
                name = name.text.toString().trim(),
                type = recipe?.type ?: RecipeType.entries[typeSpinner.selectedItemPosition],
                ingredients = parsedIngredients,
                instructions = instructions.text.toString().trim(),
                difficulty = Difficulty.entries[difficultySpinner.selectedItemPosition],
                isUnlocked = recipe?.isUnlocked ?: true
            )

            val index = recipes.indexOfFirst { it.id == saved.id }
            if (index >= 0) {
                recipes[index] = saved
            } else {
                recipes.add(0, saved)
            }
            repository.saveRecipes(recipes)
            showDetails(saved)
        })

        root.addView(scroll(content))
        setContentView(root)
    }

    private fun showMixLab() {
        screen = "mix"
        val selected = mutableSetOf<String>()
        val allIngredients = (baseIngredients() +
            recipes.flatMap { it.ingredients })
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val root = verticalRoot()
        root.addView(toolbar("Mix Lab", true) { showRecipes() })

        val content = LinearLayout(this).vertical().withPadding(16)
        content.addView(bigTitle("Select ingredients"))

        allIngredients.forEach { ingredient ->
            val checkBox = CheckBox(this).apply {
                text = ingredient
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selected.add(ingredient) else selected.remove(ingredient)
                }
            }
            content.addView(checkBox)
        }

        val result = text("Choose ingredients and press Mix.")
        content.addView(button("Mix") {
            val selectedKey = selected.toList().normalizedKey()
            val match = recipes.firstOrNull { recipe ->
                recipe.ingredients.normalizedKey() == selectedKey
            }

            result.text = when {
                match == null -> "No recipe found for this mix."
                match.isUnlocked -> "${match.name} is already unlocked."
                else -> {
                    val index = recipes.indexOfFirst { it.id == match.id }
                    recipes[index] = match.copy(isUnlocked = true)
                    repository.saveRecipes(recipes)
                    "Recipe unlocked: ${match.name}"
                }
            }
        })
        content.addView(result)

        root.addView(scroll(content))
        setContentView(root)
    }

    private fun findSelectedRecipe(): CocktailRecipe? {
        return recipes.firstOrNull { it.id == selectedId }
    }

    private fun saveAndRefreshList() {
        repository.saveRecipes(recipes)
        showRecipes()
    }

    private fun toolbar(title: String, back: Boolean = false, onBack: (() -> Unit)? = null): View {
        val bar = LinearLayout(this).horizontal().withPadding(12)
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setBackgroundColor(Color.rgb(245, 238, 226))

        if (back) {
            bar.addView(button("< Back") { onBack?.invoke() })
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 20f
            setTextColor(Color.rgb(30, 30, 30))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, wrap(), 1f)
        }
        bar.addView(titleView)
        return bar
    }

    private fun detail(label: String, value: String): View {
        val box = LinearLayout(this).vertical()
        box.addView(label(label))
        box.addView(text(value))
        return box
    }

    private fun verticalRoot(): LinearLayout {
        return LinearLayout(this).vertical().apply {
            setBackgroundColor(Color.rgb(255, 251, 245))
            fitsSystemWindows = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setOnApplyWindowInsetsListener { view, insets ->
                    val status = insets.getInsets(android.view.WindowInsets.Type.statusBars())
                    view.setPadding(0, status.top, 0, 0)
                    insets
                }
            }
        }
    }

    private fun scroll(content: View): ScrollView {
        return ScrollView(this).apply {
            addView(content)
            layoutParams = LinearLayout.LayoutParams(match(), 0, 1f)
        }
    }

    private fun button(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            setOnClickListener { onClick() }
        }
    }

    private fun editText(hintText: String, value: String): EditText {
        return EditText(this).apply {
            hint = hintText
            setText(value)
            layoutParams = LinearLayout.LayoutParams(match(), wrap())
        }
    }

    private fun spinner(items: List<String>, selectedIndex: Int): Spinner {
        return Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, items)
            setSelection(selectedIndex)
        }
    }

    private fun title(value: String): TextView {
        return text(value).apply {
            textSize = 18f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun bigTitle(value: String): TextView {
        return text(value).apply {
            textSize = 24f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun label(value: String): TextView {
        return text(value).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun text(value: String): TextView {
        return TextView(this).apply {
            text = value
            textSize = 16f
            setTextColor(Color.rgb(40, 40, 40))
            layoutParams = LinearLayout.LayoutParams(match(), wrap()).apply {
                setMargins(0, 8.dp(), 0, 8.dp())
            }
        }
    }
}

private fun makeMainScreenEdgeToEdge(window: Window) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
}

private fun LinearLayout.vertical(): LinearLayout {
    orientation = LinearLayout.VERTICAL
    layoutParams = LinearLayout.LayoutParams(match(), match())
    return this
}

private fun LinearLayout.horizontal(): LinearLayout {
    orientation = LinearLayout.HORIZONTAL
    layoutParams = LinearLayout.LayoutParams(match(), wrap())
    return this
}

private fun LinearLayout.withPadding(dp: Int): LinearLayout {
    val value = dp.dp()
    setPadding(value, value, value, value)
    return this
}

private fun List<String>.normalizedKey(): String {
    return map { it.trim().lowercase() }
        .filter { it.isNotBlank() }
        .sorted()
        .joinToString("|")
}

private fun baseIngredients(): List<String> {
    return listOf(
        "vodka",
        "gin",
        "white rum",
        "tequila",
        "irish whiskey",
        "peach schnapps",
        "triple sec",
        "tonic",
        "soda",
        "lime",
        "lemon",
        "mint",
        "sugar",
        "salt",
        "pepper",
        "tabasco",
        "orange juice",
        "cranberry juice",
        "tomato juice",
        "pineapple juice",
        "coconut cream",
        "coffee",
        "cream",
        "vanilla",
        "strawberry"
    )
}

private fun RecipeType.label(): String {
    return when (this) {
        RecipeType.CLASSIC -> "Classic"
        RecipeType.CUSTOM -> "Custom"
    }
}

private fun Difficulty.label(): String {
    return when (this) {
        Difficulty.EASY -> "Easy"
        Difficulty.MEDIUM -> "Medium"
        Difficulty.HARD -> "Hard"
    }
}

private fun Int.dp(): Int {
    return (this * android.content.res.Resources.getSystem().displayMetrics.density).toInt()
}

private fun match(): Int = ViewGroup.LayoutParams.MATCH_PARENT

private fun wrap(): Int = ViewGroup.LayoutParams.WRAP_CONTENT
