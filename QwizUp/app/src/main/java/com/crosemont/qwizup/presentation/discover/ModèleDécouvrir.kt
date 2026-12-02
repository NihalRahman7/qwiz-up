package com.crosemont.qwizup.presentation.discover

import com.crosemont.qwizup.domaine.service.BasculerFavori
import com.crosemont.qwizup.domaine.service.ObtenirFavoris
import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.ModèleQuiz
import com.crosemont.qwizup.presentation.ModèleQuiz.CarteDiscover
import com.crosemont.qwizup.presentation.discover.ContratDécouvrir.MeilleurScore
import com.crosemont.qwizup.accèsAuxDonnées.SourceRésultatsBidon

/**
 * Modèle de l'écran Découvrir.
 * Les quiz viennent du catalogue (ModèleQuiz), les favoris de ObtenirFavoris et BasculerFavori
 * et les meilleurs scores de ServiceStatistiques (les parties jouées dans l'écran de jeu).
 */
class ModèleDécouvrir(
    private val obtenirFavoris: ObtenirFavoris,
    private val basculerFavori: BasculerFavori,
    private val catalogue: ModèleQuiz = ModèleQuiz(),
    private val serviceStatistiques: ServiceStatistiques = ServiceStatistiques(SourceRésultatsBidon(emptyList())),
) : ContratDécouvrir.IModèleDécouvrir {

    override suspend fun obtenirQuiz(catégorie: CatégorieQuiz?, recherche: String): List<CarteDiscover> {
        // Les quiz viennent du service, chargés une seule fois
        catalogue.chargerSiNécessaire()
        val favoris = obtenirFavoris.exécuter()
        return catalogue.obtenirQuizDiscover(catégorie, recherche)
            .map { it.copy(estFavori = it.titre in favoris) }
    }

    override suspend fun obtenirMeilleursScores(): Map<Int, MeilleurScore> =
        serviceStatistiques.obtenirMeilleursScores()
            .mapValues { (_, partie) -> MeilleurScore(partie.score, partie.total) }

    override suspend fun basculerFavori(titre: String) {
        basculerFavori.exécuter(titre)
    }

    override suspend fun estJouable(quizId: Int): Boolean =
        catalogue.obtenirQuizÀJouer(quizId)?.questions?.isNotEmpty() == true

    override suspend fun obtenirQuizCréé(quizId: Int): ModèleQuiz.QuizCréer? =
        catalogue.obtenirQuizCréer(quizId)
}
