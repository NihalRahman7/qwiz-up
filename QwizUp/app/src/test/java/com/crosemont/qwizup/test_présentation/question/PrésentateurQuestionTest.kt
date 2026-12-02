package com.crosemont.qwizup.test_présentation.question

import com.crosemont.qwizup.domaine.entites.Progression
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.AccèsQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.Difficulté
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.TypeQuestion
import com.crosemont.qwizup.presentation.ModèleQuiz.QuestionCréer
import com.crosemont.qwizup.presentation.ModèleQuiz.QuizCréer
import com.crosemont.qwizup.presentation.question.ContratQuestion
import com.crosemont.qwizup.presentation.question.ContratQuestion.NiveauRésultat
import com.crosemont.qwizup.presentation.question.PrésentateurQuestion
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Quitter une partie en cours, la garder pour plus tard et la reprendre. */
class PrésentateurQuestionTest {

    // Quiz 7 : 4 questions vrai ou faux, la bonne réponse est toujours « vrai » (0)
    private class FauxModèle(var progression: Progression? = null) : ContratQuestion.IModèleQuestion {
        override suspend fun obtenirQuizAJouer(quizId: Int) = QuizCréer(
            7, "Quiz test", "", CatégorieQuiz.SCIENCES, Difficulté.FACILE, AccèsQuiz.TOUT_LE_MONDE,
            List(4) { QuestionCréer("Question ${it + 1}", TypeQuestion.VRAI_FAUX, bonnesRéponses = setOf(0)) },
            estPublié = true
        )
        override suspend fun enregistrerPartie(quizId: Int, score: Int, total: Int) {}
        override suspend fun obtenirProgression(quizId: Int) = progression
        override suspend fun enregistrerProgression(progression: Progression) { this.progression = progression }
        override suspend fun effacerProgression(quizId: Int) { progression = null }
    }

    private class FausseVue : ContratQuestion.IVueQuestion {
        var numéroAffiché = 0
        var confirmation: Boolean? = null   // null : aucune confirmation demandée
        var fermée = false

        override fun afficherQuestion(
            titreQuiz: String, numero: Int, total: Int, énoncé: String,
            type: TypeQuestion, réponses: List<String>, plusieursRéponses: Boolean
        ) { numéroAffiché = numero }
        override fun demanderConfirmationQuitter(peutEnregistrer: Boolean) { confirmation = peutEnregistrer }
        override fun fermer() { fermée = true }

        // Le reste de la vue ne sert pas dans ces tests
        override fun afficherProgression(pourcentage: Int) {}
        override fun afficherSélection(indices: Set<Int>) {}
        override fun activerValider(actif: Boolean) {}
        override fun afficherCorrection(choisies: Set<Int>, bonnes: Set<Int>, estBonne: Boolean) {}
        override fun activerSuivant(estDerniere: Boolean) {}
        override fun afficherRésultat(titreQuiz: String, score: Int, total: Int, niveau: NiveauRésultat) {}
        override fun afficherErreur() {}
    }

    private lateinit var modèle: FauxModèle
    private lateinit var vue: FausseVue
    private lateinit var présentateur: PrésentateurQuestion

    @Before
    fun préparer() {
        modèle = FauxModèle()
        vue = FausseVue()
        présentateur = PrésentateurQuestion(modèle, Dispatchers.Unconfined, Dispatchers.Unconfined)
        présentateur.attacherVue(vue)
    }

    // Répond « vrai » (la bonne réponse) aux n premières questions
    private fun répondreBien(n: Int) {
        repeat(n) { i ->
            présentateur.surRéponseChoisie(0)
            if (i < n - 1) présentateur.surSuivantClique()
        }
    }

    @Test
    fun `Étant donné aucune réponse lorsqu'on quitte, on obtient l'écran fermé sans confirmation`() {
        présentateur.surDémarrer(7)

        présentateur.surQuitterClique()

        assertTrue(vue.fermée)
        assertNull(vue.confirmation)
    }

    @Test
    fun `Étant donné une seule réponse lorsqu'on quitte, on obtient une confirmation qui permet d'enregistrer`() {
        présentateur.surDémarrer(7)
        répondreBien(1)

        présentateur.surQuitterClique()

        assertEquals(true, vue.confirmation)
    }

    @Test
    fun `Étant donné deux réponses lorsqu'on quitte, on obtient une confirmation qui permet d'enregistrer`() {
        présentateur.surDémarrer(7)
        répondreBien(2)

        présentateur.surQuitterClique()

        assertEquals(true, vue.confirmation)
    }

    @Test
    fun `Étant donné deux bonnes réponses lorsqu'on enregistre et quitte, on obtient la partie gardée à la question 3`() {
        présentateur.surDémarrer(7)
        répondreBien(2)

        présentateur.surQuitterEtEnregistrer()

        assertEquals(Progression(quizId = 7, indiceQuestion = 2, score = 2, total = 4), modèle.progression)
        assertTrue(vue.fermée)
    }

    @Test
    fun `Étant donné une partie gardée à la question 3 lorsqu'on rouvre le quiz, on obtient la question 3`() {
        modèle.progression = Progression(7, indiceQuestion = 2, score = 1, total = 4)

        présentateur.surDémarrer(7)

        assertEquals(3, vue.numéroAffiché)
    }

    @Test
    fun `Étant donné une partie reprise lorsqu'on termine le quiz, on obtient la partie effacée`() {
        modèle.progression = Progression(7, indiceQuestion = 2, score = 1, total = 4)
        présentateur.surDémarrer(7)
        répondreBien(2)

        présentateur.surSuivantClique()   // « Voir mon résultat »

        assertNull(modèle.progression)
    }

    @Test
    fun `Étant donné une bonne réponse lorsqu'on enregistre et quitte, on obtient la partie gardée à la question 2`() {
        présentateur.surDémarrer(7)
        répondreBien(1)

        présentateur.surQuitterEtEnregistrer()

        assertEquals(Progression(quizId = 7, indiceQuestion = 1, score = 1, total = 4), modèle.progression)
    }
}