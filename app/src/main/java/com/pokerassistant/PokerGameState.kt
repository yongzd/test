package com.pokerassistant

data class Card(
    val rank: String, 
    val suit: String 
)

data class Player(
    val position: Int,
    val betSize: Double = 0.0,
    val stackSize: Double = 0.0
)

data class PokerGameState(
    val myHand: List<Card> = emptyList(),
    val tableCards: List<Card> = emptyList(),
    val players: List<Player> = emptyList(),
    val potSize: Double = 0.0,
    val currentBet: Double = 0.0,
    val gamePhase: GamePhase = GamePhase.PREFLOP
)

enum class GamePhase {
    PREFLOP, FLOP, TURN, RIVER
}

enum class RecommendedAction {
    FOLD, CALL, RAISE, ALL_IN
}
