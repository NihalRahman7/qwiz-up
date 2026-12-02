package com.crosemont.qwizup.test_présentation.home

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnées
import com.crosemont.qwizup.accèsAuxDonnées.SourceProgressionBidon
import com.crosemont.qwizup.accèsAuxDonnées.SourceRésultatsBidon
import com.crosemont.qwizup.domaine.entites.Progression
import com.crosemont.qwizup.domaine.entites.Quiz
import com.crosemont.qwizup.domaine.entites.Statistiques
import com.crosemont.qwizup.domaine.service.ObtenirQuiz
import com.crosemont.qwizup.domaine.service.ServiceProgression
import com.crosemont.qwizup.domaine.service.ServiceStatistiques
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.AccèsQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.Difficulté
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.TypeQuestion
import com.crosemont.qwizup.presentation.ModèleQuiz
import com.crosemont.qwizup.presentation.ModèleQuiz.QuestionCréer
import com.crosemont.qwizup.presentation.ModèleQuiz.QuizCréer
import com.crosemont.qwizup.presentation.home.ContratAccueil
import com.crosemont.qwizup.presentation.home.ContratAccueil.QuizEnCours
import com.crosemont.qwizup.presentation.home.ModèleAccueil
import com.crosemont.qwizup.presentation.home.PrésentateurAccueil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Section « Continuer » de l'accueil : une carte par partie gardée dans le jeu
 * (« Enregistrer et quitter »), avec le titre, la catégorie et « 2 / 5 questions ».
 */
class AccueilQuizEnCoursTest {

    private class SourceVide : SourceDeDonnées {
        override fun obtenirQuiz(limite: Int, décalage: Int) = emptyList<Quiz>()
    }

    // Quiz créés 1 à 4 (5 questions chacun) : le catalogue y trouve le titre et la catégorie
    private fun quizCréé(id: Int, titre: String, catégorie: CatégorieQuiz) = QuizCréer(
        id, titre, "", catégorie, Difficulté.MOYEN, AccèsQuiz.TOUT_LE_MONDE,
        List(5) { QuestionCréer("Q${it + 1}", TypeQuestion.VRAI_FAUX, bonnesRéponses = setOf(0)) },
        estPublié = true
    )

    private val catalogue = ModèleQuiz(
        ObtenirQuiz(SourceVide()),
        lireQuizCréés = {
            listOf(
                quizCréé(1, "Le système solaire", CatégorieQuiz.SCIENCES),
                quizCréé(2, "Bases de Kotlin", CatégorieQuiz.INFORMATIQUE),
                quizCréé(3, "Capitales d'Europe", CatégorieQuiz.GÉOGRAPHIE),
                quizCréé(4, "La Révolution tranquille", CatégorieQuiz.HISTOIRE)
            )
        }
    )

    // Les parties sont données de la plus récente à la plus ancienne (comme ServiceProgression les garde)
    private fun quizEnCours(vararg parties: Progression) = runBlocking {
        ModèleAccueil(
            ServiceStatistiques(SourceRésultatsBidon(emptyList())),
            catalogue,
            ServiceProgression(SourceProgressionBidon(parties.toList()))
        ).obtenirQuizEnCours()
    }

    // ----- Modèle -----

    @Test
    fun `Étant donné aucune partie gardée lorsqu'on obtient les quiz en cours, on obtient une liste vide`() {
        assertTrue(quizEnCours().isEmpty())
    }

    @Test
    fun `Étant donné une partie gardée à 2 sur 5 lorsqu'on obtient les quiz en cours, on obtient sa carte avec son titre et sa catégorie`() {
        assertEquals(
            listOf(QuizEnCours(1, "Le système solaire", CatégorieQuiz.SCIENCES, répondues = 2, total = 5)),
            quizEnCours(Progression(1, indiceQuestion = 2, score = 1, total = 5))
        )
    }

    @Test
    fun `Étant donné une partie d'un quiz qui n'existe plus lorsqu'on obtient les quiz en cours, elle est ignorée`() {
        val enCours = quizEnCours(Progression(999, 2, 1, 5), Progression(2, 3, 3, 5))

        assertEquals(listOf(2), enCours.map { it.id })
    }

    @Test
    fun `Étant donné quatre parties gardées lorsqu'on obtient les quiz en cours, on obtient les trois plus récentes`() {
        val enCours = quizEnCours(
            Progression(4, 1, 1, 5), Progression(3, 2, 2, 5), Progression(2, 3, 3, 5), Progression(1, 4, 4, 5)
        )

        assertEquals(listOf(4, 3, 2), enCours.map { it.id })
    }

    // ----- Présentateur -----

    private class FausseVue : ContratAccueil.IVueAccueil {
        var quizEnCoursAffichés: List<QuizEnCours>? = null
        override fun ouvrirQuiz(quizId: Int) {}
        override fun ouvrirProfil() {}
        override fun afficherStatistiques(serie: Int, nbQuizCompletes: Int, tauxRéussite: Int) {}
        override fun afficherQuizEnCours(quiz: List<QuizEnCours>) { quizEnCoursAffichés = quiz }
        override fun activerJouerCode(actif: Boolean) {}
        override fun afficherCodeInvalide() {}
        override fun effacerErreurCode() {}
        override fun afficherErreur() {}
    }

    private class FauxModèle(private val enCours: List<QuizEnCours>) : ContratAccueil.IModèleAccueil {
        override suspend fun obtenirStatistiques() = Statistiques(0, 0, 0)
        override suspend fun obtenirQuizEnCours() = enCours
        override suspend fun trouverQuizParCode(code: String): Int? = null
    }

    private fun attacher(enCours: List<QuizEnCours>): FausseVue {
        val vue = FausseVue()
        PrésentateurAccueil(FauxModèle(enCours), Dispatchers.Unconfined, Dispatchers.Unconfined)
            .attacherVue(vue)
        return vue
    }

    @Test
    fun `Étant donné une partie gardée lorsqu'on ouvre l'accueil, la vue affiche sa carte`() {
        val partie = QuizEnCours(2, "Bases de Kotlin", CatégorieQuiz.INFORMATIQUE, 3, 6)

        assertEquals(listOf(partie), attacher(listOf(partie)).quizEnCoursAffichés)
    }

    @Test
    fun `Étant donné aucune partie gardée lorsqu'on ouvre l'accueil, la vue reçoit une liste vide`() {
        assertEquals(emptyList<QuizEnCours>(), attacher(emptyList()).quizEnCoursAffichés)
    }
}