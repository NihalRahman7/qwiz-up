package com.crosemont.qwizup.domaine.entites

data class Question(
    val énoncé: String,
    val type: TypeDeQuestion,
    val réponses: List<Réponse>
)

data class Réponse(
    val texte: String,
    val estBonne: Boolean
)

enum class TypeDeQuestion { CHOIX_MULTIPLE, VRAI_FAUX, RÉPONSE_ÉCRITE }
