package com.crosemont.qwizup.accèsAuxDonnées.fichier

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnéesLocale
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException
import java.io.File
import java.io.IOException

/**
 * Source « fichier » : les données sont sauvegardées dans des fichiers texte, dans le dossier de l'app.
 * Elles restent donc là quand on ferme l'application.
 * Les erreurs de fichier ne sortent pas d'ici : elles deviennent des SourceDeDonnéesException.
 */
class SourceFichier(dossier: File) : SourceDeDonnéesLocale {

    // Un titre de quiz par ligne
    private val fichierFavoris = File(dossier, NOM_FICHIER_FAVORIS)

    override fun lireFavoris(): Set<String> =
        try {
            if (!fichierFavoris.exists()) emptySet()   // Aucun favori n'a encore été sauvegardé
            else fichierFavoris.readLines().filter { it.isNotBlank() }.toSet()
        } catch (e: IOException) {
            throw SourceDeDonnéesException("Impossible de lire les favoris")
        } catch (e: SecurityException) {
            throw SourceDeDonnéesException("Impossible de lire les favoris")
        }

    override fun écrireFavoris(titres: Set<String>) {
        try {
            fichierFavoris.writeText(titres.joinToString("\n"))
        } catch (e: IOException) {
            throw SourceDeDonnéesException("Impossible de sauvegarder les favoris")
        } catch (e: SecurityException) {
            throw SourceDeDonnéesException("Impossible de sauvegarder les favoris")
        }
    }

    companion object {
        const val NOM_FICHIER_FAVORIS = "favoris.txt"   // Même nom qu'avant : les favoris déjà sauvegardés sont gardés
    }
}
