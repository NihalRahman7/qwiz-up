package com.crosemont.qwizup.accèsAuxDonnées

/**
 * Les données gardées sur l'appareil. Pour l'instant : les quiz favoris, retenus par leur titre.
 * Il y a une implémentation par façon de stocker : un fichier (SourceFichier) ou la mémoire (SourceLocaleBidon).
 * Si les données ne peuvent pas être lues ou écrites, la source lance une SourceDeDonnéesException.
 */
interface SourceDeDonnéesLocale {
    fun lireFavoris(): Set<String>
    fun écrireFavoris(titres: Set<String>)
}
