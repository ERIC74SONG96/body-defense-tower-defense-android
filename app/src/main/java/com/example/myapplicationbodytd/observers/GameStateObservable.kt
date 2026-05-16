package com.example.myapplicationbodytd.observers


import java.util.concurrent.CopyOnWriteArrayList

/**
 * Classe observable qui gère les observateurs du jeu.
 * Permet de notifier les changements d'état du jeu.
 */
class GameStateObservable {
    private val observers = CopyOnWriteArrayList<GameStateObserver>()

    /**
     * Ajoute un observateur à la liste
     * @param observer L'observateur à ajouter
     */
    fun addObserver(observer: GameStateObserver) {
        observers.add(observer)
    }


    /**
     * Notifie tous les observateurs d'un changement de score
     * @param score Le nouveau score
     */
    fun notifyScoreChanged(score: Int) {
        observers.forEach { it.onScoreChanged(score) }
    }

    /**
     * Notifie tous les observateurs d'un changement de santé
     * @param health La nouvelle valeur de santé
     */
    fun notifyHealthChanged(health: Int) {
        observers.forEach { it.onHealthChanged(health) }
    }

    /**
     * Notifie tous les observateurs d'un changement de vague
     * @param waveNumber Le numéro de la nouvelle vague
     */
    fun notifyWaveChanged(waveNumber: Int) {
        observers.forEach { it.onWaveChanged(waveNumber) }
    }

    /**
     * Notifie tous les observateurs que le jeu est terminé
     */
    fun notifyGameOver() {
        observers.forEach { it.onGameOver() }
    }

    /**
     * Notifie tous les observateurs que le joueur a gagné
     */
    fun notifyVictory() {
        observers.forEach { it.onVictory() }
    }

    fun notifyMoneyChanged(money: Int) {
        observers.forEach { it.onMoneyChanged(money) }
    }
} 