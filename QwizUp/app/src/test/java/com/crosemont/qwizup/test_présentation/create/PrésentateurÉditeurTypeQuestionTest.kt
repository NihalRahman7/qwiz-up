package com.crosemont.qwizup.test_présentation.create

import com.crosemont.qwizup.presentation.ContratVuePrésentateur.AccèsQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.Difficulté
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.TypeQuestion
import com.crosemont.qwizup.presentation.ModèleQuiz.CarteCreate
import com.crosemont.qwizup.presentation.ModèleQuiz.QuestionCréer
import com.crosemont.qwizup.presentation.ModèleQuiz.QuizCréer
import com.crosemont.qwizup.presentation.create.ContratCréer
import com.crosemont.qwizup.presentation.create.ContratCréer.ErreurEditeur
import com.crosemont.qwizup.presentation.create.PrésentateurÉditeur
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Changer le type d'une question (Choix multiple, Vrai ou faux, Réponse écrite)
 * ne doit pas effacer la bonne réponse qu'on avait choisie avant.
 * Et afficher l'étape « Publier » ne doit pas changer le quiz.
 */
class PrésentateurÉditeurTypeQuestionTest {

    // Bonne réponse : B (Jupiter)
    private val questionPlanète = QuestionCréer(
        "Quelle est la plus grande planète?", TypeQuestion.CHOIX_MULTIPLE,
        listOf("Mars", "Jupiter", "Saturne", "Neptune"), setOf(1)
    )

    // Bonne réponse : C (8)
    private val questionNombre = QuestionCréer(
        "Combien de planètes?", TypeQuestion.CHOIX_MULTIPLE,
        listOf("7", "9", "8", "10"), setOf(2)
    )

    private val brouillon = QuizCréer(
        1, "Le système solaire", "", CatégorieQuiz.SCIENCES, Difficulté.MOYEN, AccèsQuiz.AVEC_CODE,
        listOf(questionPlanète, questionNombre), estPublié = false
    )

    /** Ouvre le quiz donné dans l'éditeur, comme quand on clique « Continuer ». */
    private fun ouvrir(quiz: QuizCréer): Pair<PrésentateurÉditeur, FausseVue> {
        val vue = FausseVue()
        val présentateur = PrésentateurÉditeur(FauxModèle(quiz), Dispatchers.Unconfined, Dispatchers.Unconfined)
        présentateur.attacherVue(vue)
        présentateur.chargerQuiz(quiz.id)
        return présentateur to vue
    }

    // ----- Changer le type de question -----

    @Test
    fun `Étant donné une question à choix multiple lorsqu'on passe à Vrai ou faux puis qu'on revient, la bonne réponse est encore la même`() {
        val (présentateur, vue) = ouvrir(brouillon)

        présentateur.surTypeQuestionClique(0, TypeQuestion.VRAI_FAUX)
        présentateur.surTypeQuestionClique(0, TypeQuestion.CHOIX_MULTIPLE)

        assertEquals(setOf(1), vue.bonnesRéponses[0])   // encore Jupiter, pas Mars
    }

    @Test
    fun `Étant donné une question à choix multiple lorsqu'on passe à Réponse écrite puis qu'on revient, la bonne réponse est encore la même`() {
        val (présentateur, vue) = ouvrir(brouillon)

        présentateur.surTypeQuestionClique(0, TypeQuestion.REPONSE_ECRITE)
        présentateur.surTypeQuestionClique(0, TypeQuestion.CHOIX_MULTIPLE)

        assertEquals(setOf(1), vue.bonnesRéponses[0])
    }

    @Test
    fun `Étant donné un Vrai ou faux choisi à Faux lorsqu'on passe à choix multiple puis qu'on revient, Faux est encore choisi`() {
        val (présentateur, vue) = ouvrir(brouillon)
        présentateur.surTypeQuestionClique(0, TypeQuestion.VRAI_FAUX)
        présentateur.surBonneReponseCliquee(0, 1)   // Faux

        présentateur.surTypeQuestionClique(0, TypeQuestion.CHOIX_MULTIPLE)
        présentateur.surTypeQuestionClique(0, TypeQuestion.VRAI_FAUX)

        assertEquals(setOf(1), vue.bonnesRéponses[0])
    }

    @Test
    fun `Étant donné une question supprimée avant, lorsqu'on change le type de la suivante puis qu'on revient, elle garde sa bonne réponse`() {
        val (présentateur, vue) = ouvrir(brouillon)
        présentateur.surTypeQuestionClique(1, TypeQuestion.VRAI_FAUX)   // question 2 : 8 planètes

        présentateur.surSuppressionConfirmee(0)                          // la question 2 devient la question 1
        présentateur.surTypeQuestionClique(0, TypeQuestion.CHOIX_MULTIPLE)

        assertEquals(setOf(2), vue.bonnesRéponses[0])   // encore « 8 »
    }

