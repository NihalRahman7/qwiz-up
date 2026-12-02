package com.crosemont.qwizup.domaine.service

import com.crosemont.qwizup.accèsAuxDonnées.SourceProgression
import com.crosemont.qwizup.domaine.entites.Progression

/** Sauvegarde, lit et efface les parties pas finies (une seule par quiz, la plus récente en premier). */
class ServiceProgression(private val source: SourceProgression) {

    fun enregistrer(progression: Progression) {
        val autres = lire().filter { it.quizId != progression.quizId }
        écrire(listOf(progression) + autres)
    }

    fun obtenir(quizId: Int): Progression? = lire().find { it.quizId == quizId }

    fun effacer(quizId: Int) {
        écrire(lire().filter { it.quizId != quizId })
    }

    fun obtenirToutes(): List<Progression> = lire()

    private fun lire(): List<Progression> =
        try {
            source.lireProgressions()
        } catch (e: Exception) {
            throw ServiceException("Impossible de lire les parties en cours")
        }

    private fun écrire(progressions: List<Progression>) {
        try {
            source.écrireProgressions(progressions)
        } catch (e: Exception) {
            throw ServiceException("Impossible de sauvegarder la partie")
        }
    }
}