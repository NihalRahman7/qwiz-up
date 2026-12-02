package com.crosemont.qwizup.accèsAuxDonnées

import com.crosemont.qwizup.domaine.entites.Quiz

interface SourceDeDonnées {
    fun obtenirQuiz(
        limite: Int = 10,
        décalage: Int = 0
    ): List<Quiz> // Decalage indique combien de quiz sauter au début de la liste

    /**
     * Les quiz d'une seule catégorie (ex. : « Linux »).
     * Par défaut, on garde seulement les quiz de cette catégorie parmi ceux obtenus ;
     * une source qui sait filtrer elle-même, comme l'API, remplace cette fonction.
     */
    fun obtenirQuizDeCatégorie(
        catégorie: String,
        limite: Int = 10,
        décalage: Int = 0
    ): List<Quiz> =
        obtenirQuiz(limite, décalage).filter { it.catégorie.equals(catégorie, ignoreCase = true) }
}