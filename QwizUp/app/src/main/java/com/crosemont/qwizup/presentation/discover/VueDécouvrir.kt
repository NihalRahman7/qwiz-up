package com.crosemont.qwizup.presentation.discover

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.crosemont.qwizup.R
import com.crosemont.qwizup.presentation.ContratVuePrésentateur.CatégorieQuiz
import com.crosemont.qwizup.presentation.discover.ContratDécouvrir.MeilleurScore
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class VueDécouvrir : Fragment(), ContratDécouvrir.IVueDécouvrir {

    private lateinit var présentateur: ContratDécouvrir.IPrésentateurDécouvrir
    private lateinit var messageVide: TextView

    // La grille où l'on ajoute une carte par quiz (toucher une carte ouvre le détail du quiz)
    private lateinit var grille: GridLayout

    // Les puces de catégorie (null = « Tous »)
    private lateinit var puces: Map<CatégorieQuiz?, Chip>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_discover, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        messageVide = view.findViewById(R.id.messageVide)

        grille = view.findViewById(R.id.grilleQuiz)

        puces = mapOf(
            null to view.findViewById<Chip>(R.id.chip_all),
            CatégorieQuiz.SCIENCES to view.findViewById<Chip>(R.id.chip_sciences),
            CatégorieQuiz.HISTOIRE to view.findViewById<Chip>(R.id.chip_history),
            CatégorieQuiz.LANGUES to view.findViewById<Chip>(R.id.chip_languages),
            CatégorieQuiz.INFORMATIQUE to view.findViewById<Chip>(R.id.chip_informatique),
            CatégorieQuiz.GÉOGRAPHIE to view.findViewById<Chip>(R.id.chip_geography),
            CatégorieQuiz.AUTRE to view.findViewById<Chip>(R.id.chip_autre)
        )

        présentateur = FabriqueDécouvrir.créerPrésentateur(requireContext().filesDir)

        puces.forEach { (catégorie, puce) ->
            puce.setOnClickListener { présentateur.choisirCatégorie(catégorie) }
        }
        view.findViewById<EditText>(R.id.edit_search).doAfterTextChanged { texte ->
            présentateur.rechercher(texte?.toString().orEmpty())
        }

        présentateur.attacherVue(this)
    }

    override fun onDestroyView() {
        présentateur.detacherVue()
        super.onDestroyView()
    }

    override fun viderQuiz() {
        messageVide.visibility = View.GONE
        grille.removeAllViews()
    }

    override fun ajouterQuiz(
        id: Int,
        catégorie: CatégorieQuiz,
        titre: String,
        description: String,
        nbQuestions: Int,
        duréeMinutes: Int,
        estFavori: Boolean,
        meilleurScore: MeilleurScore?
    ) {
        val contexte = requireContext()
        val carte = LayoutInflater.from(contexte).inflate(R.layout.item_quiz_decouvrir, grille, false)

        // Deux colonnes de même largeur
        carte.layoutParams = GridLayout.LayoutParams(carte.layoutParams as ViewGroup.MarginLayoutParams).apply {
            width = 0
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        }

        carte.findViewById<TextView>(R.id.categorie).setText(nomCatégorie(catégorie))
        carte.findViewById<TextView>(R.id.titre).text = titre
        carte.findViewById<TextView>(R.id.description).text = description
        carte.findViewById<TextView>(R.id.details).text =
            getString(R.string.discover_quiz_details, nbQuestions, duréeMinutes)

        // Couverture de la couleur de la catégorie, avec sa grande icône pâle
        carte.findViewById<View>(R.id.couverture)
            .setBackgroundColor(ContextCompat.getColor(contexte, couleurCatégorie(catégorie)))
        carte.findViewById<ImageView>(R.id.icone).setImageResource(icôneCatégorie(catégorie))

        // Étoile pleine (jaune) si le quiz est dans les favoris, sinon étoile vide (blanche)
        val boutonFavori = carte.findViewById<ImageButton>(R.id.favori)
        if (estFavori) {
            boutonFavori.setImageResource(R.drawable.ic_star_filled)
            boutonFavori.imageTintList = null
            boutonFavori.contentDescription = getString(R.string.discover_remove_favorite)
        } else {
            boutonFavori.setImageResource(R.drawable.ic_star_outline)
            boutonFavori.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(contexte, R.color.white))
            boutonFavori.contentDescription = getString(R.string.discover_add_favorite)
        }
        boutonFavori.setOnClickListener { présentateur.basculerFavori(id) }

        // Meilleur score en pourcentage (en vert) si le quiz a déjà été joué
        val score = carte.findViewById<TextView>(R.id.score)
        if (meilleurScore != null && meilleurScore.total > 0) {
            val pourcentage = meilleurScore.score * 100 / meilleurScore.total
            score.text = getString(R.string.discover_best_score, pourcentage)
            score.setTextColor(ContextCompat.getColor(contexte, R.color.menthe_texte))
        } else {
            score.setText(R.string.discover_not_played)
            score.setTextColor(ContextCompat.getColor(contexte, R.color.encre_secondaire))
        }

        carte.setOnClickListener { présentateur.ouvrirDétail(id) }
        grille.addView(carte)
    }

    override fun afficherAucunRésultat() {
        messageVide.setText(R.string.discover_no_quiz)
        messageVide.visibility = View.VISIBLE
    }

    override fun afficherAucunFavori() {
        messageVide.setText(R.string.discover_no_favorite)
        messageVide.visibility = View.VISIBLE
    }

    override fun afficherCatégorieChoisie(catégorie: CatégorieQuiz?) {
        puces.forEach { (catégoriePuce, puce) -> colorer(puce, choisie = catégoriePuce == catégorie) }
    }

    // Il n'y a plus de puce Favoris dans Découvrir (les favoris sont dans la Librairie)
    override fun afficherFavorisChoisis() {
        puces.values.forEach { colorer(it, choisie = false) }
    }

    // Puce choisie : fond foncé et texte blanc. Les autres : fond blanc.
    private fun colorer(puce: Chip, choisie: Boolean) {
        val contexte = requireContext()
        val fond = if (choisie) R.color.encre else R.color.white
        val texte = if (choisie) R.color.white else R.color.encre
        val contour = if (choisie) R.color.encre else R.color.bordure

        puce.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(contexte, fond))
        puce.chipStrokeColor = ColorStateList.valueOf(ContextCompat.getColor(contexte, contour))
        puce.setTextColor(ContextCompat.getColor(contexte, texte))
    }

    override fun ouvrirQuiz(quizId: Int, titre: String) {
        // Ouvre l'écran de jeu et lui envoie le numéro du quiz
        val arguments = Bundle().apply { putInt("quizId", quizId) }
        findNavController().navigate(R.id.action_decouvrir_vers_question, arguments)
    }

    // Ouvre l'écran Détail du quiz et lui envoie le numéro du quiz
    override fun ouvrirDétail(quizId: Int) {
        val arguments = Bundle().apply { putInt("quizId", quizId) }
        findNavController().navigate(R.id.action_decouvrir_vers_detail, arguments)
    }

    // Les messages restent affichés jusqu'à ce que l'utilisateur appuie sur OK
    override fun afficherQuizBientôt(titre: String) {
        afficherMessage(getString(R.string.discover_play_soon, titre))
    }

    override fun afficherErreur() {
        afficherMessage(getString(R.string.discover_error))
    }

    override fun afficherChargement(visible: Boolean) {
        view?.findViewById<View>(R.id.indicateurChargement)?.visibility =
            if (visible) View.VISIBLE else View.GONE
    }

    private fun afficherMessage(message: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(message)
            .setPositiveButton(R.string.discover_ok, null)
            .show()
    }

    @StringRes
    private fun nomCatégorie(catégorie: CatégorieQuiz): Int = when (catégorie) {
        CatégorieQuiz.SCIENCES -> R.string.category_sciences
        CatégorieQuiz.HISTOIRE -> R.string.category_history
        CatégorieQuiz.LANGUES -> R.string.category_languages
        CatégorieQuiz.GÉOGRAPHIE -> R.string.category_geography
        CatégorieQuiz.INFORMATIQUE -> R.string.category_informatique
        CatégorieQuiz.AUTRE -> R.string.category_autre
    }

    // Couleur forte de la couverture, une par catégorie
    @ColorRes
    private fun couleurCatégorie(catégorie: CatégorieQuiz): Int = when (catégorie) {
        CatégorieQuiz.SCIENCES -> R.color.categorie_sciences
        CatégorieQuiz.HISTOIRE -> R.color.categorie_histoire
        CatégorieQuiz.LANGUES -> R.color.categorie_langues
        CatégorieQuiz.GÉOGRAPHIE -> R.color.categorie_geographie
        CatégorieQuiz.INFORMATIQUE -> R.color.categorie_informatique
        CatégorieQuiz.AUTRE -> R.color.categorie_autre
    }

    // Grande icône pâle de la couverture, une par catégorie
    @DrawableRes
    private fun icôneCatégorie(catégorie: CatégorieQuiz): Int = when (catégorie) {
        CatégorieQuiz.SCIENCES -> R.drawable.ic_couverture_sciences
        CatégorieQuiz.HISTOIRE -> R.drawable.ic_couverture_histoire
        CatégorieQuiz.LANGUES -> R.drawable.ic_couverture_langues
        CatégorieQuiz.GÉOGRAPHIE -> R.drawable.ic_globe
        CatégorieQuiz.INFORMATIQUE -> R.drawable.ic_couverture_informatique
        CatégorieQuiz.AUTRE -> R.drawable.ic_couverture_autre
    }
}