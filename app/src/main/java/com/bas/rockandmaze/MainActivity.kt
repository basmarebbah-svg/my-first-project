package com.bas.rockandmaze

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Button
import android.app.AlertDialog

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnPlay = findViewById<Button>(R.id.btnPlay)

        btnPlay.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            startActivity(intent)
        }

        val btnHowToPlay = findViewById<Button>(R.id.btnHowToPlay)

        btnHowToPlay.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("HOW TO PLAY 🎮")
                .setMessage(
                    "Welcome to Rock & Maze: Treasure Hunt!\n\n" +
                            "1. Choose Rock, Paper or Scissors.\n\n" +
                            "2. If you win, you can choose a direction to move.\n\n" +
                            "3. If the bot wins, it moves automatically.\n\n" +
                            "4. Find the treasure before the bot!\n\n" +
                            "Good luck, adventurer! 💎"
                )
                .setPositiveButton("LET'S PLAY!") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        val btnSettings = findViewById<Button>(R.id.btnSettings)

        val preferences = getSharedPreferences("GameSettings", MODE_PRIVATE)

        btnSettings.setOnClickListener {

            val difficulties = arrayOf("EASY", "MEDIUM", "HARD")

            val savedDifficulty = preferences.getString("difficulty", "MEDIUM")
            val selectedIndex = difficulties.indexOf(savedDifficulty).coerceAtLeast(0)

            AlertDialog.Builder(this)
                .setTitle("⚙️ GAME SETTINGS")
                .setSingleChoiceItems(difficulties, selectedIndex) { dialog, which ->

                    val selectedDifficulty = difficulties[which]

                    preferences.edit()
                        .putString("difficulty", selectedDifficulty)
                        .apply()

                    dialog.dismiss()

                    AlertDialog.Builder(this)
                        .setMessage("Difficulty set to $selectedDifficulty!")
                        .setPositiveButton("OK", null)
                        .show()
                }
                .setNegativeButton("CANCEL", null)
                .show()
        }

    }
}