package com.crosemont.qwizup.accèsAuxDonnées

import com.crosemont.qwizup.domaine.entites.Progression

/** Où sont gardées les parties pas finies. */
interface SourceProgression {
    fun lireProgressions(): List<Progression>
    fun écrireProgressions(progressions: List<Progression>)
}