package com.crosemont.qwizup.domaine.service

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnéesLocale
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException

/** Cas d'utilisation : ajouter un quiz aux favoris s'il n'y est pas, sinon le retirer. */
class BasculerFavori(private val source: SourceDeDonnéesLocale) {

    fun exécuter(titre: String) {
        if (titre.isBlank()) throw ServiceException("Le titre du quiz est vide")

        try {
            val favoris = source.lireFavoris()
            val nouveauxFavoris = if (titre in favoris) favoris - titre else favoris + titre
            source.écrireFavoris(nouveauxFavoris)
        } catch (e: SourceDeDonnéesException) {
            throw ServiceException("Impossible de sauvegarder les favoris", e)
        }
    }
}
