package com.example.expirycare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.expirycare.R

class PlaceholderFragment : Fragment() {

    companion object {
        private const val ARG_JUDUL = "judul"

        fun newInstance(judul: String) = PlaceholderFragment().apply {
            arguments = Bundle().apply { putString(ARG_JUDUL, judul) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_placeholder, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.tvJudul).text =
            arguments?.getString(ARG_JUDUL) ?: ""
    }
}