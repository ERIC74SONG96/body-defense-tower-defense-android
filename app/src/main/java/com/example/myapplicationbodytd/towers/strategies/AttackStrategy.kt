package com.example.myapplicationbodytd.towers.strategies

import android.graphics.Color
import android.graphics.PointF
import com.example.myapplicationbodytd.enemies.Enemy
import kotlin.math.sqrt

interface AttackStrategy {
    fun findTarget(towerPosition: PointF, range: Float, enemies: List<Enemy>): Enemy?
    fun getRange(): Float
    fun getDamage(): Float
    fun getAttackSpeed(): Float
    fun getProjectileSpeed(): Float
    fun getProjectileColor(): Int
}

class BasicAttackStrategy : AttackStrategy {
    override fun findTarget(towerPosition: PointF, range: Float, enemies: List<Enemy>): Enemy? {
        return enemies
            .minByOrNull { enemy ->
                calculateDistance(towerPosition, enemy.position)
            }
            ?.takeIf { calculateDistance(towerPosition, it.position) <= range }
    }

    override fun getRange(): Float = 200f
    override fun getDamage(): Float = 20f
    override fun getAttackSpeed(): Float = 1.5f
    override fun getProjectileSpeed(): Float = 1200f
    override fun getProjectileColor(): Int = Color.parseColor("#3498DB")

    private fun calculateDistance(p1: PointF, p2: PointF): Float {
        val dx = p2.x - p1.x
        val dy = p2.y - p1.y
        return sqrt((dx * dx + dy * dy).toDouble()).toFloat()
    }
}

class SniperAttackStrategy : AttackStrategy {
    override fun findTarget(towerPosition: PointF, range: Float, enemies: List<Enemy>): Enemy? {
        return enemies
            .minByOrNull { enemy ->
                calculateDistance(towerPosition, enemy.position)
            }
            ?.takeIf { calculateDistance(towerPosition, it.position) <= range }
    }

    override fun getRange(): Float = 300f
    override fun getDamage(): Float = 75f
    override fun getAttackSpeed(): Float = 1.0f
    override fun getProjectileSpeed(): Float = 3000f
    override fun getProjectileColor(): Int = Color.parseColor("#E74C3C")

    private fun calculateDistance(p1: PointF, p2: PointF): Float {
        val dx = p2.x - p1.x
        val dy = p2.y - p1.y
        return sqrt((dx * dx + dy * dy).toDouble()).toFloat()
    }
}

class RapidAttackStrategy : AttackStrategy {
    override fun findTarget(towerPosition: PointF, range: Float, enemies: List<Enemy>): Enemy? {
        return enemies
            .firstOrNull { enemy ->
                calculateDistance(towerPosition, enemy.position) <= range
            }
    }

    override fun getRange(): Float = 150f
    override fun getDamage(): Float = 10f
    override fun getAttackSpeed(): Float = 5.0f
    override fun getProjectileSpeed(): Float = 2000f
    override fun getProjectileColor(): Int = Color.parseColor("#2ECC71")

    private fun calculateDistance(p1: PointF, p2: PointF): Float {
        val dx = p2.x - p1.x
        val dy = p2.y - p1.y
        return sqrt((dx * dx + dy * dy).toDouble()).toFloat()
    }
} 