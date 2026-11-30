package com.crosemont.qwizup.test_présentation.create

import com.crosemont.qwizup.presentation.ContratVuePrésentateur.AccèsQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.Difficulté
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.TypeQuestion
import com.crosemont.qwizup.presentation.ModèleQuiz.CarteCreate
import com.crosemont.qwizup.presentation.ModèleQuiz.QuizCréer
import com.crosemont.qwizup.presentation.create.ContratCréer
import com.crosemont.qwizup.presentation.create.ContratCréer.ErreurEditeur
import com.crosemont.qwizup.presentation.create.PrésentateurÉditeur
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Publication d'un quiz : la vue reçoit le titre et le code que le quiz a reçu,
 * pour afficher l'écran « Ton quiz est publié ».
 */
class PrésentateurÉditeurPublierTest {

    /** Un nouveau quiz complet dans l'éditeur : titre et une question avec sa bonne réponse remplie. */
    private fun éditeurAvecQuizComplet(modèle: FauxModèle): Pair<PrésentateurÉditeur, FausseVue> {
        val vue = FausseVue()
        val présentateur = PrésentateurÉditeur(modèle, Dispatchers.Unconfined, Dispatchers.Unconfined)
        présentateur.attacherVue(vue)
        présentateur.chargerQuiz(null)
        présentateur.surTitreModifie("Mon quiz")
        présentateur.surTexteQuestionModifie(0, "Combien font 2 + 2?")
        présentateur.surReponseModifiee(0, 0, "4")
        return présentateur to vue
    }

    @Test
    fun `Étant donné un quiz complet lorsqu'on le publie, on obtient l'écran publié avec son titre et son code`() {
        val (présentateur, vue) = éditeurAvecQuizComplet(FauxModèle(idEnregistré = 7, codeEnregistré = "K7M4Q"))
        présentateur.surPublicationCochee(true)

        présentateur.surEnregistrerClique()

        assertEquals(Publication("Mon quiz", "K7M4Q"), vue.publication)
    }

    @Test
    fun `Étant donné un quiz complet lorsqu'on le garde en brouillon, on obtient la confirmation sans écran publié`() {
        val (présentateur, vue) = éditeurAvecQuizComplet(FauxModèle(idEnregistré = 7, codeEnregistré = ""))
        présentateur.surPublicationCochee(false)

        présentateur.surEnregistrerClique()

        assertTrue(vue.sauvegardé)
        assertNull(vue.publication)
    }

    // ----- Faux objets -----

    data class Publication(val titre: String, val code: String)

    /** Enregistre toujours le quiz sous l'id donné ; quand on le redemande, il a reçu son code. */
    private class FauxModèle(private val idEnregistré: Int, private val codeEnregistré: String) : ContratCréer.IModèleCréer {
        private var dernier: QuizCréer? = null

        override suspend fun obtenirBrouillons(): List<CarteCreate> = emptyList()
        override suspend fun obtenirPubliés(): List<CarteCreate> = emptyList()
        override suspend fun sauvegarderQuiz(quiz: QuizCréer): Int {
            dernier = quiz.copy(id = idEnregistré, code = codeEnregistré)
            return idEnregistré
        }
        override suspend fun obtenirQuiz(quizId: Int): QuizCréer =
            dernier?.takeIf { it.id == quizId } ?: throw IllegalStateException("Quiz $quizId inconnu")
    }

    private class FausseVue : ContratCréer.IVueÉditeur {
        var publication: Publication? = null
        var sauvegardé = false

        override fun confirmerPublication(titre: String, code: String) { publication = Publication(titre, code) }
        override fun confirmerSauvegarde() { sauvegardé = true }

        // Le reste de la vue ne sert pas dans ces tests
        override fun afficherEnTete(nouveauQuiz: Boolean) {}
        override fun afficherInfosQuiz(titre: String, description: String) {}
        override fun afficherCategorieChoisie(catégorie: CatégorieQuiz) {}
        override fun afficherCouverture(catégorie: CatégorieQuiz) {}
        override fun afficherCategoriePerso(visible: Boolean, nom: String) {}
        override fun afficherDifficulteChoisie(difficulté: Difficulté) {}
        override fun afficherAccesChoisi(accès: AccèsQuiz) {}
        override fun viderQuestions() {}
        override fun ajouterQuestion(
            index: Int, texte: String, type: TypeQuestion,
            réponses: List<String>, bonnesRéponses: Set<Int>, réponseAttendue: String
        ) {}
        override fun afficherBonnesReponses(index: Int, bonnesRéponses: Set<Int>) {}
        override fun afficherNombreQuestions(nombre: Int) {}
        override fun afficherErreur(erreur: ErreurEditeur) {}
        override fun afficherErreurQuestion(numero: Int) {}
        override fun effacerErreurs() {}
        override fun demanderConfirmationSuppression(index: Int) {}
        override fun afficherPublication(estPublié: Boolean) {}
        override fun afficherBoutonEnregistrer(publier: Boolean, actif: Boolean, raison: ErreurEditeur?, numeroQuestion: Int) {}
        override fun demanderConfirmationQuitter(peutEnregistrer: Boolean, publier: Boolean) {}
        override fun fermer() {}
        override fun afficherErreurChargement() {}
        override fun afficherErreurSauvegarde() {}
    }
}