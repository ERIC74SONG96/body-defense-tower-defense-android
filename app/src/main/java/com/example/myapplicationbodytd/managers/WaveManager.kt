package com.example.myapplicationbodytd.managers

import android.graphics.PointF
import android.util.Log
import com.example.myapplicationbodytd.enemies.Bacteria
import com.example.myapplicationbodytd.enemies.Enemy
import com.example.myapplicationbodytd.enemies.Parasite
import com.example.myapplicationbodytd.enemies.Virus

class WaveManager {
    private var currentWave = 1
    private val enemiesToSpawn = mutableListOf<Enemy>()
    private var spawnTimer = 0f
    private val spawnInterval = 0.5f
    private var isWaveInProgress = false
    private var hasSpawnStarted = false
    private var allEnemiesSpawned = false
    private val minDistanceBetweenEnemies = 50f

    private fun spawnEnemy(enemy: Enemy, spawnedEnemies: MutableList<Enemy>) {
        spawnedEnemies.add(enemy)
        enemiesToSpawn.removeAt(0)
        Log.d("WaveManager", "Ennemi spawné: ${enemy.javaClass.simpleName} (restants: ${enemiesToSpawn.size})")
    }

    fun startNextWave(spawnPoint: PointF) {
        if (isWaveInProgress || currentWave > 5) {
            Log.d("WaveManager", "Impossible de démarrer la vague: isWaveInProgress=$isWaveInProgress, currentWave=$currentWave")
            return
        }
        
        Log.d("WaveManager", "=== DÉMARRAGE DE LA VAGUE $currentWave ===")
        isWaveInProgress = true
        hasSpawnStarted = false
        allEnemiesSpawned = false
        enemiesToSpawn.clear()
        spawnTimer = 0f
        
        var currentY = spawnPoint.y
        
        when (currentWave) {
            1 -> {
                // Vague 1: 8 Virus
                repeat(8) { i ->
                    Log.d("WaveManager", "Vague 1 - Création Virus ${i+1} à y=$currentY")
                    val virus = Virus(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(virus)
                    currentY -= minDistanceBetweenEnemies
                }
                Log.d("WaveManager", "Vague 1: 8 Virus créés (total: ${enemiesToSpawn.size})")
            }
            2 -> {
                // Vague 2: 6 Virus + 6 Bactéries alternés
                repeat(6) { i ->
                    Log.d("WaveManager", "Vague 2 - Création Virus ${i+1} à y=$currentY")
                    val virus = Virus(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(virus)
                    currentY -= minDistanceBetweenEnemies
                    
                    Log.d("WaveManager", "Vague 2 - Création Bactérie ${i+1} à y=$currentY")
                    val bacteria = Bacteria(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(bacteria)
                    currentY -= minDistanceBetweenEnemies
                }
                Log.d("WaveManager", "Vague 2: 6 Virus + 6 Bactéries créés (total: ${enemiesToSpawn.size})")
            }
            3 -> {
                // Vague 3: 5 Virus puis 11 Bactéries
                repeat(5) { i ->
                    Log.d("WaveManager", "Vague 3 - Création Virus ${i+1} à y=$currentY")
                    val virus = Virus(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(virus)
                    currentY -= minDistanceBetweenEnemies
                }
                repeat(11) { i ->
                    Log.d("WaveManager", "Vague 3 - Création Bactérie ${i+1} à y=$currentY")
                    val bacteria = Bacteria(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(bacteria)
                    currentY -= minDistanceBetweenEnemies
                }
                Log.d("WaveManager", "Vague 3: 5 Virus + 11 Bactéries créés (total: ${enemiesToSpawn.size})")
            }
            4 -> {
                // Vague 4: 7 groupes de Virus + Bactérie + Parasite
                repeat(7) { i ->
                    Log.d("WaveManager", "Vague 4 - Création Virus ${i+1} à y=$currentY")
                    val virus = Virus(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(virus)
                    currentY -= minDistanceBetweenEnemies
                    
                    Log.d("WaveManager", "Vague 4 - Création Bactérie ${i+1} à y=$currentY")
                    val bacteria = Bacteria(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(bacteria)
                    currentY -= minDistanceBetweenEnemies
                    
                    Log.d("WaveManager", "Vague 4 - Création Parasite ${i+1} à y=$currentY")
                    val parasite = Parasite(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(parasite)
                    currentY -= minDistanceBetweenEnemies
                }
                Log.d("WaveManager", "Vague 4: 7 Virus + 7 Bactéries + 7 Parasites créés (total: ${enemiesToSpawn.size})")
            }
            5 -> {
                // Vague 5: 6 groupes de Virus + Bactérie + 2 Parasites
                repeat(6) { i ->
                    Log.d("WaveManager", "Vague 5 - Création Virus ${i+1} à y=$currentY")
                    val virus = Virus(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(virus)
                    currentY -= minDistanceBetweenEnemies
                    
                    Log.d("WaveManager", "Vague 5 - Création Bactérie ${i+1} à y=$currentY")
                    val bacteria = Bacteria(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(bacteria)
                    currentY -= minDistanceBetweenEnemies
                    
                    Log.d("WaveManager", "Vague 5 - Création Parasite ${i+1}-1 à y=$currentY")
                    val parasite1 = Parasite(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(parasite1)
                    currentY -= minDistanceBetweenEnemies
                    
                    Log.d("WaveManager", "Vague 5 - Création Parasite ${i+1}-2 à y=$currentY")
                    val parasite2 = Parasite(PointF(spawnPoint.x, currentY))
                    enemiesToSpawn.add(parasite2)
                    currentY -= minDistanceBetweenEnemies
                }
                Log.d("WaveManager", "Vague 5: 6 Virus + 6 Bactéries + 12 Parasites créés (total: ${enemiesToSpawn.size})")
            }
        }
        
        // Vérifier les types d'ennemis créés
        Log.d("WaveManager", "=== VÉRIFICATION DES TYPES D'ENNEMIS CRÉÉS POUR LA VAGUE $currentWave ===")
        enemiesToSpawn.groupBy { it.javaClass.simpleName }.forEach { (type, list) ->
            Log.d("WaveManager", "- $type: ${list.size}")
        }
        Log.d("WaveManager", "=== FIN DE LA CRÉATION DES ENNEMIS POUR LA VAGUE $currentWave ===")
    }

    fun update(deltaTime: Float, activeEnemies: List<Enemy>): List<Enemy> {
        if (!isWaveInProgress) {
            Log.d("WaveManager", "update: Pas de vague en cours")
            return emptyList()
        }

        val spawnedEnemies = mutableListOf<Enemy>()
        
        if (!hasSpawnStarted) {
            hasSpawnStarted = true
            val initialSpawnCount = when (currentWave) {
                5 -> 4  // Pour la vague 5, on spawn 4 ennemis initialement (1 groupe complet)
                else -> 2  // Pour les autres vagues, on spawn 2 ennemis
            }
            Log.d("WaveManager", "Premier spawn de la vague $currentWave: $initialSpawnCount ennemis")
            repeat(initialSpawnCount) {
                enemiesToSpawn.firstOrNull()?.let { enemy ->
                    spawnEnemy(enemy, spawnedEnemies)
                }
            }
        }
        
        spawnTimer += deltaTime
        
        while (spawnTimer >= spawnInterval && enemiesToSpawn.isNotEmpty()) {
            spawnTimer -= spawnInterval
            val spawnCount = when (currentWave) {
                5 -> minOf(4, enemiesToSpawn.size)  // Pour la vague 5, on spawn jusqu'à 4 ennemis à la fois
                else -> minOf(2, enemiesToSpawn.size)  // Pour les autres vagues, on spawn jusqu'à 2 ennemis à la fois
            }
            repeat(spawnCount) {
                enemiesToSpawn.firstOrNull()?.let { enemy ->
                    spawnEnemy(enemy, spawnedEnemies)
                }
            }
        }
        
        // Vérifier si tous les ennemis ont été spawnés
        if (enemiesToSpawn.isEmpty() && !allEnemiesSpawned) {
            allEnemiesSpawned = true
            Log.d("WaveManager", "=== TOUS LES ENNEMIS DE LA VAGUE $currentWave ONT ÉTÉ GÉNÉRÉS ===")
        }
        
        // Vérifier si la vague est terminée
        if (allEnemiesSpawned && activeEnemies.isEmpty()) {
            Log.d("WaveManager", "=== VAGUE $currentWave TERMINÉE - TOUS LES ENNEMIS ÉLIMINÉS ===")
            isWaveInProgress = false
            if (currentWave < 5) {
                currentWave++
                Log.d("WaveManager", "=== PASSAGE À LA VAGUE $currentWave ===")
            }
        }
        
        // Vérifier les types d'ennemis spawnés
        if (spawnedEnemies.isNotEmpty()) {
            Log.d("WaveManager", "=== VÉRIFICATION DES TYPES D'ENNEMIS SPAWNÉS ===")
            spawnedEnemies.groupBy { it.javaClass.simpleName }.forEach { (type, list) ->
                Log.d("WaveManager", "- $type: ${list.size}")
            }
        }
        
        return spawnedEnemies
    }

    fun isWaveComplete(): Boolean = !isWaveInProgress && allEnemiesSpawned


    fun reset() {
        currentWave = 1
        enemiesToSpawn.clear()
        spawnTimer = 0f
        isWaveInProgress = false
        hasSpawnStarted = false
        allEnemiesSpawned = false
    }

    fun isWaveInProgress(): Boolean = isWaveInProgress
}
