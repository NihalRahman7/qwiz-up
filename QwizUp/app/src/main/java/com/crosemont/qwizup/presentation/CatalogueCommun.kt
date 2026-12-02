package com.crosemont.qwizup.presentation

import com.crosemont.qwizup.BuildConfig
import com.crosemont.qwizup.accèsAuxDonnées.SourceQuizCréésBidon
import com.crosemont.qwizup.accèsAuxDonnées.http.SourceHttp
import com.crosemont.qwizup.domaine.service.ObtenirQuiz

/**
 * Un seul ModèleQuiz partagé par tous les écrans : les quiz chargés par Découvrir
 * ou la Librairie sont aussi ceux que l'écran de jeu peut ouvrir.
 * C'est le seul endroit où l'on choisit la source des quiz.
 */
object CatalogueCommun {
    val modèleQuiz: ModèleQuiz by lazy {
        ModèleQuiz(
            ObtenirQuiz(SourceHttp(cléApi = BuildConfig.QUIZ_API_KEY)),
            // Les quiz créés publiés en Public apparaissent aussi dans Découvrir
            lireQuizCréés = { SourceQuizCréésBidon.lireMaintenant() }
        )
    }
}