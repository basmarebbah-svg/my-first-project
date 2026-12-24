package com.bas.rockandmaze

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {

    private lateinit var txtResult: TextView
    private lateinit var txtPlayer: TextView
    private lateinit var txtBot: TextView
    private lateinit var txtMaze: TextView

    private lateinit var mazeView: MazeView

    private val choices = listOf("Rock", "Paper", "Scissors")

    // 0 = طريق مفتوح، 1 = حائط
    private val maze = arrayOf(
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 0, 1),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 0, 1)
    )

    private var playerRow = 1
    private var playerCol = 1

    private var botRow = 3
    private var botCol = 3

    private val treasureRow = 4
    private val treasureCol = 3

    private lateinit var btnRestart: Button

    private var canMove = false
    private var gameOver = false

    private var difficulty = "MEDIUM"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val preferences = getSharedPreferences("GameSettings", MODE_PRIVATE)
        difficulty = preferences.getString("difficulty", "MEDIUM") ?: "MEDIUM"

        val txtDifficulty = findViewById<TextView>(R.id.txtDifficulty)

        txtDifficulty.text = "DIFFICULTY: $difficulty"

        btnRestart = findViewById(R.id.btnRestart)

        btnRestart.setOnClickListener {
            recreate()
        }

        mazeView = MazeView(this)

        val mazeContainer = findViewById<android.widget.FrameLayout>(
            R.id.mazeContainer
        )

        mazeContainer.addView(mazeView)

        txtResult = findViewById(R.id.txtResult)
        txtPlayer = findViewById(R.id.txtPlayer)
        txtBot = findViewById(R.id.txtBot)

        findViewById<Button>(R.id.btnRock).setOnClickListener {
            playRound("Rock")
        }

        findViewById<Button>(R.id.btnPaper).setOnClickListener {
            playRound("Paper")
        }

        findViewById<Button>(R.id.btnScissors).setOnClickListener {
            playRound("Scissors")
        }

        findViewById<Button>(R.id.btnUp).setOnClickListener {
            movePlayer(-1, 0)
        }

        findViewById<Button>(R.id.btnDown).setOnClickListener {
            movePlayer(1, 0)
        }

        findViewById<Button>(R.id.btnLeft).setOnClickListener {
            movePlayer(0, -1)
        }

        findViewById<Button>(R.id.btnRight).setOnClickListener {
            movePlayer(0, 1)
        }

        updateMaze()
    }

    private fun playRound(playerChoice: String) {
        if (gameOver || canMove) return

        val botChoice = choices.random()

        when {
            playerChoice == botChoice -> {
                txtResult.text = "Draw! Try again."
            }

            (playerChoice == "Rock" && botChoice == "Scissors") ||
                    (playerChoice == "Paper" && botChoice == "Rock") ||
                    (playerChoice == "Scissors" && botChoice == "Paper") -> {
                canMove = true
                txtResult.text = "You win! Choose a direction."
            }

            else -> {
                txtResult.text = "Bot wins! Bot moves."
                moveBot()
            }
        }
    }

    private fun movePlayer(rowChange: Int, colChange: Int) {
        if (!canMove || gameOver) return

        val newRow = playerRow + rowChange
        val newCol = playerCol + colChange

        if (!isValidMove(newRow, newCol)) {
            txtResult.text = "Wall! Choose another direction."
            return
        }

        playerRow = newRow
        playerCol = newCol
        canMove = false

        mazeView.animatePlayerTo(playerRow, playerCol)

        if (playerRow == treasureRow && playerCol == treasureCol) {
            gameOver = true
            txtResult.text = "You found the treasure! You win!"
            btnRestart.visibility = View.VISIBLE
        } else {
            txtResult.text = "Your turn is finished. Play again!"
        }

        updateMaze()
    }


    private fun moveBot() {

        val possibleMoves = listOf(
            Pair(-1, 0),
            Pair(1, 0),
            Pair(0, -1),
            Pair(0, 1)
        )

        val validMoves = possibleMoves.map {
            Pair(botRow + it.first, botCol + it.second)
        }.filter {
            it.first in maze.indices &&
                    it.second in maze[0].indices &&
                    maze[it.first][it.second] == 0 &&
                    !(it.first == playerRow && it.second == playerCol)
        }

        if (validMoves.isNotEmpty()) {

            val bestMove = validMoves.minByOrNull {
                kotlin.math.abs(it.first - treasureRow) +
                        kotlin.math.abs(it.second - treasureCol)
            }

            val selectedMove = when (difficulty) {

                "EASY" -> {
                    validMoves.random()
                }

                "MEDIUM" -> {
                    if (bestMove != null && (0..3).random() != 0) {
                        bestMove
                    } else {
                        validMoves.random()
                    }
                }

                "HARD" -> {
                    findShortestPathMove() ?: bestMove ?: validMoves.random()
                }

                else -> {
                    validMoves.random()
                }
            }

            botRow = selectedMove.first
            botCol = selectedMove.second
        }

        mazeView.animateBotTo(botRow, botCol)

        if (botRow == treasureRow && botCol == treasureCol) {
            gameOver = true
            txtResult.text = "Bot found the treasure! You lost!"
            btnRestart.visibility = View.VISIBLE
        }

        updateMaze()
    }

    private fun findShortestPathMove(): Pair<Int, Int>? {

        val start = Pair(botRow, botCol)
        val target = Pair(treasureRow, treasureCol)

        val directions = listOf(
            Pair(-1, 0),
            Pair(1, 0),
            Pair(0, -1),
            Pair(0, 1)
        )

        val queue = mutableListOf(start)
        val visited = mutableSetOf(start)
        val previous = mutableMapOf<Pair<Int, Int>, Pair<Int, Int>>()

        while (queue.isNotEmpty()) {

            val current = queue.removeAt(0)

            if (current == target) {
                break
            }

            for (direction in directions) {

                val next = Pair(
                    current.first + direction.first,
                    current.second + direction.second
                )

                if (
                    next.first in maze.indices &&
                    next.second in maze[0].indices &&
                    maze[next.first][next.second] == 0 &&
                    next != Pair(playerRow, playerCol) &&
                    next !in visited
                ) {
                    visited.add(next)
                    previous[next] = current
                    queue.add(next)
                }
            }
        }

        if (target !in visited) return null

        var step = target

        while (previous[step] != start) {
            step = previous[step] ?: return null
        }

        return step
    }

    private fun isValidMove(row: Int, col: Int): Boolean {
        return row in maze.indices &&
                col in maze[0].indices &&
                maze[row][col] == 0 &&
                !(row == botRow && col == botCol)
    }

    private fun updateMaze() {
        txtPlayer.text = "Player"
        txtBot.text = "Bot"
    }

//    private fun updateMaze() {
//        val display = StringBuilder()
//
//        for (row in maze.indices) {
//            for (col in maze[row].indices) {
//                val symbol = when {
//                    row == playerRow && col == playerCol -> "🔵"
//                    row == botRow && col == botCol -> "🔴"
//                    row == treasureRow && col == treasureCol -> "🏆"
//                    maze[row][col] == 1 -> "🟦"
//                    else -> "⬜"
//                }
//                display.append(symbol).append(" ")
//            }
//            display.append("\n")
//        }
//
//        txtPlayer.text = "Player"
//        txtBot.text = "Bot"
//    }
}
