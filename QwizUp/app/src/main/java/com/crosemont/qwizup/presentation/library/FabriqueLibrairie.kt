package com.crosemont.qwizup.presentation.library

import com.crosemont.qwizup.domaine.service.ObtenirFavoris
import com.crosemont.qwizup.domaine.service.ObtenirQuiz
import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.presentation.ModèleQuiz
import com.crosemont.qwizup.accèsAuxDonnées.SourceBidon
import com.crosemont.qwizup.accèsAuxDonnées.fichier.SourceFichier
import com.crosemont.qwizup.accèsAuxDonnées.SourceRésultatsLocale
import java.io.File


object FabriqueLibrairie {

    fun creerPresentateur(dossierDeLApp: File): ContratLibrairie.IPrésentateurLibrary {
        val catalogue = ModèleQuiz(ObtenirQuiz(SourceBidon()))
        val obtenirFavoris = ObtenirFavoris(SourceFichier(dossierDeLApp))   // favoris gardés dans un fichier de l'appareil
        // Même fichier que le jeu : une partie finie à 100 % apparaît dans Complétés
        val serviceStatistiques = ServiceStatistiques(
            SourceRésultatsLocale(File(dossierDeLApp, SourceRésultatsLocale.NOM_FICHIER))
        )
        val modèle = ModèleLibrairie(obtenirFavoris, catalogue, serviceStatistiques)
        return PrésentateurLibrairie(modèle)
    }
}