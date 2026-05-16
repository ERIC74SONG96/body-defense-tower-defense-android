package com.example.myapplicationbodytd.observers

/**
 * Interface définissant les événements de jeu qui peuvent être observés.
 * Les classes qui implémentent cette interface seront notifiées des changements d'état du jeu.
 */
interface GameStateObserver {
    /**
     * Appelé lorsque le score change
     * @param newScore Le nouveau score
     */
    fun onScoreChanged(newScore: Int)

    /**
     * Appelé lorsque la santé du joueur change
     * @param newHealth La nouvelle valeur de santé
     */
    fun onHealthChanged(newHealth: Int)

    /**
     * Appelé lorsque la vague change
     * @param waveNumber Le numéro de la nouvelle vague
     */
    fun onWaveChanged(waveNumber: Int)

    /**
     * Appelé lorsque le jeu est terminé (game over)
     */
    fun onGameOver()

    /**
     * Appelé lorsque le joueur remporte la partie
     */
    fun onVictory()

    /**
     * Appelé lorsque l'argent change
     * @param money La nouvelle valeur d'argent
     */
    fun onMoneyChanged(money: Int)
} 