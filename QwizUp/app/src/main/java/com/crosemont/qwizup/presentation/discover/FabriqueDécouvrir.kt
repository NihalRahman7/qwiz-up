package com.crosemont.qwizup.presentation.discover

import com.crosemont.qwizup.domaine.service.ServiceFavoris
import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.accèsAuxDonnées.SourceFavorisLocale
import com.crosemont.qwizup.accèsAuxDonnées.SourceRésultatsLocale
import com.crosemont.qwizup.presentation.CatalogueCommun
import java.io.File

/**
 * Assemble les morceaux de l'écran Découvrir : sources → services → modèle → présentateur.
 * Chaque morceau reçoit le suivant de l'extérieur (injection de dépendance).
 */
object FabriqueDécouvrir {
    fun créerPrésentateur(dossierDeLApp: File): ContratDécouvrir.IPrésentateurDécouvrir =
        PrésentateurDécouvrir(créerModèle(dossierDeLApp))

    // Le modèle de Découvrir : aussi utilisé par l'écran Détail du quiz
    fun créerModèle(dossierDeLApp: File): ContratDécouvrir.IModèleDécouvrir {
        // Quiz : le catalogue partagé par tous les écrans (il passe par l'API)
        val catalogue = CatalogueCommun.modèleQuiz

        // Favoris
        val source = SourceFavorisLocale(File(dossierDeLApp, "favoris.txt"))
        val service = ServiceFavoris(source)

        // Meilleurs scores : le même fichier que l'écran de jeu, qui y écrit les parties terminées
        val sourceResultats = SourceRésultatsLocale(File(dossierDeLApp, SourceRésultatsLocale.NOM_FICHIER))
        val serviceStatistiques = ServiceStatistiques(sourceResultats)

        return ModèleDécouvrir(service, catalogue, serviceStatistiques)
    }
}