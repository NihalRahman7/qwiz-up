package com.crosemont.qwizup.presentation.create

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.crosemont.qwizup.R
import com.crosemont.qwizup.presentation.library.FragmentLibrairie
import com.google.android.material.button.MaterialButton

/**
 * Écran « Ton quiz est publié », ouvert par l'éditeur après une publication.
 * Il affiche seulement le titre et le code reçus en arguments : il n'a pas de logique à lui,
 * donc pas de présentateur. Copier et Partager passent par les services d'Android.
 */
class FragmentQuizPublié : Fragment(R.layout.fragment_quiz_publie) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val titre = arguments?.getString("titre").orEmpty()
        val code = arguments?.getString("code").orEmpty()

        view.findViewById<TextView>(R.id.text_publie_sous_titre).text = getString(R.string.publie_sous_titre, titre)
        view.findViewById<TextView>(R.id.text_publie_code).text = code

        // Copier : met le code dans le presse-papier d'Android
        val boutonCopier = view.findViewById<MaterialButton>(R.id.button_copier_code)
        boutonCopier.setOnClickListener {
            val pressePapier = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            pressePapier.setPrimaryClip(ClipData.newPlainText(getString(R.string.publie_code_classe), code))
            boutonCopier.setText(R.string.publie_copie)
        }

        // Partager : ouvre le menu de partage d'Android (Messages, courriel…)
        view.findViewById<MaterialButton>(R.id.button_partager_code).setOnClickListener {
            val envoi = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getString(R.string.publie_message_partage, titre, code))
            }
            startActivity(Intent.createChooser(envoi, getString(R.string.publie_partager)))
        }

        view.findViewById<MaterialButton>(R.id.button_voir_librairie)
            .setOnClickListener {
                // On arrive directement sur l'onglet Mes Quiz, où se trouve le quiz qu'on vient de publier
                val arguments = Bundle().apply {
                    putString(FragmentLibrairie.ARG_ONGLET, FragmentLibrairie.ONGLET_MES_QUIZ)
                }
                findNavController().navigate(R.id.action_publie_vers_librairie, arguments)
            }
        view.findViewById<MaterialButton>(R.id.button_retour_accueil)
            .setOnClickListener { findNavController().navigate(R.id.action_publie_vers_accueil) }

        // La barre du bas de l'app est cachée ici : on garde nos boutons au-dessus de la barre système
        val bas = view.findViewById<View>(R.id.bas_publie)
        val paddingBas = bas.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(bas) { v, insets ->
            v.updatePadding(bottom = paddingBas + insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }
    }
}