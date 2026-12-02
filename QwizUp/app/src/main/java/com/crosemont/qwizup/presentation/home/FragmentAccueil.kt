package com.crosemont.qwizup.presentation.home

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.crosemont.qwizup.R
import com.crosemont.qwizup.presentation.home.ContratAccueil.IPrésentateurAccueil
import com.crosemont.qwizup.presentation.home.ContratAccueil.IVueAccueil
import com.crosemont.qwizup.presentation.home.ContratAccueil.QuizEnCours
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class FragmentAccueil : Fragment(R.layout.fragment_home), IVueAccueil {

    // Le présentateur qui gère la logique de cet écran (créé dans onViewCreated, quand le contexte existe)
    private lateinit var présentateur: IPrésentateurAccueil

    // Les textes des statistiques
    private lateinit var texteSérie: TextView
    private lateinit var texteSériePastille: TextView
    private lateinit var texteComplètes: TextView
    private lateinit var texteRéussite: TextView

    // Le champ du code, son bouton Jouer et la ligne d'aide (ou d'erreur)
    private lateinit var champCode: EditText
    private lateinit var boutonJouerCode: MaterialButton
    private lateinit var texteAideCode: TextView

    // La section « Continuer » : son titre et la liste des parties gardées (une carte par partie)
    private lateinit var titreContinuer: View
    private lateinit var listeEnCours: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        présentateur = FabriqueAccueil.créerPrésentateur(requireContext().filesDir)

        texteSérie = view.findViewById(R.id.text_streak)
        texteSériePastille = view.findViewById(R.id.text_serie_pastille)
        texteComplètes = view.findViewById(R.id.text_completed)
        texteRéussite = view.findViewById(R.id.text_correct)
        champCode = view.findViewById(R.id.edit_code_accueil)
        boutonJouerCode = view.findViewById(R.id.button_join_code)
        texteAideCode = view.findViewById(R.id.text_aide_code)
        titreContinuer = view.findViewById(R.id.text_titre_continuer)
        listeEnCours = view.findViewById(R.id.liste_en_cours)

        // Chaque clic est transmis au présentateur.
        // « À jouer » : 3 = Capitales d'Europe ; 102 et 103 : quiz de test (QuizÀJouerBidon)
        view.findViewById<View>(R.id.carte_suggestion)
            .setOnClickListener { présentateur.surQuizClique(3) }
        view.findViewById<View>(R.id.carte_suggestion_2)
            .setOnClickListener { présentateur.surQuizClique(102) }
        view.findViewById<View>(R.id.carte_suggestion_3)
            .setOnClickListener { présentateur.surQuizClique(103) }
        view.findViewById<View>(R.id.text_avatar)
            .setOnClickListener { présentateur.surProfilClique() }
        view.findViewById<View>(R.id.text_tout_voir).setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)
                .selectedItemId = R.id.discoverFragment
        }

        // Le code : chaque lettre tapée va au présentateur ; Jouer (ou « OK » du clavier) ouvre le quiz
        champCode.doAfterTextChanged { texte -> présentateur.surCodeModifié(texte.toString()) }
        boutonJouerCode.setOnClickListener { présentateur.surJouerCodeClique(champCode.text.toString()) }
        champCode.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_GO && boutonJouerCode.isEnabled) {
                présentateur.surJouerCodeClique(champCode.text.toString())
                true
            } else {
                false
            }
        }

        // L'écran est prêt : on le présente au présentateur (il charge alors les statistiques)
        présentateur.attacherVue(this)
    }

    override fun onDestroyView() {
        // L'écran disparaît : le présentateur ne doit plus l'utiliser
        présentateur.detacherVue()
        super.onDestroyView()
    }

    // ----- IVueAccueil -----

    // Affiche les statistiques reçues du présentateur
    override fun afficherStatistiques(serie: Int, nbQuizCompletes: Int, tauxRéussite: Int) {
        texteSérie.text = getString(R.string.home_streak_value, serie)
        texteComplètes.text = nbQuizCompletes.toString()
        texteRéussite.text = getString(R.string.home_correct_value, tauxRéussite)
        texteSériePastille.text = resources.getQuantityString(R.plurals.home_serie_pastille, serie, serie)
    }

    // Une carte par partie gardée ; sans partie, la section « Continuer » disparaît
    override fun afficherQuizEnCours(quiz: List<QuizEnCours>) {
        listeEnCours.removeAllViews()
        titreContinuer.isVisible = quiz.isNotEmpty()

        quiz.forEach { partie ->
            val carte = layoutInflater.inflate(R.layout.item_quiz_en_cours, listeEnCours, false)
            val couleur = ContextCompat.getColor(requireContext(), couleurCatégorie(partie.catégorie))

            carte.findViewById<MaterialCardView>(R.id.carre_en_cours).setCardBackgroundColor(couleur)
            carte.findViewById<ImageView>(R.id.icone_en_cours).setImageResource(icôneCatégorie(partie.catégorie))
            carte.findViewById<TextView>(R.id.titre_en_cours).text = partie.titre
            carte.findViewById<TextView>(R.id.details_en_cours).text = getString(
                R.string.home_en_cours_details, partie.répondues, partie.total, getString(nomCatégorie(partie.catégorie))
            )
            carte.findViewById<LinearProgressIndicator>(R.id.barre_en_cours).progress =
                partie.répondues * 100 / partie.total.coerceAtLeast(1)

            // ▶ (ou toute la carte) : le jeu reprend à la question où on était
            carte.findViewById<View>(R.id.button_reprendre).setOnClickListener { présentateur.surQuizClique(partie.id) }
            carte.setOnClickListener { présentateur.surQuizClique(partie.id) }

            listeEnCours.addView(carte)
        }
    }

    private fun couleurCatégorie(catégorie: CatégorieQuiz): Int = when (catégorie) {
        CatégorieQuiz.SCIENCES -> R.color.categorie_sciences
        CatégorieQuiz.HISTOIRE -> R.color.categorie_histoire
        CatégorieQuiz.LANGUES -> R.color.categorie_langues
        CatégorieQuiz.GÉOGRAPHIE -> R.color.categorie_geographie
        CatégorieQuiz.INFORMATIQUE -> R.color.categorie_informatique
        CatégorieQuiz.AUTRE -> R.color.categorie_autre
    }

    private fun icôneCatégorie(catégorie: CatégorieQuiz): Int = when (catégorie) {
        CatégorieQuiz.SCIENCES -> R.drawable.ic_couverture_sciences
        CatégorieQuiz.HISTOIRE -> R.drawable.ic_couverture_histoire
        CatégorieQuiz.LANGUES -> R.drawable.ic_couverture_langues
        CatégorieQuiz.GÉOGRAPHIE -> R.drawable.ic_globe
        CatégorieQuiz.INFORMATIQUE -> R.drawable.ic_couverture_informatique
        CatégorieQuiz.AUTRE -> R.drawable.ic_couverture_autre
    }

    private fun nomCatégorie(catégorie: CatégorieQuiz): Int = when (catégorie) {
        CatégorieQuiz.SCIENCES -> R.string.category_sciences
        CatégorieQuiz.HISTOIRE -> R.string.category_history
        CatégorieQuiz.LANGUES -> R.string.category_languages
        CatégorieQuiz.GÉOGRAPHIE -> R.string.category_geography
        CatégorieQuiz.INFORMATIQUE -> R.string.category_informatique
        CatégorieQuiz.AUTRE -> R.string.category_autre
    }

    // Bouton Jouer : pâle tant que le code n'a pas 5 caractères
    override fun activerJouerCode(actif: Boolean) {
        boutonJouerCode.isEnabled = actif
        boutonJouerCode.alpha = if (actif) 1f else 0.5f
    }

    // La ligne d'aide devient le message d'erreur, en jaune
    override fun afficherCodeInvalide() {
        texteAideCode.setText(R.string.home_code_invalide)
        texteAideCode.setTextColor(ContextCompat.getColor(requireContext(), R.color.soleil))
    }

    // La ligne d'aide redevient normale
    override fun effacerErreurCode() {
        texteAideCode.setText(R.string.home_rejoindre_aide)
        texteAideCode.setTextColor(ContextCompat.getColor(requireContext(), R.color.primaire_clair))
    }

    // Le modèle n'a pas pu lire les statistiques
    override fun afficherErreur() {
        Toast.makeText(requireContext(), R.string.home_error, Toast.LENGTH_SHORT).show()
    }

    // Ouvre l'écran de jeu et lui envoie le numéro du quiz à jouer
    override fun ouvrirQuiz(quizId: Int) {
        val arguments = Bundle().apply { putInt("quizId", quizId) }
        findNavController().navigate(R.id.action_accueil_vers_question, arguments)
    }

    // Ouvre l'écran Profil
    override fun ouvrirProfil() {
        findNavController().navigate(R.id.action_accueil_vers_profil)
    }
}