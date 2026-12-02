package com.crosemont.qwizup.presentation.home

import com.crosemont.qwizup.accèsAuxDonnées.SourceProgressionLocale
import com.crosemont.qwizup.accèsAuxDonnées.SourceRésultatsLocale
import com.crosemont.qwizup.domaine.service.ServiceProgression
import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.presentation.CatalogueCommun
import java.io.File

/**
 * Assemble les morceaux de l'accueil : sources → services → modèle → présentateur.
 * Chaque morceau reçoit le suivant de l'extérieur (injection de dépendance).
 */
object FabriqueAccueil {

    fun créerPrésentateur(dossierDeLApp: File): ContratAccueil.IPrésentateurAccueil {
        val source = SourceRésultatsLocale(File(dossierDeLApp, SourceRésultatsLocale.NOM_FICHIER))
        val service = ServiceStatistiques(source)
        // Les parties gardées : même fichier que le jeu, qui les écrit quand on quitte et enregistre
        val serviceProgression = ServiceProgression(
            SourceProgressionLocale(File(dossierDeLApp, SourceProgressionLocale.NOM_FICHIER))
        )
        // Le catalogue partagé : il connaît aussi les quiz de l'API (titre et catégorie des cartes)
        val modèle = ModèleAccueil(service, CatalogueCommun.modèleQuiz, serviceProgression)
        return PrésentateurAccueil(modèle)
    }
}