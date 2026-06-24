package com.example.proyecto.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.proyecto.R

class ComprasFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_compras, container, false)

        val btnComprar: Button = view.findViewById(R.id.btnBotonCompras)
        btnComprar.setOnClickListener {
            Toast.makeText(context, "🛒 ¡Compra realizada con éxito!", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}