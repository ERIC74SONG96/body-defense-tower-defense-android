package com.example.myapplicationbodytd.managers

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.content.res.Resources
import android.content.Context
import android.util.Log
import com.example.myapplicationbodytd.R
import com.example.myapplicationbodytd.enemies.Enemy
import com.example.myapplicationbodytd.enemies.Virus
import com.example.myapplicationbodytd.enemies.Bacteria
import com.example.myapplicationbodytd.enemies.Parasite
import com.example.myapplicationbodytd.towers.Tower
import com.example.myapplicationbodytd.towers.TowerType
import com.example.myapplicationbodytd.towers.BasicTower
import com.example.myapplicationbodytd.towers.SniperTower
import com.example.myapplicationbodytd.towers.RapidTower
import com.example.myapplicationbodytd.towers.Projectile
import com.example.myapplicationbodytd.ui.Map
import com.example.myapplicationbodytd.observers.GameStateObserver
import com.example.myapplicationbodytd.observers.GameStateObservable
import kotlin.math.sqrt
import kotlin.math.pow

/**
 * GameManager est la classe principale qui gère toute la logique du jeu.
 * Elle implémente le pattern Singleton pour garantir une seule instance.
 *
 * Responsabilités :
 * - Gestion de l'état du jeu (démarrage, pause, fin)
 * - Gestion des ressources (argent, santé, score)
 * - Gestion des tours et des ennemis
 * - Gestion des vagues
 * - Gestion des interactions utilisateur
 */
class GameManager private constructor(private val context: Context) {
    private var money = 300  // Valeur initiale de l'argent
    private var health = context.resources.getInteger(R.integer.initial_health)
    private var score = 0
    private var currentWave = 1
    private var isGameOver = false
    private var isGameStarted = false
    private var selectedTowerType: TowerType? = null
    private var selectedTower: Tower? = null
    private var firstTowerPlaced = false
    private val sharedPreferences = context.getSharedPreferences("GamePrefs", Context.MODE_PRIVATE)
    private var highScore = sharedPreferences.getInt(
        "high_score",
        -1
    )  // -1 signifie qu'il n'y a pas encore de meilleur score
    private var isFirstVictory = highScore == -1

    private var screenWidth: Int = Resources.getSystem().displayMetrics.widthPixels
    private var screenHeight: Int = Resources.getSystem().displayMetrics.heightPixels

    private val soundManager = SoundManager.getInstance(context)

    private val stateObservable = GameStateObservable()

    companion object {
        // Constantes pour les zones de l'interface (en pourcentage de l'écran)
        const val TOWER_MENU_HEIGHT_PERCENT = 0.15f  // 15% de la hauteur de l'écran

        @Volatile
        private var instance: GameManager? = null

        fun getInstance(context: Context): GameManager {
            return instance ?: synchronized(this) {
                instance ?: GameManager(context).also { instance = it }
            }
        }
    }

    // Variables pour les dimensions réelles
    private var towerMenuHeight: Float = 0f
    private var gameAreaTop: Float = 0f
    private var gameAreaBottom: Float = 0f

    private val towers = mutableListOf<Tower>()
    private val enemies = mutableListOf<Enemy>()
    private val projectiles = mutableListOf<Projectile>()
    private val map = Map(this)
    private val waveManager = WaveManager()

    // Listeners
    private var onGameOverListener: (() -> Unit)? = null
    private var onWaveCompleteListener: ((Int) -> Unit)? = null
    private var onMoneyChangedListener: ((Int) -> Unit)? = null
    private var onHealthChangedListener: ((Int) -> Unit)? = null
    private var onScoreChangedListener: ((Int) -> Unit)? = null

    // Variables de jeu
    private var lastTappedPosition: PointF? = null

    private var waveBreakTime = 3.0f
    private var currentWaveBreakTime = 0.0f
    private var isWaveBreak = false
    private var bonusMoneyMultiplier = 1.0f
    private var bonusHealthReward = 10

    // Getters publics
    fun getCurrentScore(): Int = score
    fun getCurrentWaveNumber(): Int = currentWave


