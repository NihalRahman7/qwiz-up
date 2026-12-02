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
        ModèleQuiz(ObtenirQuiz(SourceFixe(quiz.toList()))).apply { chargerQuizDiscover() }

    /** Un quiz créé dans l'app, avec une question, publié ou non, public ou privé. */
    private fun quizCréé(id: Int, titre: String, publié: Boolean, accès: AccèsQuiz) = ModèleQuiz.QuizCréer(
        id, titre, "", CatégorieQuiz.SCIENCES, Difficulté.MOYEN, accès,
        listOf(ModèleQuiz.QuestionCréer("2 + 2?", TypeQuestion.CHOIX_MULTIPLE, listOf("3", "4", "5", "6"), setOf(1))),
        estPublié = publié
    )

    @Test
    fun `Étant donné des quiz créés lorsqu'on ouvre Découvrir, on obtient seulement ceux publiés en Public`() {
        val créés = listOf(
            quizCréé(1, "Quiz public", publié = true, accès = AccèsQuiz.TOUT_LE_MONDE),
            quizCréé(2, "Quiz privé", publié = true, accès = AccèsQuiz.AVEC_CODE),
            quizCréé(3, "Brouillon public", publié = false, accès = AccèsQuiz.TOUT_LE_MONDE)
        )
        val modèle = ModèleQuiz(ObtenirQuiz(SourceFixe(emptyList())), lireQuizCréés = { créés })
            .apply { chargerQuizDiscover() }

        assertEquals(listOf("Quiz public"), modèle.obtenirQuizDiscover(null, "").map { it.titre })
    }

    @Test
    fun `Étant donné un quiz créé public et un quiz de l'API lorsqu'on cherche son titre, on trouve le quiz créé`() {
        val créés = listOf(quizCréé(1, "Les planètes", publié = true, accès = AccèsQuiz.TOUT_LE_MONDE))
        val modèle = ModèleQuiz(ObtenirQuiz(SourceFixe(listOf(Quiz("Docker", "DevOps", 1)))), lireQuizCréés = { créés })
            .apply { chargerQuizDiscover() }

        assertEquals(listOf("Les planètes", "Docker"), modèle.obtenirQuizDiscover(null, "").map { it.titre })
        assertEquals(listOf("Les planètes"), modèle.obtenirQuizDiscover(null, "planete").map { it.titre })
    }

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
}