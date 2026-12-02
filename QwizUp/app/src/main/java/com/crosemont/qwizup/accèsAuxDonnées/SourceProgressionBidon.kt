package com.crosemont.qwizup.accèsAuxDonnées

import com.crosemont.qwizup.domaine.entites.Progression

/** Source « bidon » : garde les parties en mémoire (pour les tests et les valeurs par défaut). */
class SourceProgressionBidon(private var progressions: List<Progression> = emptyList()) : SourceProgression {

    override fun lireProgressions(): List<Progression> = progressions

    override fun écrireProgressions(progressions: List<Progression>) {
        this.progressions = progressions
    }
}