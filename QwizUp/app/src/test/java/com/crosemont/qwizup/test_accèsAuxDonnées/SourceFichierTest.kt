package com.crosemont.qwizup.test_accèsAuxDonnées

import com.crosemont.qwizup.accèsAuxDonnées.fichier.SourceFichier
import com.crosemont.qwizup.domaine.exceptions.SourceDeDonnéesException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class SourceFichierTest {

    private lateinit var dossier: File

    @Before
    fun préparer() {
        // Un dossier vide, comme au premier lancement de l'app
        dossier = Files.createTempDirectory("qwizup").toFile()
    }

    @After
    fun nettoyer() {
        dossier.deleteRecursively()
    }

    @Test
    fun `Étant donné qu'aucun fichier n'existe lorsqu'on lit les favoris, on obtient un ensemble vide`() {
        val source = SourceFichier(dossier)

        assertTrue(source.lireFavoris().isEmpty())
    }

    @Test
    fun `Étant donné que des favoris sont écrits lorsqu'on les relit, on obtient les mêmes titres`() {
        val source = SourceFichier(dossier)

        source.écrireFavoris(setOf("Le système solaire", "La Révolution tranquille"))

        assertEquals(setOf("Le système solaire", "La Révolution tranquille"), source.lireFavoris())
    }

    @Test
    fun `Étant donné que des favoris sont écrits lorsqu'on relit avec une nouvelle source, on obtient les mêmes titres`() {
        SourceFichier(dossier).écrireFavoris(setOf("La Révolution tranquille"))

        // Une nouvelle source sur le même dossier, comme quand on ferme et qu'on rouvre l'app
        val sourceAprèsRedémarrage = SourceFichier(dossier)

        assertEquals(setOf("La Révolution tranquille"), sourceAprèsRedémarrage.lireFavoris())
    }

    @Test
    fun `Étant donné que d'anciens favoris existent lorsqu'on en écrit de nouveaux, on obtient seulement les nouveaux`() {
        val source = SourceFichier(dossier)
        source.écrireFavoris(setOf("Le système solaire"))

        source.écrireFavoris(setOf("Verbes irréguliers anglais"))

        assertEquals(setOf("Verbes irréguliers anglais"), source.lireFavoris())
    }

    @Test(expected = SourceDeDonnéesException::class)
    fun `Étant donné que le fichier des favoris est illisible lorsqu'on lit les favoris, on obtient une SourceDeDonnéesException`() {
        // Un dossier à la place du fichier : impossible de le lire comme du texte
        File(dossier, SourceFichier.NOM_FICHIER_FAVORIS).mkdir()

        SourceFichier(dossier).lireFavoris()
    }

    @Test(expected = SourceDeDonnéesException::class)
    fun `Étant donné que le dossier de l'app n'existe pas lorsqu'on écrit des favoris, on obtient une SourceDeDonnéesException`() {
        val source = SourceFichier(File(dossier, "dossier-absent"))

        source.écrireFavoris(setOf("Le système solaire"))
    }
}
