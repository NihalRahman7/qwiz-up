package com.crosemont.qwizup.accèsAuxDonnées

import com.crosemont.qwizup.domaine.entites.Progression
import java.io.File

/**
 * Garde les parties pas finies dans un fichier sur l'appareil.
 * Une ligne par quiz : quizId;indiceQuestion;score;total  (ex. : 7;3;2;10)
 */
class SourceProgressionLocale(private val fichier: File) : SourceProgression {

    override fun lireProgressions(): List<Progression> {
        if (!fichier.exists()) return emptyList()   // aucune partie sauvegardée encore
        return fichier.readLines()
            .filter { it.isNotBlank() }
            .map { ligne ->
                val (quizId, indice, score, total) = ligne.split(";")
                Progression(quizId.toInt(), indice.toInt(), score.toInt(), total.toInt())
            }
    }

    override fun écrireProgressions(progressions: List<Progression>) {
        fichier.writeText(progressions.joinToString("\n") { "${it.quizId};${it.indiceQuestion};${it.score};${it.total}" })
    }

    companion object {
        const val NOM_FICHIER = "progressions.txt"   // le jeu écrit, l'accueil lit
    }
}