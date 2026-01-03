package com.rakmo.simplequizapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.rakmo.simplequizapp.databinding.ActivityCategoryBinding

class CategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGrammar.setOnClickListener {
            startQuiz(Constants.GRAMMAR)
        }
        binding.btnMaths.setOnClickListener {
            startQuiz(Constants.MATHS)
        }
        binding.btnScience.setOnClickListener {
            startQuiz(Constants.SCIENCE)
        }
        binding.btnHistory.setOnClickListener {
            startQuiz(Constants.HISTORY)
        }
        binding.btnDailyChallenge.setOnClickListener {
            // 1. Create a list of all categories
            val categories = listOf(
                Constants.GRAMMAR,
                Constants.MATHS,
                Constants.SCIENCE,
                Constants.HISTORY
            )

            // 2. Pick one at random
            val randomCategory = categories.random()

            // 3. Start the quiz
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("CATEGORY_NAME", randomCategory)
            startActivity(intent)
        }
    }

    private fun startQuiz(category: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("CATEGORY_NAME", category) // Sending the name
        startActivity(intent)
    }
}