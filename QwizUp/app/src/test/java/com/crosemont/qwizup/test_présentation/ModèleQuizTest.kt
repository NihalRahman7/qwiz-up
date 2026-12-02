package com.crosemont.qwizup.test_présentation

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnées
import com.crosemont.qwizup.domaine.entites.Question
import com.crosemont.qwizup.domaine.entites.Quiz
import com.crosemont.qwizup.domaine.entites.Réponse
import com.crosemont.qwizup.domaine.entites.TypeDeQuestion
import com.crosemont.qwizup.domaine.service.ObtenirQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.AccèsQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.Difficulté
import com.crosemont.qwizup.presentation.ModèleQuiz.QuestionCréer
import com.crosemont.qwizup.presentation.ModèleQuiz.QuizCréer
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.TypeQuestion
import com.crosemont.qwizup.presentation.ModèleQuiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModèleQuizTest {
    private class SourceFixe(private val quiz: List<Quiz>) : SourceDeDonnées {
        override fun obtenirQuiz(limite: Int, décalage: Int) = quiz
    }

    private fun modèleChargé(vararg quiz: Quiz) =
        ModèleQuiz(ObtenirQuiz(SourceFixe(quiz.toList())), lireQuizCréés = { emptyList() }).apply { chargerQuizDiscover() }

    @Test
    fun `Étant donné des quiz de l'API avec des catégories en anglais lorsqu'on les charge, on obtient les bonnes catégories de l'app`() {
        val modèle = modèleChargé(
            Quiz("World History Essentials", "History", 1),
            Quiz("Python Data Structures", "Programming", 1),
            Quiz("World Capitals", "Geography", 1),
            Quiz("Mystère", "Trivia", 1)
        )

        assertEquals(
            listOf(CatégorieQuiz.HISTOIRE, CatégorieQuiz.INFORMATIQUE, CatégorieQuiz.GÉOGRAPHIE, CatégorieQuiz.AUTRE),
            modèle.obtenirQuizDiscover(null, "").map { it.catégorie }
        )
    }

    @Test
    fun `Étant donné un quiz de l'API avec des questions lorsqu'on demande le quiz à jouer, on obtient ses questions jouables`() {
        val quizApi = Quiz(
            "Docker", "DevOps", 3,
            questions = listOf(
                Question("Qu'est-ce qu'un volume?", TypeDeQuestion.CHOIX_MULTIPLE,
                    listOf(Réponse("Un stockage", true), Réponse("Une image", false))),
                Question("Docker est gratuit.", TypeDeQuestion.VRAI_FAUX,
                    listOf(Réponse("False", false), Réponse("True", true))),
                Question("Expliquez Docker.", TypeDeQuestion.RÉPONSE_ÉCRITE, emptyList())
            )
        )
        val modèle = modèleChargé(quizApi)
        val idCarte = modèle.obtenirQuizDiscover(null, "").single().id

        val àJouer = modèle.obtenirQuizÀJouer(idCarte)!!
        val choix = àJouer.questions[0]

        assertEquals(listOf(TypeQuestion.CHOIX_MULTIPLE, TypeQuestion.VRAI_FAUX), àJouer.questions.map { it.type })
        assertEquals(listOf("Un stockage"), choix.bonnesRéponses.map { choix.réponses[it] })
        assertEquals(setOf(0), àJouer.questions[1].bonnesRéponses)   // 0 = vrai
    }

    @Test
    fun `Étant donné un quiz de l'API sans question jouable lorsqu'on demande le quiz à jouer, on obtient null`() {
        val modèle = modèleChargé(Quiz("Sans question jouable", "DevOps", 1))
        val idCarte = modèle.obtenirQuizDiscover(null, "").single().id

        assertNull(modèle.obtenirQuizÀJouer(idCarte))
    }

    @Test
    fun `Étant donné un catalogue pas encore chargé lorsqu'on demande un quiz de l'API à jouer, il est chargé puis retourné`() {
        val quizApi = Quiz(
            "Docker", "DevOps", 1,
            questions = listOf(
                Question("Qu'est-ce qu'un volume?", TypeDeQuestion.CHOIX_MULTIPLE,
                    listOf(Réponse("Un stockage", true), Réponse("Une image", false)))
            )
        )
        val modèle = modèleChargé(quizApi)
        val àJouer = modèle.obtenirQuizÀJouer(1000)!!
        assertEquals("Docker", àJouer.titre)
    }

    @Test
    fun `Étant donné un quiz de test de l'accueil lorsqu'on demande le quiz 101 à jouer, on obtient La Révolution tranquille`() {
        val modèle = ModèleQuiz(ObtenirQuiz(SourceFixe(emptyList())))

        val àJouer = modèle.obtenirQuizÀJouer(101)

        assertEquals("La Révolution tranquille", àJouer?.titre)
    }

    // ----- Les quiz créés dans Découvrir -----

    private fun quizCréé(id: Int, titre: String, accès: AccèsQuiz, estPublié: Boolean) = QuizCréer(
        id, titre, "", CatégorieQuiz.HISTOIRE, Difficulté.MOYEN, accès,
        listOf(QuestionCréer("Vrai?", TypeQuestion.VRAI_FAUX, bonnesRéponses = setOf(0))),
        estPublié
    )

    private fun titresDécouvrir(vararg créés: QuizCréer): List<String> =
        ModèleQuiz(ObtenirQuiz(SourceFixe(listOf(Quiz("Docker", "DevOps", 1)))), lireQuizCréés = { créés.toList() })
            .apply { chargerQuizDiscover() }
            .obtenirQuizDiscover(null, "")
            .map { it.titre }

    @Test
    fun `Étant donné un quiz créé publié en public lorsqu'on demande les quiz de Découvrir, on obtient ce quiz avant ceux de l'API`() {
        val titres = titresDécouvrir(quizCréé(7, "Mon quiz public", AccèsQuiz.TOUT_LE_MONDE, estPublié = true))

        assertEquals(listOf("Mon quiz public", "Docker"), titres)
    }

    @Test
    fun `Étant donné un quiz créé publié en privé lorsqu'on demande les quiz de Découvrir, il n'y est pas`() {
        val titres = titresDécouvrir(quizCréé(7, "Mon quiz privé", AccèsQuiz.AVEC_CODE, estPublié = true))

        assertEquals(listOf("Docker"), titres)
    }

    @Test
    fun `Étant donné un brouillon public lorsqu'on demande les quiz de Découvrir, il n'y est pas`() {
        val titres = titresDécouvrir(quizCréé(7, "Mon brouillon", AccèsQuiz.TOUT_LE_MONDE, estPublié = false))

        assertEquals(listOf("Docker"), titres)
    }

    // ----- La difficulté des quiz de l'API -----

    @Test
    fun `Étant donné des quiz de l'API EASY, MEDIUM, HARD et EXTREME lorsqu'on les charge, on obtient Facile, Moyen, Difficile et Difficile`() {
        val modèle = modèleChargé(
            Quiz("Facile", "Linux", 1, difficulté = "EASY"),
            Quiz("Moyen", "Linux", 1, difficulté = "MEDIUM"),
            Quiz("Difficile", "Linux", 1, difficulté = "HARD"),
            Quiz("Extrême", "Linux", 1, difficulté = "EXTREME")
        )

        assertEquals(
            listOf(Difficulté.FACILE, Difficulté.MOYEN, Difficulté.DIFFICILE, Difficulté.DIFFICILE),
            modèle.obtenirQuizDiscover(null, "").map { it.difficulté }
        )
    }

    @Test
    fun `Étant donné un quiz de l'API sans difficulté lorsqu'on le charge, on obtient aucune difficulté`() {
        val modèle = modèleChargé(Quiz("Sans difficulté", "Linux", 1))

        assertNull(modèle.obtenirQuizDiscover(null, "").single().difficulté)
    }
}