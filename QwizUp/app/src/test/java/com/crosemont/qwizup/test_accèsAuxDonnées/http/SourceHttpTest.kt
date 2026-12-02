package com.crosemont.qwizup.test_accèsAuxDonnées.http

import com.crosemont.qwizup.accèsAuxDonnées.http.SourceHttp
import com.crosemont.qwizup.domaine.entites.TypeDeQuestion
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class SourceHttpTest {

    private lateinit var serveur: MockWebServer

    private val jsonDeuxQuiz = """
        {
          "success": true,
          "data": [
            {"id": "q1", "quizId": "quiz-a", "quizTitle": "Linux de base", "category": "Linux"},
            {"id": "q2", "quizId": "quiz-a", "quizTitle": "Linux de base", "category": "Linux"},
            {"id": "q3", "quizId": "quiz-b", "quizTitle": "Bases de Docker", "category": "DevOps"}
          ]
        }
    """.trimIndent()

    @Before
    fun démarrerServeur() {
        serveur = MockWebServer()
        serveur.start()
    }

    @After
    fun arrêterServeur() {
        serveur.shutdown()
    }

    private fun créerSource() = SourceHttp(
        cléApi = "cle-test",
        urlDeBase = serveur.url("/").toString(),
        délaiSecondes = 1
    )

    private fun répondre(code: Int = 200, corps: String = "") {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(code)
                .addHeader("Content-Type", "application/json; charset=utf-8")
                .setBody(corps)
        )
    }

    @Test
    fun `Étant donné 3 questions de 2 quiz lorsqu'on obtient les quiz, on obtient 2 quiz avec le bon nombre de questions`() {
        répondre(corps = jsonDeuxQuiz)

        val quiz = créerSource().obtenirQuiz(10, 0)

        assertEquals(listOf("Linux de base", "Bases de Docker"), quiz.map { it.titre })
        assertEquals(listOf("Linux", "DevOps"), quiz.map { it.catégorie })
        assertEquals(listOf(2, 1), quiz.map { it.nbQuestions })
    }

    @Test
    fun `Étant donné une clé d'API lorsqu'on obtient les quiz, la requête contient l'autorisation, la limite et le décalage`() {
        répondre(corps = jsonDeuxQuiz)

        créerSource().obtenirQuiz(limite = 5, décalage = 10)

        val requête = serveur.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("Bearer cle-test", requête.getHeader("Authorization"))
        assertEquals("/questions?limit=5&offset=10", requête.path)
    }

    @Test
    fun `Étant donné une catégorie lorsqu'on obtient les quiz de cette catégorie, la requête envoie la catégorie à l'API`() {
        répondre(corps = jsonDeuxQuiz)

        créerSource().obtenirQuizDeCatégorie("Linux", limite = 5, décalage = 0)

        val requête = serveur.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("/questions?limit=5&offset=0&category=Linux", requête.path)
    }

    @Test
    fun `Étant donné une liste de questions vide lorsqu'on obtient les quiz, on obtient une liste vide`() {
        répondre(corps = """{"success": true, "data": []}""")

        assertTrue(créerSource().obtenirQuiz(10, 0).isEmpty())
    }

    @Test
    fun `Étant donné une question sans quizId lorsqu'on obtient les quiz, on l'ignore`() {
        répondre(
            corps = """
                {"data": [
                  {"id": "q1", "quizTitle": "Sans quiz", "category": "Linux"},
                  {"id": "q2", "quizId": "quiz-a", "quizTitle": "Valide", "category": "Linux"}
                ]}
            """.trimIndent()
        )

        val quiz = créerSource().obtenirQuiz(10, 0)

        assertEquals(listOf("Valide"), quiz.map { it.titre })
    }

    @Test
    fun `Étant donné une erreur 401 lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        répondre(code = 401)

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné une erreur 404 lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        répondre(code = 404)

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné une erreur 500 lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        répondre(code = 500)

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné un JSON mal formé lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        répondre(corps = "Ceci n'est pas du JSON valide")

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné une réponse vide avec un code 200 lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        répondre(corps = "")

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné une réponse sans champ data lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        répondre(corps = """{"success": true}""")

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné un serveur plus lent que le délai permis lorsqu'on obtient les quiz, on obtient une SourceDeDonnéesException`() {
        serveur.enqueue(
            MockResponse()
                .setBody(jsonDeuxQuiz)
                .setHeadersDelay(3, TimeUnit.SECONDS)   // le client n'attend que 1 seconde
        )

        assertThrows(SourceDeDonnéesException::class.java) { créerSource().obtenirQuiz(10, 0) }
    }

    @Test
    fun `Étant donné des questions avec leurs réponses lorsqu'on obtient les quiz, on obtient les questions avec la bonne réponse`() {
        répondre(
            corps = """
            {"data": [
              {"quizId": "quiz-a", "quizTitle": "Docker", "category": "DevOps",
               "text": "Qu'est-ce qu'un volume?", "type": "MULTIPLE_CHOICE",
               "answers": [
                 {"text": "Un stockage persistant", "isCorrect": true},
                 {"text": "Une image", "isCorrect": false}
               ]},
              {"quizId": "quiz-a", "quizTitle": "Docker", "category": "DevOps",
               "text": "Question au type inconnu", "type": "DESSIN", "answers": []}
            ]}
        """.trimIndent()
        )

        val question = créerSource().obtenirQuiz(10, 0).single().questions.single()

        assertEquals("Qu'est-ce qu'un volume?", question.énoncé)
        assertEquals(TypeDeQuestion.CHOIX_MULTIPLE, question.type)
        assertEquals(listOf(true, false), question.réponses.map { it.estBonne })
    }

    @Test
    fun `Étant donné des questions avec leur difficulté lorsqu'on obtient les quiz, on obtient la difficulté la plus fréquente de chaque quiz`() {
        répondre(
            corps = """
            {"data": [
              {"quizId": "quiz-a", "quizTitle": "Linux", "category": "Linux", "difficulty": "HARD"},
              {"quizId": "quiz-a", "quizTitle": "Linux", "category": "Linux", "difficulty": "HARD"},
              {"quizId": "quiz-a", "quizTitle": "Linux", "category": "Linux", "difficulty": "EASY"},
              {"quizId": "quiz-b", "quizTitle": "Docker", "category": "DevOps"}
            ]}
        """.trimIndent()
        )

        val quiz = créerSource().obtenirQuiz(10, 0)

        // Linux : 2 questions HARD et 1 EASY ; Docker : l'API ne donne pas de difficulté
        assertEquals(listOf("HARD", ""), quiz.map { it.difficulté })
    }
}