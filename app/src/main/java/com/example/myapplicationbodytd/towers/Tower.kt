package com.example.myapplicationbodytd.towers

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import com.example.myapplicationbodytd.enemies.Enemy
import com.example.myapplicationbodytd.towers.strategies.AttackStrategy
import com.example.myapplicationbodytd.towers.strategies.BasicAttackStrategy
import com.example.myapplicationbodytd.towers.strategies.SniperAttackStrategy
import com.example.myapplicationbodytd.towers.strategies.RapidAttackStrategy


abstract class Tower(
    val position: PointF,
    protected var level: Int = 1
) {
    abstract val type: TowerType
    abstract val attackStrategy: AttackStrategy

    protected var lastAttackTime: Long = 0
    private var isSelected = false
    protected val projectiles = mutableListOf<Projectile>()
    protected var target: Enemy? = null
    protected var animationProgress = 0f
    
    // Callback pour les ennemis touchés
    var onEnemyHitListener: ((Enemy) -> Unit)? = null

    open fun update(currentTime: Long, enemies: List<Enemy>) {
        // Mise à jour de l'animation
        animationProgress = (animationProgress + 0.016f * attackStrategy.getAttackSpeed()) % 1f

        // Mise à jour des projectiles
        updateProjectiles(enemies)

        // Recherche d'une cible
        if (currentTime - lastAttackTime >= (1000 / attackStrategy.getAttackSpeed()).toLong()) {
            val currentTarget = attackStrategy.findTarget(position, attackStrategy.getRange(), enemies)
            if (currentTarget != null) {
                attack(currentTarget)
                lastAttackTime = currentTime
            }
        }
    }

    protected fun updateProjectiles(enemies: List<Enemy>) {
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val projectile = iterator.next()
            val hitEnemy = projectile.update(0.016f, enemies)
            if (hitEnemy != null) {
                hitEnemy.takeDamage(projectile.damage)
                onEnemyHitListener?.invoke(hitEnemy)
                iterator.remove()
            } else if (!projectile.isActive) {
                iterator.remove()
            }
        }
    }

    protected abstract fun attack(target: Enemy)

    protected abstract fun createProjectile(targetPosition: PointF): Projectile

    open fun draw(canvas: Canvas, paint: Paint) {
        // Dessiner la base de l'anticorps (partie centrale)
        paint.color = type.color
        paint.style = Paint.Style.FILL
        
        // Corps principal (vertical)
        val bodyLength = 40f
        val bodyWidth = 15f
        canvas.drawRect(
            position.x - bodyWidth/2,
            position.y - bodyLength/2,
            position.x + bodyWidth/2,
            position.y + bodyLength/2,
            paint
        )
        
        // Branches supérieures (en Y)
        val branchLength = 30f
        val branchWidth = 10f
        val angle = 45f // Angle des branches
        
        // Branche gauche
        canvas.save()
        canvas.rotate(-angle, position.x, position.y - bodyLength/2)
        canvas.drawRect(
            position.x - branchWidth/2,
            position.y - bodyLength/2 - branchLength,
            position.x + branchWidth/2,
            position.y - bodyLength/2,
            paint
        )
        canvas.restore()
        
        // Branche droite
        canvas.save()
        canvas.rotate(angle, position.x, position.y - bodyLength/2)
        canvas.drawRect(
            position.x - branchWidth/2,
            position.y - bodyLength/2 - branchLength,
            position.x + branchWidth/2,
            position.y - bodyLength/2,
            paint
        )
        canvas.restore()
        
        // Branche inférieure
        canvas.drawRect(
            position.x - branchWidth/2,
            position.y + bodyLength/2,
            position.x + branchWidth/2,
            position.y + bodyLength/2 + branchLength,
            paint
        )

        // Dessiner un contour pour l'anticorps
        paint.color = Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        
        // Contour du corps principal
        canvas.drawRect(
            position.x - bodyWidth/2,
            position.y - bodyLength/2,
            position.x + bodyWidth/2,
            position.y + bodyLength/2,
            paint
        )
        
        // Contour des branches
        canvas.save()
        canvas.rotate(-angle, position.x, position.y - bodyLength/2)
        canvas.drawRect(
            position.x - branchWidth/2,
            position.y - bodyLength/2 - branchLength,
            position.x + branchWidth/2,
            position.y - bodyLength/2,
            paint
        )
        canvas.restore()
        
        canvas.save()
        canvas.rotate(angle, position.x, position.y - bodyLength/2)
        canvas.drawRect(
            position.x - branchWidth/2,
            position.y - bodyLength/2 - branchLength,
            position.x + branchWidth/2,
            position.y - bodyLength/2,
            paint
        )
        canvas.restore()
        
        canvas.drawRect(
            position.x - branchWidth/2,
            position.y + bodyLength/2,
            position.x + branchWidth/2,
            position.y + bodyLength/2 + branchLength,
            paint
        )

        // Dessiner la portée si sélectionnée
        if (isSelected) {
            paint.color = Color.argb(50, Color.red(type.color), Color.green(type.color), Color.blue(type.color))
            paint.style = Paint.Style.FILL
            canvas.drawCircle(position.x, position.y, attackStrategy.getRange(), paint)
        }

        // Dessiner les projectiles
        projectiles.forEach { 
            paint.color = attackStrategy.getProjectileColor()
            it.draw(canvas, paint)
        }
    }

    fun select() { isSelected = true }
    fun deselect() { isSelected = false }
    fun canUpgrade(): Boolean = level < 3
    fun calculateUpgradeCost(): Int = 100 * level
    fun upgrade() { if (canUpgrade()) level++ }
}

class BasicTower(position: PointF) : Tower(position) {
    override val type = TowerType.BASIC
    override val attackStrategy = BasicAttackStrategy()

    override fun attack(target: Enemy) {
        projectiles.add(createProjectile(target.position))
    }

    override fun createProjectile(targetPosition: PointF): Projectile {
        return Projectile(
            startPosition = PointF(position.x, position.y),
            targetPosition = targetPosition,
            speed = attackStrategy.getProjectileSpeed(),
            damage = attackStrategy.getDamage(),
            color = attackStrategy.getProjectileColor()
        )
    }
}

class SniperTower(position: PointF) : Tower(position) {
    override val type = TowerType.SNIPER
    override val attackStrategy = SniperAttackStrategy()

    override fun attack(target: Enemy) {
        projectiles.add(createProjectile(target.position))
    }

    override fun createProjectile(targetPosition: PointF): Projectile {
        return Projectile(
            startPosition = PointF(position.x, position.y),
            targetPosition = targetPosition,
            speed = attackStrategy.getProjectileSpeed(),
            damage = attackStrategy.getDamage(),
            color = attackStrategy.getProjectileColor()
        )
    }
}

class RapidTower(position: PointF) : Tower(position) {
    override val type = TowerType.RAPID
    override val attackStrategy = RapidAttackStrategy()

    override fun attack(target: Enemy) {
        projectiles.add(createProjectile(target.position))
    }

    override fun createProjectile(targetPosition: PointF): Projectile {
        return Projectile(
            startPosition = PointF(position.x, position.y),
            targetPosition = targetPosition,
            speed = attackStrategy.getProjectileSpeed(),
            damage = attackStrategy.getDamage(),
            color = attackStrategy.getProjectileColor()
        )
    }
}