    /**
     * Démarre une nouvelle partie.
     * Réinitialise complètement l'état du jeu.
     */
    fun startGame() {
        // Réinitialiser les tours
        towers.clear()
        selectedTower = null
        firstTowerPlaced = false

        // Réinitialiser les ennemis
        enemies.clear()

        // Réinitialiser les projectiles
        projectiles.clear()

        // Réinitialiser les ressources
        money = 300
        health = context.resources.getInteger(R.integer.initial_health)
        score = 0
        currentWave = 1

        // Réinitialiser le sélecteur de tour
        selectedTowerType = null

        // Réinitialiser le WaveManager
        waveManager.reset()

        // Réinitialiser l'état du jeu
        isGameOver = false
        isGameStarted = true
        isWaveBreak = false
        currentWaveBreakTime = 0f
        waveBreakTime = 3.0f
        bonusMoneyMultiplier = 1.0f
        bonusHealthReward = 10

        // Réinitialiser le dernier point touché
        lastTappedPosition = null

        // Réinitialiser le SoundManager
        soundManager.reset()

        // Notifier les listeners
        notifyMoneyChanged()
        notifyHealthChanged()
        notifyScoreChanged()
        notifyWaveChanged()

        Log.d("GameManager", "Nouvelle partie démarrée - État réinitialisé")
    }

    private fun resetGameState() {
        isGameStarted = false
        money = 300
        health = context.resources.getInteger(R.integer.initial_health)
        score = 0
        currentWave = 1
        isGameOver = false
        isWaveBreak = false
        selectedTowerType = null
        selectedTower = null
        towers.clear()
        enemies.clear()
        waveManager.reset()
    }

