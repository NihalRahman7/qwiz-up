package com.crosemont.qwizup.accèsAuxDonnées

/** Source « bidon » : simule le stockage sur l'appareil en gardant les données en mémoire. */
class SourceLocaleBidon(favorisDeDépart: Set<String> = emptySet()) : SourceDeDonnéesLocale {

    private var favoris = favorisDeDépart

    override fun lireFavoris(): Set<String> = favoris

    override fun écrireFavoris(titres: Set<String>) {
        favoris = titres
    }
}
