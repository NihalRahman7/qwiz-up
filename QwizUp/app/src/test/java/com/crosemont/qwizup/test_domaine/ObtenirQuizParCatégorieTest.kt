package com.crosemont.qwizup.test_domaine

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnées
import com.crosemont.qwizup.domaine.entites.Quiz
import com.crosemont.qwizup.domaine.service.ObtenirQuiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObtenirQuizParCatégorieTest {

    private val quizLinux = Quiz("Linux de base", "Linux", 5)
    private val quizDocker = Quiz("Bases de Docker", "DevOps", 4)

    // Retient la catégorie demandée, comme le ferait l'API
    private class SourceEspion(private val quiz: List<Quiz>) : SourceDeDonnées {
        var catégorieDemandée: String? = null

        override fun obtenirQuiz(limite: Int, décalage: Int) = quiz

        override fun obtenirQuizDeCatégorie(catégorie: String, limite: Int, décalage: Int): List<Quiz> {
            catégorieDemandée = catégorie
            return quiz.filter { it.catégorie == catégorie }
        }
    }

    @Test
    fun `Étant donné une catégorie lorsqu'on demande les quiz, la source reçoit cette catégorie et on obtient ses quiz`() {
        val source = SourceEspion(listOf(quizLinux, quizDocker))

        val résultat = ObtenirQuiz(source).exécuter(catégorie = "Linux")

        assertEquals("Linux", source.catégorieDemandée)
        assertEquals(listOf("Linux de base"), résultat.map { it.titre })
    }

    @Test
    fun `Étant donné une catégorie vide lorsqu'on demande les quiz, on obtient tous les quiz sans filtre`() {
        val source = SourceEspion(listOf(quizLinux, quizDocker))

        val résultat = ObtenirQuiz(source).exécuter(catégorie = "  ")

        assertNull(source.catégorieDemandée)
        assertEquals(listOf("Linux de base", "Bases de Docker"), résultat.map { it.titre })
    }

    @Test
    fun `Étant donné une source qui ne filtre pas elle-même lorsqu'on demande une catégorie, on obtient seulement ses quiz`() {
        val source = object : SourceDeDonnées {
            override fun obtenirQuiz(limite: Int, décalage: Int) = listOf(quizLinux, quizDocker)
        }

        val résultat = ObtenirQuiz(source).exécuter(catégorie = "devops")

        assertEquals(listOf("Bases de Docker"), résultat.map { it.titre })
    }
}
