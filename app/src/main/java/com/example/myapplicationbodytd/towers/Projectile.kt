package com.example.myapplicationbodytd.towers

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.BlurMaskFilter
import android.util.Log
import com.example.myapplicationbodytd.enemies.Enemy
import com.example.myapplicationbodytd.managers.SoundManager
import com.example.myapplicationbodytd.managers.SoundType
import com.example.myapplicationbodytd.utils.ApplicationContextProvider
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.PI

class Projectile(
    private val startPosition: PointF,
    private val targetPosition: PointF,
    private val speed: Float,
    val damage: Float,
    private val color: Int
) {
    private var currentPosition = PointF(startPosition.x, startPosition.y)
    private var _isActive = true
    val isActive: Boolean
        get() = _isActive
    private var distanceTraveled = 0f
    private val maxDistance = calculateDistance(startPosition, targetPosition)
    private var animationProgress = 0f
    private var targetEnemy: Enemy? = null
    private val soundManager = SoundManager.getInstance(ApplicationContextProvider.getContext())

    private val direction = PointF(
        (targetPosition.x - startPosition.x) / maxDistance,
        (targetPosition.y - startPosition.y) / maxDistance
    )

    init {
        Log.d("Projectile", "Création d'un nouveau projectile")
        try {
            soundManager.playSound(SoundType.ENEMY_HIT)
            Log.d("Projectile", "Son de tir joué")
        } catch (e: Exception) {
            Log.e("Projectile", "Erreur lors de la lecture du son", e)
        }
    }

    fun update(deltaTime: Float, enemies: List<Enemy>): Enemy? {
        if (!_isActive) return null

        // Mise à jour de la position avec interpolation
        val step = speed * deltaTime
        currentPosition.x += direction.x * step
        currentPosition.y += direction.y * step
        distanceTraveled += step
        animationProgress += deltaTime

        // Si on n'a pas encore de cible, en trouver une
        if (targetEnemy == null) {
            targetEnemy = enemies.minByOrNull { enemy ->
                calculateDistance(currentPosition, enemy.position)
            }
        }

        // Vérifier la collision avec la cible
        targetEnemy?.let { enemy ->
            if (!enemy.isDead()) {
                val distance = calculateDistance(currentPosition, enemy.position)
                if (distance < 30f) { // Zone de collision plus large
                    _isActive = false
                    return enemy
                }
            }
        }

        // Si on est proche de la position cible, chercher une nouvelle cible
        if (distanceTraveled >= maxDistance * 0.9f) {
            targetEnemy = enemies.minByOrNull { enemy ->
                calculateDistance(currentPosition, enemy.position)
            }
        }

        // Désactiver si la distance maximale est atteinte
        if (distanceTraveled >= maxDistance * 1.2f) {
            _isActive = false
        }

        return null
    }

    fun draw(canvas: Canvas, paint: Paint) {
        if (!_isActive) return

        // Dessiner le projectile principal
        paint.color = color
        paint.style = Paint.Style.FILL
        canvas.drawCircle(currentPosition.x, currentPosition.y, 8f, paint)

        // Dessiner un contour pour le projectile
        paint.color = Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(currentPosition.x, currentPosition.y, 8f, paint)

        // Dessiner un halo autour du projectile
        paint.color = Color.argb(100, Color.red(color), Color.green(color), Color.blue(color))
        paint.style = Paint.Style.FILL
        canvas.drawCircle(currentPosition.x, currentPosition.y, 12f, paint)
    }

    private fun calculateDistance(start: PointF, end: PointF): Float {
        val dx = end.x - start.x
        val dy = end.y - start.y
        return sqrt(dx * dx + dy * dy)
    }
}