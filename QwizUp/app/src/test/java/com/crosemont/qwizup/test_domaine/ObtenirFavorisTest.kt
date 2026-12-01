package com.crosemont.qwizup.test_domaine

import com.crosemont.qwizup.accèsAuxDonnées.SourceDeDonnéesLocale
import com.crosemont.qwizup.accèsAuxDonnées.SourceLocaleBidon
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException
import com.crosemont.qwizup.domaine.service.ObtenirFavoris
import com.crosemont.qwizup.domaine.service.ServiceException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObtenirFavorisTest {

    @Test
    fun `Étant donné qu'aucun favori n'existe lorsqu'on demande les favoris, on obtient un ensemble vide`() {
        val obtenirFavoris = ObtenirFavoris(SourceLocaleBidon())

        assertTrue(obtenirFavoris.exécuter().isEmpty())
    }

    @Test
    fun `Étant donné que deux favoris existent lorsqu'on demande les favoris, on obtient ces deux titres`() {
        val obtenirFavoris = ObtenirFavoris(SourceLocaleBidon(setOf("Le système solaire", "Bases de Kotlin")))

        assertEquals(setOf("Le système solaire", "Bases de Kotlin"), obtenirFavoris.exécuter())
    }

    @Test(expected = ServiceException::class)
    fun `Étant donné qu'une source est illisible lorsqu'on demande les favoris, on obtient une ServiceException`() {
        val sourceEnPanne = object : SourceDeDonnéesLocale {
            override fun lireFavoris(): Set<String> = throw SourceDeDonnéesException("Fichier illisible")
            override fun écrireFavoris(titres: Set<String>) {}
        }

        ObtenirFavoris(sourceEnPanne).exécuter()
    }
}
