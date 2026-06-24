package com.example.proyecto.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.proyecto.R

class InicioFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_inicio, container, false)

        val btnBotonInicio: Button = view.findViewById(R.id.btnBotonInicio)
        btnBotonInicio.setOnClickListener {
            Toast.makeText(context, "¡Bienvenido al sistema!", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}