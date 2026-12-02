package com.crosemont.qwizup.accèsAuxDonnées

import com.crosemont.qwizup.domaine.entites.RésultatPartie
import java.io.File
import java.time.LocalDate
import java.time.ZoneId

/**
 * Garde les résultats dans un fichier sur l'appareil.
 * Une ligne par partie : quizId;score;total;date  (ex. : 1;4;5;2026-11-15)
 */
class SourceRésultatsLocale(private val fichier: File) : SourceRésultats {

    override fun lireRésultats(): List<RésultatPartie> {
        if (!fichier.exists()) return emptyList() // Premier lancement de l'app : aucun fichier, donc aucun résultat
        return fichier.readLines()
            .filter { it.isNotBlank() }
            .map { ligne ->
                val (quizId, score, total, moment) = ligne.split(";")
                RésultatPartie(quizId.toInt(), score.toInt(), total.toInt(), versSecondes(moment))
            }
    }

    override fun ajouterRésultat(resultat: RésultatPartie) {
        fichier.appendText("${resultat.quizId};${resultat.score};${resultat.total};${resultat.dateSecondes}\n") // On ajoute à la fin du fichier sans effacer les anciennes parties
    }

    // Nouveau formatage : déjà en secondes
    private fun versSecondes(texte: String): Long =
        if ('-' in texte) LocalDate.parse(texte).atTime(12, 0).atZone(ZoneId.systemDefault()).toEpochSecond()
        else texte.toLong()

    companion object {
        const val NOM_FICHIER =
            "resultats.txt" // Le même fichier est utilisé par l'accueil (lecture) et le jeu (écriture)
    }
}