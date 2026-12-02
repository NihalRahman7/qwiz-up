package com.crosemont.qwizup.presentation.home

import com.crosemont.qwizup.accèsAuxDonnées.SourceProgressionBidon
import com.crosemont.qwizup.domaine.entites.Statistiques
import com.crosemont.qwizup.domaine.service.ServiceProgression
import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.presentation.ModèleQuiz
import com.crosemont.qwizup.presentation.home.ContratAccueil.QuizEnCours

class ModèleAccueil(
    private val serviceStatistiques: ServiceStatistiques,
    // Les quiz publiés et leur code (le même catalogue que Créer)
    private val catalogue: ModèleQuiz = ModèleQuiz(),
    // Les parties gardées par le jeu (aucune par défaut)
    private val serviceProgression: ServiceProgression = ServiceProgression(SourceProgressionBidon()),
) : ContratAccueil.IModèleAccueil {

    override suspend fun obtenirStatistiques(): Statistiques =
        serviceStatistiques.obtenirStatistiques()

    override suspend fun obtenirQuizEnCours(): List<QuizEnCours> =
        serviceProgression.obtenirToutes()
            .mapNotNull { partie ->
                // Le titre et la catégorie viennent du catalogue ; un quiz qui n'existe plus est ignoré
                catalogue.obtenirQuizÀJouer(partie.quizId)?.let { quiz ->
                    QuizEnCours(partie.quizId, quiz.titre, quiz.catégorie, partie.indiceQuestion, partie.total)
                }
            }
            .take(NB_MAX_EN_COURS)

    // Le code tapé sur l'accueil : on cherche le quiz publié qui l'a reçu à sa publication
    override suspend fun trouverQuizParCode(code: String): Int? =
        catalogue.trouverQuizParCode(code)

    companion object {
        const val NB_MAX_EN_COURS = 3
    }
}