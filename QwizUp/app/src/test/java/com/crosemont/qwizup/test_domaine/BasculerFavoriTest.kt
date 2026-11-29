package com.crosemont.qwizup.test_domaine

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnéesLocale
import com.crosemont.qwizup.accèsAuxDonnées.SourceLocaleBidon
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException
import com.crosemont.qwizup.domaine.service.BasculerFavori
import com.crosemont.qwizup.domaine.service.ServiceException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BasculerFavoriTest {

    @Test
    fun `Étant donné qu'aucun favori n'existe lorsqu'on bascule un quiz, on obtient ce quiz dans les favoris`() {
        val source = SourceLocaleBidon()

        BasculerFavori(source).exécuter("Le système solaire")

        assertEquals(setOf("Le système solaire"), source.lireFavoris())
    }

    @Test
    fun `Étant donné qu'un quiz est favori lorsqu'on le bascule, on obtient les favoris sans ce quiz`() {
        val source = SourceLocaleBidon(setOf("Le système solaire"))

        BasculerFavori(source).exécuter("Le système solaire")

        assertTrue(source.lireFavoris().isEmpty())
    }

    @Test
    fun `Étant donné que deux favoris existent lorsqu'on en bascule un, on obtient l'autre encore favori`() {
        val source = SourceLocaleBidon(setOf("Le système solaire", "Bases de Kotlin"))

        BasculerFavori(source).exécuter("Le système solaire")

        assertEquals(setOf("Bases de Kotlin"), source.lireFavoris())
    }

    @Test(expected = ServiceException::class)
    fun `Étant donné qu'un titre est vide lorsqu'on bascule un favori, on obtient une ServiceException`() {
        BasculerFavori(SourceLocaleBidon()).exécuter("   ")
    }

    @Test(expected = ServiceException::class)
    fun `Étant donné qu'une source est protégée lorsqu'on bascule un quiz, on obtient une ServiceException`() {
        val sourceProtégée = object : SourceDeDonnéesLocale {
            override fun lireFavoris(): Set<String> = emptySet()
            override fun écrireFavoris(titres: Set<String>) = throw SourceDeDonnéesException("Fichier protégé")
        }

        BasculerFavori(sourceProtégée).exécuter("Le système solaire")
    }
}
