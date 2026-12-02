package com.crosemont.qwizup.test_domaine

import com.crosemont.qwizup.accèsAuxDonnées.SourceProgression
import com.crosemont.qwizup.domaine.entites.Progression
import com.crosemont.qwizup.domaine.service.ServiceException
import com.crosemont.qwizup.domaine.service.ServiceProgression
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ServiceProgressionTest {

    // Fausse source : garde la liste en mémoire, ou plante si elle est en panne
    private class SourceBidon(var progressions: List<Progression> = emptyList(), val enPanne: Boolean = false) :
        SourceProgression {
        override fun lireProgressions(): List<Progression> {
            if (enPanne) throw IllegalStateException("panne")
            return progressions
        }
        override fun écrireProgressions(progressions: List<Progression>) {
            if (enPanne) throw IllegalStateException("panne")
            this.progressions = progressions
        }
    }

    @Test
    fun `Étant donné une partie sauvegardée lorsqu'on demande sa progression, on obtient la question et le score`() {
        val service = ServiceProgression(SourceBidon())

        service.enregistrer(Progression(quizId = 7, indiceQuestion = 3, score = 2, total = 10))

        assertEquals(Progression(7, 3, 2, 10), service.obtenir(7))
    }

    @Test
    fun `Étant donné un quiz sauvegardé deux fois lorsqu'on demande sa progression, on obtient la plus récente`() {
        val service = ServiceProgression(SourceBidon())

        service.enregistrer(Progression(7, 2, 1, 10))
        service.enregistrer(Progression(7, 5, 4, 10))

        assertEquals(listOf(Progression(7, 5, 4, 10)), service.obtenirToutes())
    }

    @Test
    fun `Étant donné une partie sauvegardée lorsqu'on l'efface, on obtient aucune progression`() {
        val service = ServiceProgression(SourceBidon(listOf(Progression(7, 3, 2, 10))))

        service.effacer(7)

        assertNull(service.obtenir(7))
    }

    @Test
    fun `Étant donné deux quiz sauvegardés lorsqu'on demande toutes les progressions, le plus récent est en premier`() {
        val service = ServiceProgression(SourceBidon())

        service.enregistrer(Progression(1, 2, 2, 5))
        service.enregistrer(Progression(2, 3, 1, 6))

        assertEquals(listOf(2, 1), service.obtenirToutes().map { it.quizId })
    }

    @Test
    fun `Étant donné une source en panne lorsqu'on sauvegarde une progression, on obtient une ServiceException`() {
        val service = ServiceProgression(SourceBidon(enPanne = true))

        assertThrows(ServiceException::class.java) { service.enregistrer(Progression(7, 3, 2, 10)) }
    }
}