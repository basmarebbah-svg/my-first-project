package com.bas.rockandmaze

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.animation.ValueAnimator

class MazeView(context: Context) : View(context) {

    private val paint = Paint().apply {
        isAntiAlias = false
    }

    private val maze = arrayOf(
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 0, 1),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 0, 1)
    )

    var playerRow = 1
    var playerCol = 1

    var botRow = 3
    var botCol = 3

    private var visualPlayerRow = playerRow.toFloat()
    private var visualPlayerCol = playerCol.toFloat()

    private var visualBotRow = botRow.toFloat()
    private var visualBotCol = botCol.toFloat()

    private var playerAnimator: ValueAnimator? = null
    private var botAnimator: ValueAnimator? = null

    private var startPlayerRow = playerRow.toFloat()
    private var startPlayerCol = playerCol.toFloat()

    private var startBotRow = botRow.toFloat()
    private var startBotCol = botCol.toFloat()

    private val treasureRow = 4
    private val treasureCol = 3



    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cellSize = width / 5f
        val topOffset = (height - cellSize * 5) / 2f

        for (row in 0 until 5) {
            for (col in 0 until 5) {

                val left = col * cellSize
                val top = topOffset + row * cellSize

                // Background
                paint.color = Color.rgb(35, 35, 50)
                canvas.drawRect(
                    left, top,
                    left + cellSize, top + cellSize,
                    paint
                )

                // Walls
                if (maze[row][col] == 1) {
                    paint.color = Color.rgb(45, 80, 140)
                    canvas.drawRect(
                        left + 2, top + 2,
                        left + cellSize - 2,
                        top + cellSize - 2,
                        paint
                    )
                }

                // Treasure Chest
                if (row == treasureRow && col == treasureCol) {
                    drawTreasure(canvas, left, top, cellSize)
                }


            }
        }

        drawHero(
            canvas,
            visualPlayerCol * cellSize,
            topOffset + visualPlayerRow * cellSize,
            cellSize
        )

        drawBot(
            canvas,
            visualBotCol * cellSize,
            topOffset + visualBotRow * cellSize,
            cellSize
        )
    }


    private fun drawPixelSprite(
        canvas: Canvas,
        left: Float,
        top: Float,
        cellSize: Float,
        sprite: Array<String>,
        colors: Map<Char, Int>
    ) {
        val pixelSize = cellSize * 0.085f
        val startX = left + (cellSize - pixelSize * 9) / 2
        val startY = top + (cellSize - pixelSize * 9) / 2

        for (row in sprite.indices) {
            for (col in sprite[row].indices) {
                val pixel = sprite[row][col]
                val color = colors[pixel] ?: continue

                paint.color = color

                canvas.drawRect(
                    startX + col * pixelSize,
                    startY + row * pixelSize,
                    startX + (col + 1) * pixelSize,
                    startY + (row + 1) * pixelSize,
                    paint
                )
            }
        }
    }

    private fun drawHero(
        canvas: Canvas,
        left: Float,
        top: Float,
        cellSize: Float
    ) {
        val sprite = arrayOf(
            "..HHHH...",
            ".HHHHHH..",
            ".HSSSSH..",
            ".HSEESH..",
            "..SSSS...",
            "...CC....",
            "..CCCC...",
            "..C..C...",
            ".DD..DD.."
        )

        val colors = mapOf(
            'H' to Color.rgb(100, 48, 25),
            'S' to Color.rgb(255, 190, 140),
            'E' to Color.BLACK,
            'C' to Color.rgb(35, 110, 255),
            'D' to Color.rgb(35, 35, 55)
        )

        drawPixelSprite(canvas, left, top, cellSize, sprite, colors)
    }

    private fun drawBot(
        canvas: Canvas,
        left: Float,
        top: Float,
        cellSize: Float
    ) {
        val sprite = arrayOf(
            "...RRR...",
            "..RRRRR..",
            ".RRKKKRR.",
            ".RK..KR..",
            ".RKKKKR..",
            "..RRRR...",
            "..RKKR...",
            ".RR..RR..",
            ".DD..DD.."
        )

        val colors = mapOf(
            'R' to Color.rgb(210, 35, 45),
            'K' to Color.rgb(20, 20, 30),
            'D' to Color.BLACK
        )

        drawPixelSprite(canvas, left, top, cellSize, sprite, colors)
    }

    private fun drawTreasure(
        canvas: Canvas,
        left: Float,
        top: Float,
        cellSize: Float
    ) {
        val p = Paint().apply {
            isAntiAlias = false
        }

        val x = left + cellSize * 0.2f
        val y = top + cellSize * 0.3f
        val s = cellSize * 0.6f

        // Chest body
        p.color = Color.rgb(170, 65, 20)
        canvas.drawRect(x, y + s * 0.3f, x + s, y + s, p)

        // Golden lid
        p.color = Color.rgb(255, 180, 20)
        canvas.drawRect(x, y, x + s, y + s * 0.35f, p)

        // Gold border
        p.color = Color.YELLOW
        canvas.drawRect(x, y + s * 0.3f, x + s, y + s * 0.4f, p)

        // Lock
        p.color = Color.rgb(255, 230, 80)
        canvas.drawRect(
            x + s * 0.4f,
            y + s * 0.4f,
            x + s * 0.6f,
            y + s * 0.7f,
            p
        )
    }


    fun animatePlayerTo(row: Int, col: Int) {

        startPlayerRow = visualPlayerRow
        startPlayerCol = visualPlayerCol
        playerAnimator?.cancel()

        playerRow = row
        playerCol = col

        playerAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 200

            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float

                visualPlayerRow =
                    startPlayerRow + (row - startPlayerRow) * progress

                visualPlayerCol =
                    startPlayerCol + (col - startPlayerCol) * progress

                invalidate()
            }

            start()
        }
    }

    fun animateBotTo(row: Int, col: Int) {

        startBotRow = visualBotRow
        startBotCol = visualBotCol
        botAnimator?.cancel()

        botRow = row
        botCol = col

        botAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 200

            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float

                visualBotRow =
                    startBotRow + (row - startBotRow) * progress

                visualBotCol =
                    startBotCol + (col - startBotCol) * progress

                invalidate()
            }

            start()
        }
    }


}
