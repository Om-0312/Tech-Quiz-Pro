package com.rakmo.simplequizapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.rakmo.simplequizapp.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Get Data from Intent
        val totalQuestions = intent.getIntExtra(Constants.TOTAL_QUESTIONS, 0)
        val correctAnswers = intent.getIntExtra(Constants.CORRECT_ANSWERS, 0)

        // 2. Set Text
        binding.tvScore.text = "$correctAnswers / $totalQuestions"

        // Change message based on performance
        val percentage = (correctAnswers.toDouble() / totalQuestions.toDouble()) * 100
        if (percentage < 50) {
            binding.tvCongratulation.text = "Good Try!"
            binding.tvName.text = "Keep learning and try again."
        } else if (percentage < 80) {
            binding.tvCongratulation.text = "Well Done!"
            binding.tvName.text = "You have good knowledge."
        } else {
            binding.tvCongratulation.text = "Awesome!"
            binding.tvName.text = "You are a Quiz Master!"
        }

        // 3. Share Button Logic
        binding.btnShare.setOnClickListener {
            val sendIntent = Intent()
            sendIntent.action = Intent.ACTION_SEND
            sendIntent.putExtra(Intent.EXTRA_TEXT, "I scored $correctAnswers out of $totalQuestions in the Quiz App! Can you beat me?")
            sendIntent.type = "text/plain"
            startActivity(sendIntent)
        }

        // 4. Finish / Home Button Logic
        binding.btnFinish.setOnClickListener {
            // Go back to Category Selection
            startActivity(Intent(this, CategoryActivity::class.java))
            finish()
        }
    }
}