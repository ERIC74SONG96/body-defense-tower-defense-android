package com.example.myapplicationbodytd

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

import com.example.myapplicationbodytd.managers.GameManager
import com.example.myapplicationbodytd.towers.TowerType
import com.example.myapplicationbodytd.observers.GameStateObserver
import kotlin.math.sin


/**
 * GameView est la vue principale du jeu qui gère le rendu et les interactions utilisateur.
 * Elle hérite de SurfaceView pour permettre le rendu personnalisé.
 * 
 * Responsabilités :
 * - Gestion du cycle de vie de la surface de rendu
 * - Boucle de jeu principale
 * - Rendu des différents états du jeu (menu, jeu, game over)
 * - Gestion des événements tactiles
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), SurfaceHolder.Callback, Runnable, GameStateObserver {

    private var gameThread: Thread? = null
    private var isRunning = false
    private val gameManager = GameManager.getInstance(context)
    private val paint = Paint().apply {
        isAntiAlias = true
        isFilterBitmap = true
    }
    private var lastFrameTime = System.nanoTime()
    private val targetFrameTime = 16_666_666L // ~60 FPS
    private val surfaceHolder: SurfaceHolder = holder
    private var isGameStarted = false
    private val startButtonBounds = RectF()
    private val replayButtonBounds = RectF()
    private var animationTime = 0f
    private var lastUpdateTime = System.nanoTime()
    private var frameCount = 0
    private var lastFpsTime = System.nanoTime()
    private var fps = 0
    private var bufferBitmap: Bitmap? = null
    private var bufferCanvas: Canvas? = null

    init {
        holder.addCallback(this)
        isFocusable = true
        setZOrderMediaOverlay(true)
        holder.setFormat(PixelFormat.TRANSLUCENT)
        Log.d("GameView", "GameView initialized")
        setupGameManagerListeners()
        gameManager.addGameStateObserver(this)
    }

    /**
     * Initialise la vue et configure les listeners du GameManager.
     */
    private fun setupGameManagerListeners() {
        gameManager.setOnGameOverListener { 
            // Gérer le game over
        }
        gameManager.setOnWaveCompleteListener { _ ->
            // Gérer la fin de vague
        }
        gameManager.setOnMoneyChangedListener { _ ->
            // Mettre à jour l'interface avec l'argent
        }
        gameManager.setOnHealthChangedListener { _ ->
            // Mettre à jour l'interface avec la santé
        }
        gameManager.setOnScoreChangedListener { _ ->
            // Mettre à jour l'interface avec le score
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            gameManager.setScreenDimensions(w, h)
            val buttonWidth = w * 0.6f
            val buttonHeight = h * 0.1f
            val buttonX = (w - buttonWidth) / 2
            val buttonY = h * 0.7f
            startButtonBounds.set(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight)
            replayButtonBounds.set(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight)
            
            // Créer le bitmap de buffer
            bufferBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bufferCanvas = Canvas(bufferBitmap!!)
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        isRunning = true
        lastFrameTime = System.nanoTime()
        gameThread = Thread(this).apply {
            name = "GameThread"
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        gameManager.setScreenDimensions(width, height)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        isRunning = false
        gameThread?.join()
        bufferBitmap?.recycle()
        bufferBitmap = null
        bufferCanvas = null
    }

    override fun run() {
        while (isRunning) {
            try {
                val currentTime = System.nanoTime()
                val deltaTime = (currentTime - lastUpdateTime) / 1_000_000_000.0f
                lastUpdateTime = currentTime

                // Mise à jour du jeu
                update(deltaTime)

                // Rendu dans le buffer
                bufferCanvas?.let { canvas ->
                    synchronized(surfaceHolder) {
                        // Effacer le buffer
                        canvas.drawColor(Color.BLACK)
                        
                        // Dessiner le contenu du jeu dans le buffer
                        when {
                            !isGameStarted -> drawStartMenu(canvas)
                            gameManager.isGameOver() -> {
                                if (gameManager.getCurrentWaveNumber() >= 5) {
                                    drawVictoryScreen(canvas)
                                } else {
                                    drawGameOver(canvas)
                                }
                            }
                            else -> drawGame(canvas)
                        }
                    }
                }

                // Copier le buffer sur l'écran
                val canvas = surfaceHolder.lockCanvas()
                if (canvas != null) {
                    try {
                        synchronized(surfaceHolder) {
                            bufferBitmap?.let { bitmap ->
                                canvas.drawBitmap(bitmap, 0f, 0f, paint)
                            }
                        }
                    } finally {
                        try {
                            surfaceHolder.unlockCanvasAndPost(canvas)
                        } catch (e: Exception) {
                            Log.e("GameView", "Erreur lors du déverrouillage du canvas", e)
                        }
                    }
                }

                // Calcul du FPS
                frameCount++
                if (currentTime - lastFpsTime >= 1_000_000_000L) {
                    fps = frameCount
                    frameCount = 0
                    lastFpsTime = currentTime
                    Log.d("GameView", "FPS: $fps")
                }

                // Contrôle de la fréquence d'images
                val sleepTime = targetFrameTime - (System.nanoTime() - currentTime)
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime / 1_000_000)
                }
            } catch (e: Exception) {
                Log.e("GameView", "Erreur dans la boucle de jeu", e)
            }
        }
    }

    private fun update(deltaTime: Float) {
        animationTime += deltaTime
        gameManager.update(deltaTime)
    }

    /**
     * Dessine l'état actuel du jeu.
     * Gère le rendu en fonction de l'état du jeu (menu, jeu, game over).
     */
    private fun drawGame(canvas: Canvas) {
        // Fond rouge avec cercles
        drawAnimatedBackground(canvas)
        
        canvas.save()
        canvas.clipRect(0f, 0f, width.toFloat(), gameManager.getGameAreaBottom())
        
        // Dessiner le jeu
        gameManager.draw(canvas, paint)
        
        canvas.restore()

        // Dessiner les informations du jeu
        drawGameInfo(canvas)

        // Menu des tours
        if (isGameStarted && !gameManager.isGameOver()) {
            drawTowerMenu(canvas)
        }
    }

    private fun drawAnimatedBackground(canvas: Canvas) {
        // Fond rouge
        paint.color = Color.parseColor("#8B0000")  // Rouge foncé
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        
        // Cercles semi-transparents
        paint.color = Color.parseColor("#AA660000")  // Rouge plus clair semi-transparent
        
        // Grands cercles statiques
        val numCircles = 15
        for (i in 0 until numCircles) {
            val x = width * (0.1f + 0.8f * (i.toFloat() / numCircles))
            val y = height * (0.1f + 0.8f * sin(i * Math.PI.toFloat() / numCircles))
            val radius = 80f + 40f * sin(i * 0.5f)
            canvas.drawCircle(x, y, radius, paint)
        }
        
        // Petits cercles avec effet de profondeur
        paint.color = Color.parseColor("#55990000")  // Rouge encore plus clair, très transparent
        for (i in 0 until 20) {
            val x = width * (0.05f + 0.9f * ((i + animationTime * 0.2f) % numCircles) / numCircles)
            val y = height * (0.05f + 0.9f * sin((i + animationTime) * 0.3f))
            val radius = 40f + 20f * sin(i * 0.3f)
            canvas.drawCircle(x, y, radius, paint)
        }
        
        animationTime += 0.016f  // Mise à jour de l'animation
    }

    private fun drawGameInfo(canvas: Canvas) {
        // Couleurs et dimensions
        val cornerRadius = 40f
        val padding = 20f
        val iconSize = 40f
        val textSize = 35f
        
        // Définir les couleurs
        val darkTeal = Color.parseColor("#2D5D63")
        val redHealth = Color.parseColor("#E74C3C")
        val goldCoin = Color.parseColor("#F1C40F")
        val purpleScore = Color.parseColor("#9B59B6")
        
        // Fond pour la barre d'information (coins arrondis)
        paint.color = darkTeal
        paint.style = Paint.Style.FILL
        paint.setShadowLayer(10f, 0f, 5f, Color.argb(50, 0, 0, 0))
        
        // Barre de gauche (Santé et Argent)
        val leftBarWidth = width * 0.4f
        val barHeight = 70f
        val leftBarRect = RectF(padding, padding, padding + leftBarWidth, padding + barHeight)
        canvas.drawRoundRect(leftBarRect, cornerRadius, cornerRadius, paint)
        
        // Barre centrale (Score)
        val centerBarWidth = width * 0.2f
        val centerBarRect = RectF(
            width/2 - centerBarWidth/2,
            padding,
            width/2 + centerBarWidth/2,
            padding + barHeight
        )
        canvas.drawRoundRect(centerBarRect, cornerRadius, cornerRadius, paint)
        
        // Barre de droite (Numéro de vague)
        val rightBarWidth = width * 0.25f
        val rightBarRect = RectF(width - padding - rightBarWidth, padding, width - padding, padding + barHeight)
        canvas.drawRoundRect(rightBarRect, cornerRadius, cornerRadius, paint)
        
        // Retirer l'ombre pour le texte
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)
        
        // Dessiner les icônes et le texte
        paint.textSize = textSize
        paint.textAlign = Paint.Align.LEFT
        
        // Santé
        paint.color = redHealth
        val heartIcon = "❤"
        canvas.drawText(heartIcon, leftBarRect.left + padding, leftBarRect.centerY() + textSize/3, paint)
        paint.color = Color.WHITE
        canvas.drawText(" ${gameManager.getHealth()}", leftBarRect.left + padding + iconSize, leftBarRect.centerY() + textSize/3, paint)
        
        // Argent
        paint.color = goldCoin
        val coinIcon = "💰"
        val moneyX = leftBarRect.left + padding + width * 0.2f
        canvas.drawText(coinIcon, moneyX, leftBarRect.centerY() + textSize/3, paint)
        paint.color = Color.WHITE
        canvas.drawText(" ${gameManager.getMoney()}", moneyX + iconSize, leftBarRect.centerY() + textSize/3, paint)
        
        // Score
        paint.color = purpleScore
        val trophyIcon = "🏆"
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(trophyIcon, centerBarRect.centerX() - textSize/2, centerBarRect.centerY() + textSize/3, paint)
        paint.color = Color.WHITE
        canvas.drawText(" ${gameManager.getScore()}", centerBarRect.centerX() + textSize/2, centerBarRect.centerY() + textSize/3, paint)
        
        // Vague
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        val waveIcon = "🌊"  // Nouveau logo de vague
        val waveText = "Vague: ${gameManager.getCurrentWave()}"
        val waveIconX = rightBarRect.centerX() - paint.measureText(waveText) / 2 - iconSize
        canvas.drawText(waveIcon, waveIconX, rightBarRect.centerY() + textSize/3, paint)
        canvas.drawText(waveText, rightBarRect.centerX(), rightBarRect.centerY() + textSize/3, paint)
    }

    private fun drawStartMenu(canvas: Canvas) {
        // Fond rouge avec cercles
        drawAnimatedBackground(canvas)

        // Titre avec effet de brillance
        paint.color = Color.WHITE
        paint.textSize = 100f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.setShadowLayer(15f, 0f, 0f, Color.BLUE)
        canvas.drawText("Body TD", width / 2f, height * 0.25f, paint)
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)

        // Bouton de démarrage
        paint.color = Color.parseColor("#2D5D63")  // Même couleur que les boutons du jeu
        paint.setShadowLayer(12f, 0f, 8f, Color.BLACK)
        canvas.drawRoundRect(startButtonBounds, 40f, 40f, paint)

        // Texte du bouton
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)
        paint.color = Color.WHITE
        paint.textSize = 50f
        canvas.drawText("Commencer", startButtonBounds.centerX(), startButtonBounds.centerY() + paint.textSize / 3, paint)
    }

    private fun drawTowerMenu(canvas: Canvas) {
        val menuHeight = height * 0.15f
        val menuTop = height - menuHeight
        val buttonWidth = width / 3f
        val buttonPadding = 10f
        val cornerRadius = 30f
        
        // Utiliser les mêmes couleurs que TowerType
        val basicColor = TowerType.BASIC.color
        val sniperColor = TowerType.SNIPER.color
        val rapidColor = TowerType.RAPID.color
        
        // Fond semi-transparent
        paint.color = Color.argb(200, 0, 0, 0)
        canvas.drawRect(0f, menuTop, width.toFloat(), height.toFloat(), paint)
        
        // Fonction pour dessiner un bouton
        fun drawTowerButton(x: Float, name: String, cost: Int, color: Int) {
            val buttonRect = RectF(
                x + buttonPadding,
                menuTop + buttonPadding,
                x + buttonWidth - buttonPadding,
                height - buttonPadding
            )
            
            // Fond du bouton
            paint.color = color
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(8f, 0f, 4f, Color.argb(100, 0, 0, 0))
            canvas.drawRoundRect(buttonRect, cornerRadius, cornerRadius, paint)
            
            // Texte du bouton
            paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)
            paint.color = Color.WHITE
            paint.textSize = 30f
            paint.textAlign = Paint.Align.CENTER
            
            // Nom de la tour
            canvas.drawText(name, buttonRect.centerX(), buttonRect.centerY() - 10f, paint)
            
            // Coût de la tour avec le symbole €
            paint.textSize = 25f
            canvas.drawText("${cost}€", buttonRect.centerX(), buttonRect.centerY() + 30f, paint)
        }
        
        // Dessiner les trois boutons avec les coûts corrects
        drawTowerButton(0f, "Basique", TowerType.BASIC.cost, basicColor)
        drawTowerButton(buttonWidth, "Sniper", TowerType.SNIPER.cost, sniperColor)
        drawTowerButton(buttonWidth * 2, "Rapide", TowerType.RAPID.cost, rapidColor)
    }

    private fun drawGameOver(canvas: Canvas) {
        // Fond rouge avec cercles
        drawAnimatedBackground(canvas)

        // Effet d'assombrissement
        paint.color = Color.argb(180, 0, 0, 0)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Titre "Game Over"
        paint.color = Color.WHITE
        paint.textSize = 120f
        paint.textAlign = Paint.Align.CENTER
        paint.setShadowLayer(20f, 0f, 0f, Color.RED)
        canvas.drawText("Game Over", width / 2f, height * 0.25f, paint)
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)

        // Score et statistiques
        paint.textSize = 60f
        paint.setShadowLayer(15f, 0f, 0f, Color.parseColor("#FFD700"))
        canvas.drawText("Score: ${gameManager.getScore()}", width / 2f, height * 0.4f, paint)

        // Meilleur score
        val highScore = gameManager.getHighScore()
        paint.textSize = 40f
        if (gameManager.getScore() > highScore) {
            paint.color = Color.parseColor("#FFD700")
            canvas.drawText("Nouveau Record!", width / 2f, height * 0.5f, paint)
        } else {
            paint.color = Color.WHITE
            canvas.drawText("Meilleur Score: $highScore", width / 2f, height * 0.5f, paint)
        }

        // Vague atteinte
        paint.color = Color.WHITE
        paint.textSize = 30f
        canvas.drawText("Vague Atteinte: ${gameManager.getCurrentWaveNumber()}", width / 2f, height * 0.6f, paint)

        // Bouton Rejouer
        val buttonWidth = width * 0.6f
        val buttonHeight = height * 0.1f
        val buttonX = (width - buttonWidth) / 2
        val buttonY = height * 0.75f  // Position plus basse
        replayButtonBounds.set(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight)

        paint.color = Color.parseColor("#2D5D63")
        paint.setShadowLayer(12f, 0f, 8f, Color.BLACK)
        canvas.drawRoundRect(replayButtonBounds, 30f, 30f, paint)

        // Texte du bouton
        paint.color = Color.WHITE
        paint.textSize = 50f
        paint.setShadowLayer(8f, 0f, 0f, Color.BLACK)
        canvas.drawText("REJOUER", replayButtonBounds.centerX(), 
                       replayButtonBounds.centerY() + paint.textSize / 3, paint)
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)
    }

    private fun drawVictoryScreen(canvas: Canvas) {
        // Fond rouge avec cercles
        drawAnimatedBackground(canvas)

        // Effet d'assombrissement
        paint.color = Color.argb(180, 0, 0, 0)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Titre "Victoire"
        paint.color = Color.WHITE
        paint.textSize = 120f
        paint.textAlign = Paint.Align.CENTER
        paint.setShadowLayer(20f, 0f, 0f, Color.GREEN)
        canvas.drawText("Victoire!", width / 2f, height * 0.25f, paint)
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)

        // Score et statistiques
        paint.textSize = 60f
        paint.setShadowLayer(15f, 0f, 0f, Color.parseColor("#FFD700"))
        canvas.drawText("Score Final: ${gameManager.getCurrentScore()}", width / 2f, height * 0.4f, paint)

        // Meilleur score (uniquement si ce n'est pas la première victoire)
        val highScore = gameManager.getHighScore()
        if (highScore != -1) {
            paint.textSize = 40f
            if (gameManager.getCurrentScore() > highScore) {
                paint.color = Color.parseColor("#FFD700")
                canvas.drawText("Nouveau Record!", width / 2f, height * 0.5f, paint)
            } else {
                paint.color = Color.WHITE
                canvas.drawText("Meilleur Score: $highScore", width / 2f, height * 0.5f, paint)
            }
        }

        // Bouton Rejouer
        val buttonWidth = width * 0.6f
        val buttonHeight = height * 0.1f
        val buttonX = (width - buttonWidth) / 2
        val buttonY = height * 0.75f  // Position plus basse
        replayButtonBounds.set(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight)

        paint.color = Color.parseColor("#2D5D63")
        paint.setShadowLayer(12f, 0f, 8f, Color.BLACK)
        canvas.drawRoundRect(replayButtonBounds, 30f, 30f, paint)

        // Texte du bouton
        paint.color = Color.WHITE
        paint.textSize = 50f
        paint.setShadowLayer(8f, 0f, 0f, Color.BLACK)
        canvas.drawText("Rejouer", replayButtonBounds.centerX(), replayButtonBounds.centerY() + paint.textSize / 3, paint)
        paint.setShadowLayer(0f, 0f, 0f, Color.BLACK)
    }

    /**
     * Gère les événements tactiles.
     * 
     * @param event L'événement tactile
     * @return true si l'événement a été traité, false sinon
     */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true
        
        val x = event.x
        val y = event.y
        
        // Vérification rapide de la zone du menu
        if (y >= gameManager.getGameAreaBottom()) {
            val buttonWidth = width / 3f
            val buttonIndex = (x / buttonWidth).toInt()
            
            when (buttonIndex) {
                0 -> gameManager.selectTowerType(TowerType.BASIC)
                1 -> gameManager.selectTowerType(TowerType.SNIPER)
                2 -> gameManager.selectTowerType(TowerType.RAPID)
            }
            return true
        }
        
        // Gestion du reste de l'écran
        if (!isGameStarted) {
            if (startButtonBounds.contains(x, y)) startGame()
        } else if (gameManager.isGameOver()) {
            if (replayButtonBounds.contains(x, y)) restartGame()
        } else if (y < gameManager.getGameAreaBottom()) {
            gameManager.handleGameAreaTap(x, y)
        }
        
        return true
    }

    /**
     * Démarre une nouvelle partie.
     * Initialise l'état du jeu et démarre la boucle de jeu.
     */
    private fun startGame() {
        isGameStarted = true
        gameManager.startGame()
    }

    private fun restartGame() {
        isGameStarted = true
        isRunning = true
        lastFrameTime = System.nanoTime()
        gameThread = Thread(this).apply {
            name = "GameThread"
            priority = Thread.MAX_PRIORITY
            start()
        }
        gameManager.startGame()
    }

    /**
     * Reprend le jeu après une pause.
     * Relance la boucle de jeu.
     */
    fun resumeGame() {
        if (!isRunning) {
            isRunning = true
            lastFrameTime = System.nanoTime()
            gameThread = Thread(this).apply { start() }
        }
    }

    /**
     * Met le jeu en pause.
     * Arrête la boucle de jeu.
     */
    fun pauseGame() {
        isRunning = false
        gameThread?.join()
    }

    fun cleanup() {
        isRunning = false
        try {
            gameThread?.join()
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        holder.surface.release()
    }

    override fun onScoreChanged(newScore: Int) {
        // Mettre à jour l'affichage du score
        invalidate()
    }

    override fun onHealthChanged(newHealth: Int) {
        // Mettre à jour l'affichage de la santé
        invalidate()
    }

    override fun onWaveChanged(waveNumber: Int) {
        // Mettre à jour l'affichage de la vague
        invalidate()
    }

    override fun onGameOver() {
        // Gérer le game over
        isRunning = false
        invalidate()
    }

    override fun onVictory() {
        // Gérer la victoire
        isRunning = false
        invalidate()
    }

    override fun onMoneyChanged(money: Int) {
        // Mettre à jour l'affichage de l'argent
        invalidate()
    }

    private fun drawTowerButtons(canvas: Canvas, paint: Paint) {
        val buttonSize = 80f
        val startX = width - buttonSize - 20f
        val startY = 20f
        val buttonSpacing = buttonSize + 10f

        // Bouton de tour basique
        drawTowerButton(
            canvas, paint,
            startX, startY,
            buttonSize, buttonSize,
            TowerType.BASIC
        )

        // Bouton de tour sniper
        drawTowerButton(
            canvas, paint,
            startX, startY + buttonSpacing,
            buttonSize, buttonSize,
            TowerType.SNIPER
        )

        // Bouton de tour rapide
        drawTowerButton(
            canvas, paint,
            startX, startY + buttonSpacing * 2,
            buttonSize, buttonSize,
            TowerType.RAPID
        )
    }

    private fun drawTowerButton(
        canvas: Canvas,
        paint: Paint,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        towerType: TowerType
    ) {
        // Dessiner le fond du bouton
        paint.color = Color.argb(200, 0, 0, 0)
        paint.style = Paint.Style.FILL
        canvas.drawRect(x, y, x + width, y + height, paint)

        // Dessiner la tour
        paint.color = towerType.color
        val centerX = x + width / 2
        val centerY = y + height / 2
        val towerSize = width * 0.6f

        // Corps principal
        canvas.drawRect(
            centerX - towerSize / 4,
            centerY - towerSize / 2,
            centerX + towerSize / 4,
            centerY + towerSize / 2,
            paint
        )

        // Branches
        val branchLength = towerSize * 0.4f
        val branchWidth = towerSize * 0.2f
        val angle = 45f

        // Branche gauche
        canvas.save()
        canvas.rotate(-angle, centerX, centerY - towerSize / 2)
        canvas.drawRect(
            centerX - branchWidth / 2,
            centerY - towerSize / 2 - branchLength,
            centerX + branchWidth / 2,
            centerY - towerSize / 2,
            paint
        )
        canvas.restore()

        // Branche droite
        canvas.save()
        canvas.rotate(angle, centerX, centerY - towerSize / 2)
        canvas.drawRect(
            centerX - branchWidth / 2,
            centerY - towerSize / 2 - branchLength,
            centerX + branchWidth / 2,
            centerY - towerSize / 2,
            paint
        )
        canvas.restore()

        // Branche inférieure
        canvas.drawRect(
            centerX - branchWidth / 2,
            centerY + towerSize / 2,
            centerX + branchWidth / 2,
            centerY + towerSize / 2 + branchLength,
            paint
        )

        // Dessiner le coût
        paint.color = Color.WHITE
        paint.textSize = 24f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(
            "${towerType.cost}",
            centerX,
            y + height - 10f,
            paint
        )
    }
}
