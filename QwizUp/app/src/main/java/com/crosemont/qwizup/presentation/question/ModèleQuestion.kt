package com.crosemont.qwizup.presentation.question

import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.presentation.ModèleQuiz
import com.crosemont.qwizup.domaine.entites.Progression
import com.crosemont.qwizup.domaine.service.ServiceProgression


/**
 * Modèle de l'écran de jeu.
 * Les quiz viennent de ModeleQuiz et les résultats sont enregistrés par ServiceStatistiques.
 */
class ModèleQuestion(
    private val serviceStatistiques: ServiceStatistiques,
    private val catalogue: ModèleQuiz = ModèleQuiz(),
    private val serviceProgression: ServiceProgression,
) : ContratQuestion.IModèleQuestion {

    override suspend fun obtenirQuizAJouer(quizId: Int): ModèleQuiz.QuizCréer? =
        catalogue.obtenirQuizÀJouer(quizId)

    override suspend fun enregistrerPartie(quizId: Int, score: Int, total: Int) {
        serviceStatistiques.enregistrerPartie(quizId, score, total)
    }

    override suspend fun obtenirProgression(quizId: Int): Progression? = serviceProgression.obtenir(quizId)

    override suspend fun enregistrerProgression(progression: Progression) {
        serviceProgression.enregistrer(progression)
    }

    override suspend fun effacerProgression(quizId: Int) {
        serviceProgression.effacer(quizId)
    }
}