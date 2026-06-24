package com.example.proyecto.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.models.Cliente

class ClienteAdapter(
    private val onItemClick: (Cliente) -> Unit,
    private val onItemLongClick: (Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {

    companion object {
        private const val TAG = "ClienteAdapter"
    }

    private var clientes: List<Cliente> = emptyList()

    fun setClientes(nuevos: List<Cliente>) {
        clientes = nuevos
        notifyDataSetChanged()
        Log.d(TAG, "✅ Clientes actualizados: ${clientes.size}")
        clientes.forEach {
            Log.d(TAG, "📌 ${it.clave} - ${it.nombre}")  // ✅ minúscula
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = clientes[position]
        holder.bind(cliente, position, onItemClick, onItemLongClick)
    }

    override fun getItemCount(): Int = clientes.size

    class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNumero: TextView = itemView.findViewById(R.id.tvNumero)
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvEdadFecha: TextView = itemView.findViewById(R.id.tvEdadFecha)

        fun bind(
            cliente: Cliente,
            position: Int,
            onItemClick: (Cliente) -> Unit,
            onItemLongClick: (Cliente) -> Unit
        ) {
            tvNumero.text = String.format("%02d", position + 1)
            tvNombre.text = cliente.nombre ?: "Sin nombre"  // ✅ minúscula
            tvEdadFecha.text = "Edad: ${cliente.edad} años • Fecha: ${cliente.fecha_Nacimiento ?: "Sin fecha"}"  // ✅ minúscula

            Log.d(TAG, "📌 Mostrando: ${cliente.clave} - ${cliente.nombre}")

            itemView.setOnClickListener { onItemClick(cliente) }
            itemView.setOnLongClickListener {
                onItemLongClick(cliente)
                true
            }
        }
    }
}