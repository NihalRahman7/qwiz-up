package com.crosemont.qwizup.presentation.onboarding

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.crosemont.qwizup.R
import com.crosemont.qwizup.presentation.onboarding.ContratConnexion.IPrésentateurConnexion
import com.crosemont.qwizup.presentation.onboarding.ContratConnexion.IVueConnexion
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

/**
 * Vue de l'écran Connexion.
 * Elle transmet les champs et les clics au présentateur et affiche sa réponse.
 */
class FragmentConnexion : Fragment(R.layout.fragment_connexion), IVueConnexion {

    private lateinit var présentateur: IPrésentateurConnexion
    private lateinit var editNom: TextInputEditText
    private lateinit var editMotDePasse: TextInputEditText
    private lateinit var boutonConnexion: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        présentateur = FabriqueConnexion.créerPrésentateur(requireContext().filesDir)

        editNom = view.findViewById(R.id.edit_nom)
        editMotDePasse = view.findViewById(R.id.edit_mot_de_passe)
        boutonConnexion = view.findViewById(R.id.button_connexion)

        // Chaque lettre tapée est transmise au présentateur
        editNom.doAfterTextChanged { envoyerChamps() }
        editMotDePasse.doAfterTextChanged { envoyerChamps() }

        boutonConnexion.setOnClickListener {
            présentateur.surConnexionClique(editNom.text.toString(), editMotDePasse.text.toString())
        }
        view.findViewById<MaterialButton>(R.id.button_creer_compte)
            .setOnClickListener { présentateur.surCréerCompteClique() }
        view.findViewById<MaterialButton>(R.id.button_retour)
            .setOnClickListener { présentateur.surRetourClique() }

        // Mot de passe oublié : pas encore fait, on le dit au lieu de ne rien faire
        view.findViewById<View>(R.id.text_mot_de_passe_oublie).setOnClickListener {
            Toast.makeText(requireContext(), R.string.connexion_mot_de_passe_oublie_bientot, Toast.LENGTH_SHORT).show()
        }

        présentateur.attacherVue(this)
    }

    override fun onDestroyView() {
        présentateur.detacherVue()
        super.onDestroyView()
    }

    private fun envoyerChamps() {
        présentateur.surChampsModifiés(editNom.text.toString(), editMotDePasse.text.toString())
    }

    // ----- IVueConnexion -----

    override fun activerConnexion(actif: Boolean) {
        boutonConnexion.isEnabled = actif
    }

    override fun ouvrirAccueil() {
        findNavController().navigate(R.id.action_connexion_vers_accueil)
    }

    // Ouvrir l'ecran insription (DONE)
    override fun ouvrirInscription() {
        findNavController().navigate(R.id.action_connexion_vers_inscription)
    }

    override fun fermer() {
        findNavController().popBackStack()
    }

    override fun afficherErreur() {
        Toast.makeText(requireContext(), R.string.connexion_erreur, Toast.LENGTH_SHORT).show()
    }
}