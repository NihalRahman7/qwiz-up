package com.crosemont.qwizup.presentation

import com.crosemont.qwizup.accèsAuxDonnées.SourceQuizCréésBidon
import com.crosemont.qwizup.domaine.entites.Question
import com.crosemont.qwizup.domaine.entites.Quiz
import com.crosemont.qwizup.domaine.entites.TypeDeQuestion
import com.crosemont.qwizup.domaine.service.ObtenirQuiz
import com.crosemont.qwizup.presentation.library.ContratLibrairie
import java.text.Normalizer
import kotlin.random.Random

private const val PREMIER_ID_SANS_QUESTIONS = 1000

class ModèleQuiz(
    private val service: ObtenirQuiz = ObtenirQuiz(),
    private val hasard: Random = Random.Default,
    private val lireQuizCréés: () -> List<QuizCréer> = { SourceQuizCréésBidon.lireMaintenant() }

) {

    // Discover
    data class CarteDiscover(
        val id: Int,
        val catégorie: ContratVuePrésentateur.CatégorieQuiz,
        val titre: String,
        val description: String,
        val nbQuestions: Int,
        val dureeMinutes: Int,
        val estFavori: Boolean = false,
        val difficulté: ContratVuePrésentateur.Difficulté? = null,
    )

    /**
     * Liste remplie par le cas d'utilisation ObtenirQuiz
     */
    @Volatile
    private var quizDiscover: List<CarteDiscover> = emptyList()


    @Volatile
    private var quizParCarte: Map<Int, Quiz> = emptyMap()

    /** Vrai une fois que les quiz ont été chargés au moins une fois. */
    @Volatile
    private var catalogueChargé = false

    @Synchronized
    fun chargerSiNécessaire(){
        if (!catalogueChargé) chargerQuizDiscover()
    }

    /**
     * Va chercher les quiz. L'appel est bloquant : c'est le présentateur qui le lance
     * sur un fil d'arrière-plan.
     */
    fun chargerQuizDiscover() {
        val chargés = service.exécuter(limite = 50).mapIndexed { position, quiz ->
            idPourLaCarte(quiz.titre, position) to quiz
        }
        quizParCarte = chargés.toMap()
        quizDiscover = chargés.map { (id, quiz) ->
            CarteDiscover(
                id = id,
                catégorie = versCatégorie(quiz.catégorie),
                titre = quiz.titre,
                description = quiz.description,
                nbQuestions = quiz.nbQuestions,
                dureeMinutes = (quiz.nbQuestions / 2).coerceAtLeast(1),
                difficulté = versDifficulté (quiz.difficulté)
            )
        }
        catalogueChargé = true
    }

    /**
     * Retourne les quiz de la catégorie choisie (null = tous) dont le titre ou la description
     * contient le texte recherché. On ignore les majuscules et les accents.
     */
    fun obtenirQuizDiscover(
        catégorie: ContratVuePrésentateur.CatégorieQuiz?,
        recherche: String
    ): List<CarteDiscover> {
        val texte = simplifier(recherche.trim())
        return (quizCréésPublics() + quizDiscover).filter { quiz ->
            val bonneCategorie = catégorie == null || quiz.catégorie == catégorie
            val contientTexte = texte.isEmpty() ||
                    simplifier(quiz.titre).contains(texte) ||
                    simplifier(quiz.description).contains(texte)
            bonneCategorie && contientTexte
        }
    }

    /**
     * Les quiz créés qui sont publiés et visibles par tout le monde.
     * Un quiz privé (avec code) ou un brouillon n'est pas dans Découvrir.
     * Si l'API a déjà un quiz avec le même numéro, on ne le met pas deux fois.
     */
    private fun quizCréésPublics(): List<CarteDiscover> {
        val idsDéjàLà = quizDiscover.map { it.id }.toSet()
        return lireQuizCréés()
            .filter { it.estPublié && it.accès == ContratVuePrésentateur.AccèsQuiz.TOUT_LE_MONDE }
            .filter { it.id !in idsDéjàLà }
            .map { quiz ->
                CarteDiscover(
                    id = quiz.id,
                    catégorie = quiz.catégorie,
                    titre = quiz.titre,
                    description = quiz.description,
                    nbQuestions = quiz.questions.size,
                    dureeMinutes = (quiz.questions.size / 2).coerceAtLeast(1),
                    difficulté = quiz.difficulté
                )
            }
    }

    /**
     * Les entités n'ont plus d'identifiant : la présentation numérote ses cartes elle-même.
     * Si un quiz de l'écran Créer a le même titre, la carte prend son numéro.
     * Sinon, elle reçoit un numéro à partir de 1000 (les quiz de l'API).
     */
    private fun idPourLaCarte(titre: String, position: Int): Int {
        val cléTitre = cléDeTitre(titre)
        return lireQuizCréés().find { cléDeTitre(it.titre) == cléTitre }?.id
            ?: (PREMIER_ID_SANS_QUESTIONS + position)
    }

    /**
     * Compare les titres sans tenir compte des majuscules, des accents ni du type d'apostrophe.
     * */
    private fun cléDeTitre(titre: String): String = simplifier(titre.replace('’', '\''))

    private fun versCatégorie(texte: String): ContratVuePrésentateur.CatégorieQuiz =
        when (simplifier(texte)) {
            // QuizAPI envoie ses catégories en anglais : on reconnaît les deux langues
            "sciences", "science", "physics", "chemistry", "biology", "math", "mathematics" -> ContratVuePrésentateur.CatégorieQuiz.SCIENCES
            "histoire", "history" -> ContratVuePrésentateur.CatégorieQuiz.HISTOIRE
            "langues", "languages", "language" -> ContratVuePrésentateur.CatégorieQuiz.LANGUES
            "geographie", "geography" -> ContratVuePrésentateur.CatégorieQuiz.GÉOGRAPHIE
            "informatique", "linux", "devops", "code", "docker", "sql",
            "programming", "python", "javascript", "kubernetes", "cloud", "networking", "security" -> ContratVuePrésentateur.CatégorieQuiz.INFORMATIQUE
            else -> ContratVuePrésentateur.CatégorieQuiz.AUTRE
        }

    /** EASY → Facile, MEDIUM → Moyen, HARD et EXTREME → Difficile. Vide ou inconnu : null (pas de puce). */
    private fun versDifficulté(texte: String): ContratVuePrésentateur.Difficulté? =
        when (texte.trim().uppercase()) {
            "EASY" -> ContratVuePrésentateur.Difficulté.FACILE
            "MEDIUM" -> ContratVuePrésentateur.Difficulté.MOYEN
            "HARD", "EXTREME" -> ContratVuePrésentateur.Difficulté.DIFFICILE
            else -> null
        }

    /** Met le texte en minuscules et enlève les accents (« Révolution » devient « revolution »). */
    private fun simplifier(texte: String): String =
        Normalizer.normalize(texte, Normalizer.Form.NFD)
            .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
            .lowercase()

    // Create
    data class CarteCreate(
        val id: Int,
        val titre: String,
        val estPublié: Boolean,  // false = brouillon, true = publié
        val nbQuestions: Int
    )

    data class QuestionCréer(
        val texte: String,
        val type: ContratVuePrésentateur.TypeQuestion,
        val réponses: List<String> = listOf("", "", "", ""),   // choix multiple : A, B, C, D
        val bonnesRéponses: Set<Int> = setOf(0),   // choix multiple : une ou plusieurs de 0 à 3 ; vrai ou faux : {0} = vrai, {1} = faux
        val réponseAttendue: String = ""    // réponse écrite
    ) {
        /** Une question est complète quand elle a un texte et une bonne réponse remplie. */
        fun estComplete(): Boolean = texte.isNotBlank() && when (type) {
            // Au moins une bonne réponse cochée, et chaque réponse cochée doit être remplie
            ContratVuePrésentateur.TypeQuestion.CHOIX_MULTIPLE -> bonnesRéponses.isNotEmpty() &&
                    bonnesRéponses.all { réponses.getOrElse(it) { "" }.isNotBlank() }
            ContratVuePrésentateur.TypeQuestion.VRAI_FAUX -> true
            ContratVuePrésentateur.TypeQuestion.REPONSE_ECRITE -> réponseAttendue.isNotBlank()
        }
    }

    data class QuizCréer(
        val id: Int,                        // 0 = nouveau quiz pas encore sauvegardé
        val titre: String,
        val description: String,
        val catégorie: ContratVuePrésentateur.CatégorieQuiz,
        val difficulté: ContratVuePrésentateur.Difficulté,
        val accès: ContratVuePrésentateur.AccèsQuiz,
        val questions: List<QuestionCréer>,
        val estPublié: Boolean,
        val categoriePerso: String = "",    // nom de la catégorie quand catégorie = AUTRE (ex. : Sport)
        val code: String = ""
    )

    /**
     * Les quiz créés sont maintenant gardés par la source de données de Créer (SourceQuizCréésBidon).
     * Pont temporaire : l'écran de jeu les lit encore ici, en attendant de passer lui aussi par le service.
     */
    fun obtenirQuizCréer(quizId: Int): QuizCréer? =
        lireQuizCréés().find { it.id == quizId }

    // Library
    data class CarteLibrary(
        val id: Int,
        val titre: String,
        val sousTitre: String,
        val badge: String?,
        val typeBadge: ContratLibrairie.TypeBadge,
        val catégorie: ContratVuePrésentateur.CatégorieQuiz? = null,
        val code: String? = null,
        val estCréé: Boolean = false
    )

    /**
     * Les quiz créés par l'utilisateur, lus dans la même source que l'écran Créer.
     * Pont temporaire (comme pour l'écran de jeu) en attendant que la Librairie passe par un service.
     */
    fun obternirCrees(): List<CarteLibrary> =
        lireQuizCréés().map { quiz ->
            val nb = quiz.questions.size
            val questions = if (nb == 1) "1 question" else "$nb questions"
            val accès = if (quiz.accès == ContratVuePrésentateur.AccèsQuiz.TOUT_LE_MONDE) "Public" else "Privé"
            CarteLibrary(
                id = quiz.id,
                titre = quiz.titre,
                // Un brouillon n'est encore visible par personne : pas de Public / Privé
                sousTitre = if (quiz.estPublié) "$questions · $accès" else questions,
                badge = if (quiz.estPublié) "Publié" else "Brouillon",
                typeBadge = if (quiz.estPublié) ContratLibrairie.TypeBadge.SCORE else ContratLibrairie.TypeBadge.NOUVEAU,
                catégorie = quiz.catégorie,
                code = quiz.code.ifBlank { null },
                estCréé = true
            )
        }

    // Question (écran de jeu)
    /**
     * Retourne le quiz à jouer, avec les mêmes données que l'écran Créer.
     * Les réponses écrites sont retirées pour l'instant : le jeu gère seulement
     * le choix multiple et le vrai ou faux.
     */
    fun obtenirQuizÀJouer(quizId: Int): QuizCréer? =
        (obtenirQuizCréer(quizId) ?: QuizÀJouerBidon.quiz.find { it.id == quizId } ?: quizApiÀJouer(quizId))?.let { quiz ->
            quiz.copy(
                questions = quiz.questions.filter {
                    it.type != ContratVuePrésentateur.TypeQuestion.REPONSE_ECRITE
                }
            )
        }

    /** Un quiz chargé par la source (l'API), converti pour l'écran de jeu. Null s'il n'a aucune question jouable. */
    private fun quizApiÀJouer(quizId: Int): QuizCréer? {
        if (quizId >= PREMIER_ID_SANS_QUESTIONS) chargerSiNécessaire()

        val quiz = quizParCarte[quizId] ?: return null
        val questions = quiz.questions.mapNotNull { versQuestionÀJouer(it) }
        if (questions.isEmpty()) return null
        return QuizCréer(
            id = quizId,
            titre = quiz.titre,
            description = quiz.description,
            catégorie = versCatégorie(quiz.catégorie),
            difficulté = versDifficulté(quiz.difficulté) ?: ContratVuePrésentateur.Difficulté.MOYEN,
            accès = ContratVuePrésentateur.AccèsQuiz.TOUT_LE_MONDE,
            questions = questions,
            estPublié = true
        )
    }

    /** Convertit une question du domaine pour le jeu. Null si le jeu ne peut pas l'afficher. */
    private fun versQuestionÀJouer(question: Question): QuestionCréer? {
        return when (question.type) {
            // Le jeu a 4 boutons : de 2 à 4 réponses, avec au moins une bonne
            TypeDeQuestion.CHOIX_MULTIPLE -> {
                if (question.réponses.size !in 2..4 || question.réponses.none { it.estBonne }) return null

                // Mélange les réponses
                val mélangées = question.réponses.shuffled(hasard)
                QuestionCréer(
                    question.énoncé,
                    ContratVuePrésentateur.TypeQuestion.CHOIX_MULTIPLE,
                    mélangées.map { it.texte },
                    mélangées.indices.filter { mélangées[it].estBonne }.toSet()
                )
            }


            // Le jeu attend {0} = vrai, {1} = faux
            TypeDeQuestion.VRAI_FAUX -> {
                val bonneRéponse = question.réponses.firstOrNull { it.estBonne }?.texte ?: return null
                val indice = when (simplifier(bonneRéponse)) {
                    "true", "vrai" -> 0
                    "false", "faux" -> 1
                    else -> return null
                }
                QuestionCréer(
                    question.énoncé,
                    ContratVuePrésentateur.TypeQuestion.VRAI_FAUX,
                    bonnesRéponses = setOf(indice)
                )
            }

            // Le jeu ne gère pas encore les réponses écrites
            TypeDeQuestion.RÉPONSE_ÉCRITE -> null
        }
    }

    // Accueil : le code de 5 caractères que le quiz reçoit à sa publication (voir ServiceCréation)
    /** Retourne l'id du quiz publié qui a ce code (majuscules ou minuscules), ou null s'il n'existe pas. */
    fun trouverQuizParCode(code: String): Int? =
        lireQuizCréés()
            .find { it.estPublié && it.code.equals(code.trim(), ignoreCase = true) }
            ?.id
}