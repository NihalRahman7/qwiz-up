package com.crosemont.qwizup.accèsAuxDonnées

import com.crosemont.qwizup.domaine.entites.RésultatPartie
import java.time.LocalDate

/**
 * Source « bidon » : des résultats codés en dur, gardés en mémoire seulement.
 * Sert aux tests et à simuler des données sans fichier.
 */

private const val JOUR = 86_400L // Secondes dans une journée
private fun maintenant() = System.currentTimeMillis() / 1000

class SourceRésultatsBidon(
    résultatsDeDepart: List<RésultatPartie> = listOf(
        RésultatPartie(1, 4, 5, maintenant()),
        RésultatPartie(2, 3, 5, maintenant() - JOUR),
        RésultatPartie(3, 5, 5, maintenant() - 2 * JOUR)
    )
) : SourceRésultats {

    private val résultats = résultatsDeDepart.toMutableList()

    override fun lireRésultats(): List<RésultatPartie> = résultats.toList()

    override fun ajouterRésultat(resultat: RésultatPartie) {
        résultats.add(resultat)
    }
}