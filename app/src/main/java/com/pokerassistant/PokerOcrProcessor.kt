package com.pokerassistant

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PokerOcrProcessor {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun processImage(bitmap: Bitmap): PokerGameState = withContext(Dispatchers.IO) {
        val deferred = CompletableDeferred<PokerGameState>()
        val image = InputImage.fromBitmap(bitmap, 0)
        
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val gameState = parseGameState(visionText.text)
                deferred.complete(gameState)
            }
            .addOnFailureListener { e ->
                deferred.complete(PokerGameState())
            }
        
        deferred.await()
    }

    private fun parseGameState(text: String): PokerGameState {
        val myHand = parseMyHand(text)
        val tableCards = parseTableCards(text)
        val betSizes = parseBetSizes(text)
        val potSize = parsePotSize(text)
        
        return PokerGameState(
            myHand = myHand,
            tableCards = tableCards,
            potSize = potSize,
            gamePhase = determineGamePhase(tableCards.size)
        )
    }

    private fun parseMyHand(text: String): List<Card> {
        val cards = mutableListOf<Card>()
        val cardPattern = Regex("([AKQJT2-9])([♠♥♦♣]|[shdc])", RegexOption.IGNORE_CASE)
        
        cardPattern.findAll(text).take(2).forEach { match ->
            val rank = normalizeRank(match.groupValues[1])
            val suit = normalizeSuit(match.groupValues[2])
            cards.add(Card(rank, suit))
        }
        
        return cards
    }

    private fun parseTableCards(text: String): List<Card> {
        val cards = mutableListOf<Card>()
        val cardPattern = Regex("([AKQJT2-9])([♠♥♦♣]|[shdc])", RegexOption.IGNORE_CASE)
        
        cardPattern.findAll(text).drop(2).take(5).forEach { match ->
            val rank = normalizeRank(match.groupValues[1])
            val suit = normalizeSuit(match.groupValues[2])
            cards.add(Card(rank, suit))
        }
        
        return cards
    }

    private fun parseBetSizes(text: String): List<Double> {
        val numbers = mutableListOf<Double>()
        val numberPattern = Regex("\\$?(\\d+(?:\\.\\d+)?)")
        
        numberPattern.findAll(text).forEach { match ->
            match.groupValues[1].toDoubleOrNull()?.let { numbers.add(it) }
        }
        
        return numbers
    }

    private fun parsePotSize(text: String): Double {
        val potPattern = Regex("(?:pot|奖池|底池)[:\\s]*\\$?(\\d+(?:\\.\\d+)?)", RegexOption.IGNORE_CASE)
        val match = potPattern.find(text)
        return match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
    }

    private fun normalizeRank(rank: String): String {
        return when (rank.uppercase()) {
            "T" -> "10"
            "J" -> "J"
            "Q" -> "Q"
            "K" -> "K"
            "A" -> "A"
            else -> rank.uppercase()
        }
    }

    private fun normalizeSuit(suit: String): String {
        return when (suit.lowercase()) {
            "s", "♠" -> "♠"
            "h", "♥" -> "♥"
            "d", "♦" -> "♦"
            "c", "♣" -> "♣"
            else -> suit
        }
    }

    private fun determineGamePhase(tableCardCount: Int): GamePhase {
        return when (tableCardCount) {
            0 -> GamePhase.PREFLOP
            3 -> GamePhase.FLOP
            4 -> GamePhase.TURN
            5 -> GamePhase.RIVER
            else -> GamePhase.PREFLOP
        }
    }

    fun close() {
        recognizer.close()
    }
}
