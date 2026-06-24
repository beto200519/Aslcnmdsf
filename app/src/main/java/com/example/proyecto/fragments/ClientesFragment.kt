package com.example.proyecto.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.adapters.ClienteAdapter
import com.example.proyecto.models.Cliente
import com.example.proyecto.models.ClienteDTO
import com.example.proyecto.network.ApiClient
import com.example.proyecto.utils.SharedPreferencesManager
import kotlinx.coroutines.*

class ClientesFragment : Fragment() {

    private lateinit var etClave: EditText
    private lateinit var etNombre: EditText
    private lateinit var etEdad: EditText
    private lateinit var etFecha: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnEliminar: Button
    private lateinit var adapter: ClienteAdapter
    private lateinit var prefs: SharedPreferencesManager
    private lateinit var tvEstado: TextView

    private var isEditing = false
    private var currentClave = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_clientes, container, false)

        etClave = view.findViewById(R.id.editClave)
        etNombre = view.findViewById(R.id.editNombre)
        etEdad = view.findViewById(R.id.editEdad)
        etFecha = view.findViewById(R.id.editFecha)
        tvEstado = view.findViewById(R.id.tvEstado)
        val btnNuevo: Button = view.findViewById(R.id.btnNuevo)
        btnGuardar = view.findViewById(R.id.btnGuardar)
        btnEliminar = view.findViewById(R.id.btnEliminar)
        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerViewClientes)

        prefs = SharedPreferencesManager(requireContext())

        adapter = ClienteAdapter(
            { cliente -> cargarCliente(cliente) },
            { cliente -> mostrarOpciones(cliente) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        etClave.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && etClave.text.isNotEmpty()) buscarCliente(etClave.text.toString().trim())
        }

        btnNuevo.setOnClickListener {
            limpiarFormulario()
            isEditing = false
            currentClave = ""
            actualizarEstado()
            Toast.makeText(requireContext(), "Nuevo cliente", Toast.LENGTH_SHORT).show()
        }

        btnGuardar.setOnClickListener {
            if (validarFormulario()) {
                if (isEditing) actualizarCliente() else crearCliente()
            }
        }

        btnEliminar.setOnClickListener {
            if (currentClave.isNotEmpty()) mostrarDialogoEliminar()
            else Toast.makeText(requireContext(), "Selecciona un cliente", Toast.LENGTH_SHORT).show()
        }

        cargarClientes()
        return view
    }

    private fun buscarCliente(clave: String) {
        val token = prefs.getToken() ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.apiService.getCliente("Bearer $token", clave).execute()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val cliente = response.body()!!
                        if (!cliente.clave.isNullOrEmpty()) {
                            cargarCliente(cliente)
                            isEditing = true
                            currentClave = cliente.clave
                            actualizarEstado()
                            Toast.makeText(requireContext(), "Cliente encontrado", Toast.LENGTH_SHORT).show()
                        } else {
                            limpiarFormulario()
                            Toast.makeText(requireContext(), "Clave disponible", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        limpiarFormulario()
                        Toast.makeText(requireContext(), "Clave disponible", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun crearCliente() {
        val token = prefs.getToken() ?: return
        val cliente = ClienteDTO(
            clave = etClave.text.toString().trim(),
            nombre = etNombre.text.toString().trim(),
            edad = etEdad.text.toString().toIntOrNull() ?: 0,
            fecha_Nacimiento = etFecha.text.toString().trim()
        )
        btnGuardar.isEnabled = false
        btnGuardar.text = "Guardando..."
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.apiService.createCliente("Bearer $token", cliente).execute()
                withContext(Dispatchers.Main) {
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "GUARDAR"
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Cliente creado", Toast.LENGTH_SHORT).show()
                        limpiarFormulario()
                        cargarClientes()
                    } else {
                        Toast.makeText(requireContext(), "Error al crear", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "GUARDAR"
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun actualizarCliente() {
        val token = prefs.getToken() ?: return
        val cliente = ClienteDTO(
            clave = etClave.text.toString().trim(),
            nombre = etNombre.text.toString().trim(),
            edad = etEdad.text.toString().toIntOrNull() ?: 0,
            fecha_Nacimiento = etFecha.text.toString().trim()
        )
        btnGuardar.isEnabled = false
        btnGuardar.text = "Actualizando..."
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.apiService.updateCliente("Bearer $token", cliente).execute()
                withContext(Dispatchers.Main) {
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "GUARDAR"
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Cliente actualizado", Toast.LENGTH_SHORT).show()
                        limpiarFormulario()
                        cargarClientes()
                    } else {
                        Toast.makeText(requireContext(), "Error al actualizar", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "GUARDAR"
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun eliminarCliente() {
        val token = prefs.getToken() ?: return
        val clave = currentClave
        btnEliminar.isEnabled = false
        btnEliminar.text = "Eliminando..."
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.apiService.deleteCliente("Bearer $token", clave).execute()
                withContext(Dispatchers.Main) {
                    btnEliminar.isEnabled = true
                    btnEliminar.text = "ELIMINAR"
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Cliente eliminado", Toast.LENGTH_SHORT).show()
                        limpiarFormulario()
                        cargarClientes()
                    } else {
                        Toast.makeText(requireContext(), "Error al eliminar", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    btnEliminar.isEnabled = true
                    btnEliminar.text = "ELIMINAR"
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun cargarClientes() {
        val token = prefs.getToken() ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.apiService.getClientes("Bearer $token").execute()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        adapter.setClientes(response.body()!!)
                    } else {
                        Toast.makeText(requireContext(), "No se pudieron cargar los clientes", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun cargarCliente(cliente: Cliente) {
        etClave.setText(cliente.clave)
        etNombre.setText(cliente.nombre)
        etEdad.setText(cliente.edad.toString())
        etFecha.setText(cliente.fecha_Nacimiento)
        isEditing = true
        currentClave = cliente.clave
        actualizarEstado()
    }

    private fun limpiarFormulario() {
        etClave.text.clear()
        etNombre.text.clear()
        etEdad.text.clear()
        etFecha.text.clear()
        isEditing = false
        currentClave = ""
        etClave.requestFocus()
    }

    private fun actualizarEstado() {
        tvEstado.text = if (isEditing) "✏️ Editando: $currentClave" else "📝 Nuevo cliente"
    }

    private fun validarFormulario(): Boolean {
        val fecha = etFecha.text.toString().trim()
        if (etClave.text.isNullOrEmpty()) { Toast.makeText(requireContext(), "Clave requerida", Toast.LENGTH_SHORT).show(); return false }
        if (etNombre.text.isNullOrEmpty()) { Toast.makeText(requireContext(), "Nombre requerido", Toast.LENGTH_SHORT).show(); return false }
        if (etEdad.text.isNullOrEmpty()) { Toast.makeText(requireContext(), "Edad requerida", Toast.LENGTH_SHORT).show(); return false }
        if (fecha.isEmpty()) { Toast.makeText(requireContext(), "Fecha requerida", Toast.LENGTH_SHORT).show(); return false }
        if (!fecha.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) { Toast.makeText(requireContext(), "Formato YYYY-MM-DD", Toast.LENGTH_SHORT).show(); return false }
        return true
    }

    private fun mostrarOpciones(cliente: Cliente) {
        AlertDialog.Builder(requireContext())
            .setTitle(cliente.nombre)
            .setItems(arrayOf("Editar", "Eliminar")) { _, which ->
                when (which) {
                    0 -> cargarCliente(cliente)
                    1 -> {
                        AlertDialog.Builder(requireContext())
                            .setTitle("Eliminar")
                            .setMessage("¿Eliminar a ${cliente.nombre}?")
                            .setPositiveButton("Sí") { _, _ -> currentClave = cliente.clave; eliminarCliente() }
                            .setNegativeButton("Cancelar", null)
                            .show()
                    }
                }
            }
            .show()
    }

    private fun mostrarDialogoEliminar() {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Cliente")
            .setMessage("¿Eliminar a ${etNombre.text}?")
            .setPositiveButton("Sí") { _, _ -> eliminarCliente() }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}