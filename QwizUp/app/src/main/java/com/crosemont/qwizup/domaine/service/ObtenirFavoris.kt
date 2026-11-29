package com.crosemont.qwizup.domaine.service

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnéesLocale
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException

/** Cas d'utilisation : obtenir les titres des quiz favoris de l'utilisateur. */
class ObtenirFavoris(private val source: SourceDeDonnéesLocale) {

    fun exécuter(): Set<String> =
        try {
            source.lireFavoris()
        } catch (e: SourceDeDonnéesException) {
            throw ServiceException("Impossible de lire les favoris", e)
        }
}