    /**
     * Met à jour l'état du jeu.
     * Gère la logique de jeu à chaque frame.
     *
     * @param deltaTime Temps écoulé depuis la dernière frame en secondes
     */
    @Synchronized
    fun update(deltaTime: Float) {
        if (!isGameStarted || isGameOver || deltaTime <= 0 || deltaTime > 1.0f) return

        try {
            synchronized(this) {
                // Mise à jour des ennemis
                updateEnemies(deltaTime)

                // Mise à jour des tours avec la liste des ennemis
                updateTowers()

                // Mise à jour de la vague avec la liste des ennemis actifs
                updateWave(deltaTime)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            resetGameState()
        }
    }

    private fun updateEnemies(deltaTime: Float) {
        if (enemies.isEmpty()) {
            Log.d("GameManager", "Pas d'ennemis à mettre à jour")
            return
        }

        val waypoints = map.getWayPoints()
        if (waypoints.isEmpty()) {
            Log.d("GameManager", "Pas de waypoints disponibles")
            return
        }

        Log.d("GameManager", "=== MISE À JOUR DE ${enemies.size} ENNEMIS ===")
        Log.d("GameManager", "Types d'ennemis présents:")
        enemies.groupBy { it.javaClass.simpleName }.forEach { (type, list) ->
            Log.d("GameManager", "- $type: ${list.size}")
        }

        synchronized(enemies) {
            val iterator = enemies.iterator()
            while (iterator.hasNext()) {
                val enemy = iterator.next()
                enemy.update(waypoints, deltaTime)
                
                if (enemy.isDead()) {
                    handleEnemyDeath(enemy)
                    iterator.remove()
                } else if (enemy.hasReachedEnd()) {
                    handleEnemyReachedEnd(enemy)
                    iterator.remove()
                }
            }
        }
        Log.d("GameManager", "=== FIN DE LA MISE À JOUR DES ENNEMIS ===")
    }

    private fun updateTowers() {
        synchronized(this) {
            try {
                val currentTime = System.currentTimeMillis()
                towers.forEach { tower ->
                    // Mise à jour de la tour avec le temps actuel
                    tower.update(currentTime, enemies)

                    // Configuration du callback pour les hits
                    tower.onEnemyHitListener = { enemy ->
                        handleEnemyHit(enemy)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("GameManager", "Erreur lors de la mise à jour des tours", e)
            }
        }
    }

    private fun handleEnemyDeath(enemy: Enemy) {
        if (isGameOver) return

        synchronized(this) {
            try {
                // Calcul de la récompense en argent avec bonus de vague
                val baseReward = when (enemy) {
                    is Virus -> 30
                    is Bacteria -> 25
                    is Parasite -> 40
                    else -> 20
                }
                val moneyReward = (baseReward * bonusMoneyMultiplier).toInt()
                addMoney(moneyReward)
                notifyMoneyChanged()

                Log.d(
                    "GameManager",
                    "Enemy tué: ${enemy.javaClass.simpleName}, Argent: +$moneyReward"
                )
                soundManager.playSound(SoundType.ENEMY_DEATH)
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("GameManager", "Erreur lors de la mise à jour de l'argent", e)
            }
        }
    }

    private fun handleEnemyReachedEnd(enemy: Enemy) {
        if (isGameOver) return

        synchronized(this) {
            try {
                val damage = enemy.damage.toInt().coerceAtLeast(0)
                health = (health - damage).coerceAtLeast(0)
                notifyHealthChanged()
                soundManager.playSound(SoundType.ENEMY_HIT)
                if (health <= 0) {
                    gameOver()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updateWave(deltaTime: Float) {
        if (isWaveBreak) {
            // Vérifier s'il reste des ennemis avant de passer à la vague suivante
            if (enemies.isNotEmpty()) {
                Log.d("GameManager", "Pause entre vagues: ennemis restants=${enemies.size}")
                return
            }

            currentWaveBreakTime += deltaTime
            if (currentWaveBreakTime >= waveBreakTime) {
                isWaveBreak = false
                currentWaveBreakTime = 0f
                val waypoints = map.getWayPoints()
                if (waypoints.isNotEmpty() && !waveManager.isWaveInProgress()) {
                    // Vérifier si on a terminé la vague 5
                    if (currentWave >= 5) {
                        victory()
                        return
                    }

                    // Incrémenter la vague uniquement après avoir terminé la vague actuelle
                    if (currentWave < 5) {
                        currentWave++
                        notifyWaveChanged()
                        Log.d("GameManager", "=== PASSAGE À LA VAGUE $currentWave ===")
                    }

                    waveManager.startNextWave(waypoints.first())
                    soundManager.playSound(SoundType.WAVE_START)

                    // Forcer la génération des premiers ennemis
                    val newEnemies = waveManager.update(0f, enemies)
                    if (newEnemies.isNotEmpty()) {
                        enemies.addAll(newEnemies)
                        Log.d("GameManager", "=== PREMIERS ENNEMIS GÉNÉRÉS: ${newEnemies.size} ===")
                        newEnemies.forEach { enemy ->
                            Log.d("GameManager", "Ennemi généré: ${enemy.javaClass.simpleName}")
                        }
                    }
                }
            }
            return
        }

        // Mettre à jour les ennemis de la vague actuelle
        val newEnemies = waveManager.update(deltaTime, enemies)
        if (newEnemies.isNotEmpty()) {
            enemies.addAll(newEnemies)
            Log.d("GameManager", "=== NOUVEAUX ENNEMIS AJOUTÉS: ${newEnemies.size} ===")
            newEnemies.forEach { enemy ->
                Log.d("GameManager", "Ennemi ajouté: ${enemy.javaClass.simpleName}")
            }
        }

        // Vérifier si la vague est terminée
        if (waveManager.isWaveComplete() && !isWaveBreak) {
            // Vérifier si tous les ennemis sont morts ou ont atteint la fin
            if (enemies.isEmpty()) {
                isWaveBreak = true
                currentWaveBreakTime = 0f
                onWaveCompleteListener?.invoke(currentWave)
                soundManager.playSound(SoundType.WAVE_COMPLETE)
                Log.d(
                    "GameManager",
                    "=== VAGUE $currentWave TERMINÉE - TOUS LES ENNEMIS ÉLIMINÉS ==="
                )

                // Si c'est la vague 5 qui est terminée, victoire
                if (currentWave >= 5) {
                    victory()
                }
            }
        }
    }


    /**
     * Dessine l'état actuel du jeu sur le canvas.
     *
     * @param canvas Canvas sur lequel dessiner
     * @param paint Paint à utiliser pour le dessin
     */
    fun draw(canvas: Canvas, paint: Paint) {
        // Dessiner la zone de jeu
        canvas.save()
        canvas.clipRect(0f, gameAreaTop, screenWidth.toFloat(), gameAreaBottom)
        map.draw(canvas, paint)

        // Ne dessiner les entités que si le jeu a commencé
        if (isGameStarted) {
            drawEntities(canvas, paint)
            drawPreview(canvas, paint)
        }

        canvas.restore()
    }

    private fun drawEntities(canvas: Canvas, paint: Paint) {
        towers.forEach { it.draw(canvas, paint) }
        Log.d("GameManager", "=== DESSIN DES ENNEMIS: ${enemies.size} ENNEMIS ===")
        Log.d("GameManager", "Types d'ennemis à dessiner:")
        enemies.groupBy { it.javaClass.simpleName }.forEach { (type, list) ->
            Log.d("GameManager", "- $type: ${list.size}")
        }
        enemies.forEach { enemy ->
            Log.d(
                "GameManager",
                "Dessin de l'ennemi: ${enemy.javaClass.simpleName} à (${enemy.position.x}, ${enemy.position.y})"
            )
            enemy.draw(canvas, paint)
        }
    }

    private fun drawPreview(canvas: Canvas, paint: Paint) {
        selectedTowerType?.let { type ->
            lastTappedPosition?.let { pos ->
                if (map.isValidTowerLocation(pos.x, pos.y)) {
                    val previewTower = when (type) {
                        TowerType.BASIC -> BasicTower(pos)
                        TowerType.SNIPER -> SniperTower(pos)
                        TowerType.RAPID -> RapidTower(pos)
                    }
                    paint.alpha = 128
                    previewTower.draw(canvas, paint)
                    paint.alpha = 255
                }
            }
        }
    }

    /**
     * Gère les interactions tactiles de l'utilisateur.
     *
     * @param x Coordonnée X du point de contact
     * @param y Coordonnée Y du point de contact
     * @return true si l'événement a été traité, false sinon
     */
    @Synchronized


    fun selectTowerType(type: TowerType?) {
        synchronized(this) {
            // Désélectionner la tour actuelle si elle existe
            selectedTower?.deselect()
            selectedTower = null

            // Sélectionner le nouveau type de tour
            selectedTowerType = type
            lastTappedPosition = null

            Log.d("GameManager", "Type de tour sélectionné: $type")
        }
    }


    private fun victory() {
        isGameOver = true
        if (isFirstVictory) {
            highScore = score
            isFirstVictory = false
            sharedPreferences.edit().putInt("high_score", highScore).apply()
        } else {
            updateHighScore()
        }
        soundManager.playSound(SoundType.GAME_OVER)
        soundManager.pauseBackgroundMusic()
        notifyVictory()
    }

    private fun gameOver() {
        isGameOver = true
        soundManager.playSound(SoundType.GAME_OVER)
        soundManager.pauseBackgroundMusic()
        onGameOverListener?.invoke()
        notifyGameOver()
    }

    fun setOnGameOverListener(listener: () -> Unit) {
        onGameOverListener = listener
    }

    fun setOnWaveCompleteListener(listener: (Int) -> Unit) {
        onWaveCompleteListener = listener
    }

    fun setOnMoneyChangedListener(listener: (Int) -> Unit) {
        onMoneyChangedListener = listener
    }

    fun setOnHealthChangedListener(listener: (Int) -> Unit) {
        onHealthChangedListener = listener
    }

    fun setOnScoreChangedListener(listener: (Int) -> Unit) {
        onScoreChangedListener = listener
    }

    fun setScreenDimensions(width: Int, height: Int) {
        screenWidth = width
        screenHeight = height

        // Calculer les dimensions réelles basées sur les pourcentages
        towerMenuHeight = height * TOWER_MENU_HEIGHT_PERCENT
        gameAreaTop = 0f
        gameAreaBottom = height - towerMenuHeight

        Log.d("GameManager", "Screen dimensions updated: $width x $height")
        Log.d("GameManager", "Tower menu height: $towerMenuHeight")
        Log.d("GameManager", "Game area: top=$gameAreaTop, bottom=$gameAreaBottom")

        map.updatePath()
    }

    fun getScreenWidth(): Int = screenWidth
    fun getScreenHeight(): Int = screenHeight
    fun getMoney(): Int = money
    fun getHealth(): Int = health
    fun getScore(): Int = score
    fun getCurrentWave(): Int = currentWave
    fun isGameOver(): Boolean = isGameOver

    @Synchronized

    fun addMoney(amount: Int) {
        if (amount <= 0 || isGameOver) return
        try {
            val oldMoney = money
            money = (money + amount).coerceIn(0, 9999)
            if (money != oldMoney) {
                onMoneyChangedListener?.invoke(money)
                Log.d("GameManager", "Argent mis à jour: $oldMoney -> $money (+$amount)")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("GameManager", "Erreur lors de l'ajout d'argent", e)
        }
    }

    @Synchronized


    // Getters pour les dimensions

    fun getGameAreaBottom(): Float = gameAreaBottom

    fun handleGameAreaTap(x: Float, y: Float) {
        if (!isGameStarted || isGameOver) return

        try {
            synchronized(this) {
                // Vérifier si on a tapé sur une tour existante (uniquement pour la sélection)
                val tappedTower = towers.find { tower ->
                    val distance = sqrt(
                        (x - tower.position.x).pow(2) + (y - tower.position.y).pow(2)
                    )
                    distance < 40f // Réduire la zone de sélection à 40 pixels autour du centre
                }

                if (tappedTower != null) {
                    // Si on a déjà une tour sélectionnée, la désélectionner
                    if (selectedTower == tappedTower) {
                        selectedTower?.deselect()
                        selectedTower = null
                        soundManager.playSound(SoundType.BUTTON_CLICK)
                        return
                    }
                    // Sinon, sélectionner la nouvelle tour
                    selectedTower?.deselect()
                    selectedTower = tappedTower
                    selectedTower?.select()
                    selectedTowerType = null
                    soundManager.playSound(SoundType.BUTTON_CLICK)
                    return
                }

                // Si on a un type de tour sélectionné, essayer de la placer
                selectedTowerType?.let { type ->
                    if (map.isValidTowerLocation(x, y)) {
                        try {
                            if (money >= type.cost) {
                                val tower = when (type) {
                                    TowerType.BASIC -> BasicTower(PointF(x, y))
                                    TowerType.SNIPER -> SniperTower(PointF(x, y))
                                    TowerType.RAPID -> RapidTower(PointF(x, y))
                                }

                                towers.add(tower)
                                money -= type.cost
                                notifyMoneyChanged()
                                soundManager.playSound(SoundType.TOWER_PLACED)

                                if (!firstTowerPlaced) {
                                    firstTowerPlaced = true
                                    val waypoints = map.getWayPoints()
                                    if (waypoints.isNotEmpty()) {
                                        waveManager.reset()
                                        currentWave = 1
                                        waveManager.startNextWave(waypoints.first())
                                        soundManager.playSound(SoundType.WAVE_START)
                                        Log.d(
                                            "GameManager",
                                            "Première vague démarrée après placement de la première tour"
                                        )
                                    }
                                }

                                Log.d(
                                    "GameManager",
                                    "Tour placée avec succès: type=$type, couleur=${type.color}"
                                )
                            } else {
                                soundManager.playSound(SoundType.ERROR)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Log.e("GameManager", "Erreur lors du placement de la tour", e)
                            soundManager.playSound(SoundType.BUTTON_CLICK)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        selectedTowerType = null
        lastTappedPosition = null
    }


    fun release() {
        soundManager.release()
    }

    private fun handleEnemyHit(enemy: Enemy) {
        if (isGameOver) return

        synchronized(this) {
            try {
                // Augmenter le score à chaque hit
                val hitScore = when (enemy) {
                    is Virus -> 2
                    is Bacteria -> 3
                    is Parasite -> 5
                    else -> 1
                }
                score += hitScore
                updateHighScore()
                onScoreChangedListener?.invoke(score)
                Log.d(
                    "GameManager",
                    "Enemy touché: ${enemy.javaClass.simpleName}, Score: +$hitScore (Total: $score)"
                )
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("GameManager", "Erreur lors de la mise à jour du score (hit)", e)
            }
        }
    }

    fun getHighScore(): Int = if (isFirstVictory) -1 else highScore

    private fun updateHighScore() {
        if (score > highScore) {
            highScore = score
            isFirstVictory = false
            sharedPreferences.edit().putInt("high_score", highScore).apply()
        }
    }


    private fun notifyMoneyChanged() {
        onMoneyChangedListener?.invoke(money)
        stateObservable.notifyMoneyChanged(money)
    }

    private fun notifyHealthChanged() {
        onHealthChangedListener?.invoke(health)
        stateObservable.notifyHealthChanged(health)
    }

    private fun notifyScoreChanged() {
        onScoreChangedListener?.invoke(score)
        stateObservable.notifyScoreChanged(score)
    }

    private fun notifyWaveChanged() {
        stateObservable.notifyWaveChanged(currentWave)
    }

    private fun notifyGameOver() {
        onGameOverListener?.invoke()
        stateObservable.notifyGameOver()
    }

    private fun notifyVictory() {
        stateObservable.notifyVictory()
    }

    fun addGameStateObserver(observer: GameStateObserver) {
        stateObservable.addObserver(observer)
    }


}


