package com.pokerassistant

class PokerStrategyEngine {

    fun calculateRecommendedAction(gameState: PokerGameState): RecommendedAction {
        val handStrength = evaluateHandStrength(gameState.myHand, gameState.tableCards)
        val potOdds = calculatePotOdds(gameState)
        val impliedOdds = calculateImpliedOdds(gameState)
        
        return when {
            handStrength >= 0.8 -> RecommendedAction.ALL_IN
            handStrength >= 0.6 -> RecommendedAction.RAISE
            handStrength >= 0.4 && potOdds > 0.2 -> RecommendedAction.CALL
            else -> RecommendedAction.FOLD
        }
    }

    private fun evaluateHandStrength(hand: List<Card>, tableCards: List<Card>): Double {
        if (hand.isEmpty()) return 0.0
        
        val allCards = hand + tableCards
        
        val highCards = setOf("A", "K", "Q", "J")
        var strength = 0.0
        
        val ranks = hand.map { it.rank }
        
        if (ranks.size == 2 && ranks[0] == ranks[1]) {
            strength += 0.3
            if (highCards.contains(ranks[0])) {
                strength += 0.2
            }
        }
        
        if (hand.size == 2) {
            val isSuited = hand[0].suit == hand[1].suit
            if (isSuited) strength += 0.1
            
            val rankOrder = listOf("2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A")
            val r1 = rankOrder.indexOf(hand[0].rank)
            val r2 = rankOrder.indexOf(hand[1].rank)
            val gap = Math.abs(r1 - r2)
            if (gap <= 1) strength += 0.15
            if (gap <= 2 && highCards.any { it in ranks }) strength += 0.1
        }
        
        when (tableCards.size) {
            3 -> { 
                strength += evaluateFlop(hand, tableCards)
            }
            4 -> { 
                strength += evaluateTurn(hand, tableCards)
            }
            5 -> { 
                strength += evaluateRiver(hand, tableCards)
            }
        }
        
        return strength.coerceIn(0.0, 1.0)
    }

    private fun evaluateFlop(hand: List<Card>, flop: List<Card>): Double {
        var bonus = 0.0
        val allCards = hand + flop
        
        val rankCounts = allCards.groupingBy { it.rank }.eachCount()
        if (rankCounts.any { it.value >= 3 }) bonus += 0.4
        else if (rankCounts.any { it.value >= 2 }) bonus += 0.2
        
        val suitCounts = allCards.groupingBy { it.suit }.eachCount()
        if (suitCounts.any { it.value >= 4 }) bonus += 0.3
        else if (suitCounts.any { it.value >= 3 }) bonus += 0.15
        
        return bonus
    }

    private fun evaluateTurn(hand: List<Card>, turn: List<Card>): Double {
        return evaluateFlop(hand, turn)
    }

    private fun evaluateRiver(hand: List<Card>, river: List<Card>): Double {
        var bonus = 0.0
        val allCards = hand + river
        
        val rankCounts = allCards.groupingBy { it.rank }.eachCount()
        if (rankCounts.any { it.value == 4 }) bonus += 0.5
        else if (rankCounts.any { it.value >= 3 } && rankCounts.filter { it.value >= 2 }.size >= 2) bonus += 0.45
        else if (rankCounts.any { it.value == 3 }) bonus += 0.35
        else if (rankCounts.filter { it.value == 2 }.size >= 2) bonus += 0.25
        else if (rankCounts.any { it.value == 2 }) bonus += 0.15
        
        val suitCounts = allCards.groupingBy { it.suit }.eachCount()
        if (suitCounts.any { it.value >= 5 }) bonus += 0.4
        
        return bonus
    }

    private fun calculatePotOdds(gameState: PokerGameState): Double {
        if (gameState.currentBet <= 0) return 1.0
        val totalPot = gameState.potSize + gameState.currentBet
        return gameState.currentBet / totalPot
    }

    private fun calculateImpliedOdds(gameState: PokerGameState): Double {
        return calculatePotOdds(gameState) * 1.5
    }

    fun formatAction(action: RecommendedAction): String {
        return when (action) {
            RecommendedAction.FOLD -> "弃牌 (Fold)"
            RecommendedAction.CALL -> "跟注 (Call)"
            RecommendedAction.RAISE -> "加注 (Raise)"
            RecommendedAction.ALL_IN -> "All-in"
        }
    }

    fun formatCards(cards: List<Card>): String {
        if (cards.isEmpty()) return "--"
        return cards.joinToString(" ") { "${it.rank}${it.suit}" }
    }
}
