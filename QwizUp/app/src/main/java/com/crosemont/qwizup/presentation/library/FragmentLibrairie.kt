package com.crosemont.qwizup.presentation.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.crosemont.qwizup.R
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.library.ContratLibrairie.OngletLibrairie
import com.crosemont.qwizup.presentation.library.ContratLibrairie.TypeBadge
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView

/**
 * Vue de l'écran Librairie.
 * Elle transmet les clics au présentateur et affiche les cartes qu'il lui envoie.
 */
class FragmentLibrairie : Fragment(), ContratLibrairie.IVueLibrary {

    private lateinit var présentateur: ContratLibrairie.IPrésentateurLibrary
    private lateinit var messageVide: TextView

    // Les cartes de l'onglet choisi : une par quiz, ajoutées dans cette liste
    private lateinit var listeCartes: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_library, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        messageVide = view.findViewById(R.id.messageVide)
        listeCartes = view.findViewById(R.id.liste_cartes)

        présentateur = FabriqueLibrairie.creerPresentateur(requireContext().filesDir)

        view.findViewById<MaterialButtonToggleGroup>(R.id.tabs)
            .addOnButtonCheckedListener { _, btnId, estCoche ->
                if (estCoche) {
                    when (btnId) {
                        R.id.btnFavoris -> présentateur.surOngletClique(OngletLibrairie.FAVORIS)
                        R.id.btnComplets -> présentateur.surOngletClique(OngletLibrairie.COMPLÉTÉS)
                        R.id.btnCrees -> présentateur.surOngletClique(OngletLibrairie.CRÉES)
                    }
                }
            }

        présentateur.attacherVue(this)

        // Ouvert par « Voir dans Librairie » après une publication : on montre tout de suite Mes Quiz
        if (savedInstanceState == null && arguments?.getString(ARG_ONGLET) == ONGLET_MES_QUIZ) {
            view.findViewById<MaterialButtonToggleGroup>(R.id.tabs).check(R.id.btnCrees)
        }
    }

    override fun onDestroyView() {
        présentateur.detacherVue()
        super.onDestroyView()
    }

    override fun viderCartes() {
        messageVide.visibility = View.GONE
        listeCartes.removeAllViews()
    }

    override fun ajouterCarteQuiz(
        id: Int,
        titre: String,
        sousTitre: String,
        badge: String?,
        typeBadge: TypeBadge,
        catégorie: CatégorieQuiz?,
        code: String?,
        estCréé: Boolean
    ) {
        val contexte = requireContext()
        val carte = layoutInflater.inflate(R.layout.item_carte_librairie, listeCartes, false)

        carte.findViewById<TextView>(R.id.titre).text = titre
        carte.findViewById<TextView>(R.id.soustitre).text = sousTitre

        // Carré : couleur et icône de la catégorie (violet ▶ si on ne la connaît pas)
        val carré = carte.findViewById<MaterialCardView>(R.id.carre_categorie)
        val icône = carte.findViewById<ImageView>(R.id.icone_categorie)
        if (catégorie == null) {
            carré.setCardBackgroundColor(ContextCompat.getColor(contexte, R.color.primaire))
            icône.setImageResource(R.drawable.ic_play)
        } else {
            carré.setCardBackgroundColor(ContextCompat.getColor(contexte, couleurCatégorie(catégorie)))
            icône.setImageResource(icôneCatégorie(catégorie))
        }

        // Badge : sa couleur dépend du type
        val carteBadge = carte.findViewById<MaterialCardView>(R.id.badge)
        val texteBadge = carte.findViewById<TextView>(R.id.txtBadge)
        if (badge == null) {
            carteBadge.visibility = View.GONE
        } else {
            carteBadge.visibility = View.VISIBLE
            texteBadge.text = badge
            val (fond, texte) = when (typeBadge) {
                TypeBadge.PROGRESSION -> R.color.primaire_clair to R.color.primaire_fonce
                TypeBadge.NOUVEAU -> R.color.soleil_clair to R.color.soleil_texte
                TypeBadge.SCORE -> R.color.menthe_clair to R.color.menthe_texte
            }
            carteBadge.setCardBackgroundColor(ContextCompat.getColor(contexte, fond))
            texteBadge.setTextColor(ContextCompat.getColor(contexte, texte))
        }

        // Mes quiz : le code en violet avec un #, ou « Le code apparaît à la publication »
        carte.findViewById<View>(R.id.ligne_cree).isVisible = estCréé
        val texteCode = carte.findViewById<TextView>(R.id.text_code)
        if (code != null) {
            texteCode.text = code
            texteCode.setTextColor(ContextCompat.getColor(contexte, R.color.primaire_fonce))
            texteCode.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_diese, 0, 0, 0)
            texteCode.textSize = 14f
        } else {
            texteCode.setText(R.string.librairie_code_a_venir)
            texteCode.setTextColor(ContextCompat.getColor(contexte, R.color.encre_secondaire))
            texteCode.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
            texteCode.textSize = 13f
        }

        // Chaque clic est transmis au présentateur
        carte.setOnClickListener { présentateur.surQuizClique(id, titre) }
        carte.findViewById<View>(R.id.button_modifier).setOnClickListener { présentateur.surModifierClique(id) }

        listeCartes.addView(carte)
    }

    override fun afficherMessageVide(message: String) {
        messageVide.text = message
        messageVide.visibility = View.VISIBLE
    }

    override fun ouvrirQuiz(quizId: Int) {
        val arguments = Bundle().apply { putInt("quizId", quizId) }
        findNavController().navigate(R.id.action_librairie_vers_question, arguments)
    }

    override fun afficherQuizBientôt(titre: String) {
        Toast.makeText(requireContext(), getString(R.string.librairie_quiz_soon, titre), Toast.LENGTH_SHORT).show()
    }

    override fun afficherErreur() {
        Toast.makeText(requireContext(), R.string.librairie_erreur_jeu, Toast.LENGTH_SHORT).show()
    }

    // Ouvre l'éditeur sur ce quiz (le même que « Continuer » dans Créer)
    override fun ouvrirÉditeur(quizId: Int) {
        val arguments = Bundle().apply { putInt("quizId", quizId) }
        findNavController().navigate(R.id.action_librairie_vers_editeur, arguments)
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

    companion object {
        // Argument pour ouvrir la Librairie sur un onglet précis (ex. : après une publication)
        const val ARG_ONGLET = "onglet"
        const val ONGLET_MES_QUIZ = "mes_quiz"
    }
}