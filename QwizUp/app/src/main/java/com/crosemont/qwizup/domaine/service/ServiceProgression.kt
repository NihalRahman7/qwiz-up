package com.crosemont.qwizup.domaine.service

import com.crosemont.qwizup.accèsAuxDonnées.SourceProgression
import com.crosemont.qwizup.domaine.entites.Progression

/** Sauvegarde, lit et efface les parties pas finies (une seule par quiz). */
class ServiceProgression(private val source: SourceProgression) {

    fun enregistrer(progression: Progression) {}

    fun obtenir(quizId: Int): Progression? = null

    fun effacer(quizId: Int) {}

    fun obtenirToutes(): List<Progression> = emptyList()
}