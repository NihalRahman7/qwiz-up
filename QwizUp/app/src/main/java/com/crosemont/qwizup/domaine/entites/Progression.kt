package com.crosemont.qwizup.domaine.entites

/** Une partie pas finie, sauvegardée quand on quitte : on reprendra à la question indiceQuestion. */
data class Progression(
    val quizId: Int,
    val indiceQuestion: Int,   // nombre de questions déjà répondues (0 = la première)
    val score: Int,            // bonnes réponses jusqu'ici
    val total: Int             // nombre de questions du quiz
)