    // ----- Étape « Publier » -----

    @Test
    fun `Étant donné un brouillon pas modifié lorsqu'on affiche l'étape Publier puis qu'on quitte, l'éditeur se ferme sans dialogue`() {
        val (présentateur, vue) = ouvrir(brouillon)

        présentateur.surÉtapePublierAffichée()
        présentateur.surFermerClique()

        assertTrue(vue.fermé)
        assertFalse(vue.dialogueAffiché)
    }

    @Test
    fun `Étant donné une question incomplète lorsqu'on affiche l'étape Publier, le bouton Publier est gris et dit quelle question manque`() {
        val incomplet = brouillon.copy(questions = listOf(questionPlanète, questionNombre.copy(texte = "")))
        val (présentateur, vue) = ouvrir(incomplet)

        présentateur.surÉtapePublierAffichée()

        assertEquals(Bouton(publier = true, actif = false, raison = ErreurEditeur.QUESTION_INCOMPLETE, numeroQuestion = 2), vue.bouton)
    }

    @Test
    fun `Étant donné un brouillon modifié avec une question incomplète, après l'étape Publier, quitter offre encore de garder le brouillon`() {
        val incomplet = brouillon.copy(questions = listOf(questionPlanète, questionNombre.copy(texte = "")))
        val (présentateur, vue) = ouvrir(incomplet)
        présentateur.surTitreModifie("Le système solaire 2")

        présentateur.surÉtapePublierAffichée()
        présentateur.surFermerClique()

        assertEquals(Dialogue(peutEnregistrer = true, publier = false), vue.dialogue)
    }

    // ----- Faux objets -----

    data class Bouton(val publier: Boolean, val actif: Boolean, val raison: ErreurEditeur?, val numeroQuestion: Int)
    data class Dialogue(val peutEnregistrer: Boolean, val publier: Boolean)

    private class FauxModèle(private val quiz: QuizCréer) : ContratCréer.IModèleCréer {
        override suspend fun obtenirBrouillons(): List<CarteCreate> = emptyList()
        override suspend fun obtenirPubliés(): List<CarteCreate> = emptyList()
        override suspend fun obtenirQuiz(quizId: Int): QuizCréer = quiz
        override suspend fun sauvegarderQuiz(quiz: QuizCréer): Int = quiz.id
    }

    private class FausseVue : ContratCréer.IVueÉditeur {
        // Les bonnes réponses de chaque question, telles que la vue les a reçues la dernière fois
        val bonnesRéponses = mutableMapOf<Int, Set<Int>>()
        var bouton: Bouton? = null
        var dialogue: Dialogue? = null
        val dialogueAffiché get() = dialogue != null
        var fermé = false

        override fun viderQuestions() { bonnesRéponses.clear() }
        override fun ajouterQuestion(
            index: Int, texte: String, type: TypeQuestion,
            réponses: List<String>, bonnesRéponses: Set<Int>, réponseAttendue: String
        ) { this.bonnesRéponses[index] = bonnesRéponses }
        override fun afficherBonnesReponses(index: Int, bonnesRéponses: Set<Int>) { this.bonnesRéponses[index] = bonnesRéponses }
        override fun afficherBoutonEnregistrer(publier: Boolean, actif: Boolean, raison: ErreurEditeur?, numeroQuestion: Int) {
            bouton = Bouton(publier, actif, raison, numeroQuestion)
        }
        override fun demanderConfirmationQuitter(peutEnregistrer: Boolean, publier: Boolean) {
            dialogue = Dialogue(peutEnregistrer, publier)
        }
        override fun fermer() { fermé = true }

        // Le reste de la vue ne sert pas dans ces tests
        override fun afficherEnTete(nouveauQuiz: Boolean) {}
        override fun afficherInfosQuiz(titre: String, description: String) {}
        override fun afficherCategorieChoisie(catégorie: CatégorieQuiz) {}
        override fun afficherCouverture(catégorie: CatégorieQuiz) {}
        override fun afficherCategoriePerso(visible: Boolean, nom: String) {}
        override fun afficherDifficulteChoisie(difficulté: Difficulté) {}
        override fun afficherAccesChoisi(accès: AccèsQuiz) {}
        override fun afficherNombreQuestions(nombre: Int) {}
        override fun afficherErreur(erreur: ErreurEditeur) {}
        override fun afficherErreurQuestion(numero: Int) {}
        override fun effacerErreurs() {}
        override fun confirmerSauvegarde() {}
        override fun confirmerPublication(titre: String, code: String) {}
        override fun demanderConfirmationSuppression(index: Int) {}
        override fun afficherPublication(estPublié: Boolean) {}
        override fun afficherErreurChargement() {}
        override fun afficherErreurSauvegarde() {}
    }
}
