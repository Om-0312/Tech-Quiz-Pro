package com.rakmo.simplequizapp

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.rakmo.simplequizapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var questionList: ArrayList<Question>

    // Game State
    private var currentQuestionIndex = 0
    private var selectedOptionPosition = 0
    private var score = 0
    private var isSubmitMode = false

    private var timer: CountDownTimer? = null
    private lateinit var vibrator: Vibrator

    // Sound Players
    private var correctSound: MediaPlayer? = null
    private var wrongSound: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Vibrator
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

        // 1. Get the category from the Intent
        val categoryName = intent.getStringExtra("CATEGORY_NAME") ?: Constants.GRAMMAR

        // 2. Set Title
        binding.tvProgressText.text = "$categoryName Quiz"

        // 3. Load specific questions
        questionList = Constants.getQuestions(categoryName)
        questionList.shuffle() // Shuffle for randomness

        binding.progressBar.max = questionList.size

        // 4. Start Game
        setQuestion()

        // 5. Listeners
        binding.tvOption1.setOnClickListener(this)
        binding.tvOption2.setOnClickListener(this)
        binding.tvOption3.setOnClickListener(this)
        binding.tvOption4.setOnClickListener(this)
        binding.btnSubmit.setOnClickListener(this)
        binding.btnFinishGame.setOnClickListener {
            showFinishConfirmationDialog()
        }

        // 6. Initialize Sounds
        correctSound = MediaPlayer.create(this, R.raw.correct)
        wrongSound = MediaPlayer.create(this, R.raw.wrong)
    }

    private fun setQuestion() {
        val question = questionList[currentQuestionIndex]
        defaultOptionsView()

        // Text Animation
        binding.tvQuestion.alpha = 0f
        binding.tvQuestion.translationY = 50f
        binding.tvQuestion.animate().alpha(1f).translationY(0f).duration = 400

        binding.tvQuestion.text = question.questionText
        binding.tvOption1.text = question.options[0]
        binding.tvOption2.text = question.options[1]
        binding.tvOption3.text = question.options[2]
        binding.tvOption4.text = question.options[3]

        // Re-enable options for the new question
        binding.tvOption1.isEnabled = true
        binding.tvOption2.isEnabled = true
        binding.tvOption3.isEnabled = true
        binding.tvOption4.isEnabled = true

        binding.progressBar.progress = currentQuestionIndex + 1
        binding.tvProgressText.text = "Question ${currentQuestionIndex + 1} / ${questionList.size}"

        binding.btnSubmit.text = "SUBMIT"
        binding.btnSubmit.isEnabled = true
        isSubmitMode = true

        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(10000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvTimer.text = "${millisUntilFinished / 1000}s"
                if (millisUntilFinished < 4000) {
                    binding.tvTimer.setTextColor(Color.RED)
                } else {
                    binding.tvTimer.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.purple_500))
                }
            }

            override fun onFinish() {
                if (isSubmitMode) {
                    timeUp()
                }
            }
        }.start()
    }

    private fun timeUp() {
        vibratePhone(500)
        Toast.makeText(this, "Time's Up!", Toast.LENGTH_SHORT).show()
        playSound(false) // Play wrong sound for timeout

        // Highlight the correct answer since user missed it
        showCorrectAnswer()

        disableOptions()
        isSubmitMode = false
        binding.btnSubmit.text = "GO TO NEXT"
    }

    private fun defaultOptionsView() {
        val options = listOf(binding.tvOption1, binding.tvOption2, binding.tvOption3, binding.tvOption4)
        for (option in options) {
            option.setTextColor(Color.parseColor("#7A8089"))
            option.typeface = Typeface.DEFAULT
            option.background = ContextCompat.getDrawable(this, R.drawable.default_option_bg)
        }
        selectedOptionPosition = 0
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.tvOption1 -> selectedOptionView(binding.tvOption1, 1)
            R.id.tvOption2 -> selectedOptionView(binding.tvOption2, 2)
            R.id.tvOption3 -> selectedOptionView(binding.tvOption3, 3)
            R.id.tvOption4 -> selectedOptionView(binding.tvOption4, 4)
            R.id.btnSubmit -> handleSubmit()
        }
    }

    private fun handleSubmit() {
        if (selectedOptionPosition == 0 && isSubmitMode) {
            vibratePhone(100)
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show()
            return
        }

        if (isSubmitMode) {
            timer?.cancel()
            val question = questionList[currentQuestionIndex]

            if (question.correctAnswerIndex != (selectedOptionPosition - 1)) {
                // --- WRONG ANSWER ---
                // 1. Mark selected as RED
                answerView(selectedOptionPosition, R.drawable.wrong_option_bg)

                // 2. Mark correct as GREEN
                val correctIndexOneBased = question.correctAnswerIndex + 1
                answerView(correctIndexOneBased, R.drawable.correct_option_bg)

                playSound(false)
                vibratePhone(200)
            } else {
                // --- CORRECT ANSWER ---
                // 1. Mark selected as GREEN
                answerView(selectedOptionPosition, R.drawable.correct_option_bg)
                playSound(true)
                score++
            }

            disableOptions()
            isSubmitMode = false
            binding.btnSubmit.text = "GO TO NEXT"

        } else {
            // Move to Next Question
            currentQuestionIndex++
            if (currentQuestionIndex < questionList.size) {
                setQuestion()
            } else {
                showResultDialog()
            }
        }
    }

    private fun showCorrectAnswer() {
        val question = questionList[currentQuestionIndex]
        val correctIndex = question.correctAnswerIndex + 1
        // Show correct answer in Green
        answerView(correctIndex, R.drawable.correct_option_bg)
    }

    private fun selectedOptionView(tv: TextView, selectedOptionNum: Int) {
        defaultOptionsView()
        selectedOptionPosition = selectedOptionNum
        tv.setTextColor(Color.parseColor("#363A43"))
        tv.setTypeface(tv.typeface, Typeface.BOLD)
        // Ensure this drawable exists, otherwise use default
        tv.background = ContextCompat.getDrawable(this, R.drawable.selected_option_bg)
    }

    private fun answerView(answer: Int, drawableView: Int) {
        val view = when (answer) {
            1 -> binding.tvOption1
            2 -> binding.tvOption2
            3 -> binding.tvOption3
            4 -> binding.tvOption4
            else -> null
        }
        view?.background = ContextCompat.getDrawable(this, drawableView)
        view?.setTextColor(Color.parseColor("#000000"))
        view?.typeface = Typeface.DEFAULT_BOLD
    }

    private fun showResultDialog() {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra(Constants.CORRECT_ANSWERS, score)
        intent.putExtra(Constants.TOTAL_QUESTIONS, questionList.size)
        startActivity(intent)
        finish() // Close the Game Activity so they can't go back to it
    }

    private fun vibratePhone(duration: Long) {
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(duration)
        }
    }

    private fun playSound(isCorrect: Boolean) {
        try {
            if (isCorrect) {
                if (correctSound?.isPlaying == true) {
                    correctSound?.stop()
                    correctSound?.prepare()
                }
                correctSound?.start()
            } else {
                if (wrongSound?.isPlaying == true) {
                    wrongSound?.stop()
                    wrongSound?.prepare()
                }
                wrongSound?.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun disableOptions() {
        binding.tvOption1.isEnabled = false
        binding.tvOption2.isEnabled = false
        binding.tvOption3.isEnabled = false
        binding.tvOption4.isEnabled = false
    }

    override fun onDestroy() {
        super.onDestroy()
        correctSound?.release()
        wrongSound?.release()
        timer?.cancel()
    }

    private fun showFinishConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Finish Quiz?")
        builder.setMessage("Are you sure you want to submit now? You will miss the remaining questions.")

        // If they say YES, we end the game and show the Result Activity
        builder.setPositiveButton("Yes, Submit") { _, _ ->
            timer?.cancel() // Stop the timer
            showResultDialog() // This function handles opening the Result Activity
        }

        // If they say NO, just close the dialog
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }
}