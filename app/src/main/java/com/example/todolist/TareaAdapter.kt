package com.example.todoappfirebase

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.R
import com.example.todolist.model.Tarea
import com.google.android.material.checkbox.MaterialCheckBox

class TareaAdapter(
    private var tareas: List<Tarea> = emptyList(),
    private val onTareaCompletada: (Tarea, Boolean) -> Unit,
    private val onEditarTarea: (Tarea) -> Unit,
    private val onEliminarTarea: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {

    class TareaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTitulo)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        val cbCompletada: MaterialCheckBox = itemView.findViewById(R.id.cbCompletada)
        val btnEditar: Button = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = tareas[position]

        holder.tvTitulo.text = tarea.titulo
        holder.tvDescripcion.text = tarea.descripcion
        holder.tvFecha.text = tarea.fechaCreacion
        holder.cbCompletada.isChecked = tarea.completada

        if (tarea.completada) {
            holder.tvTitulo.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
            holder.tvDescripcion.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
            holder.tvTitulo.paintFlags = android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTitulo.setTextColor(holder.itemView.context.getColor(R.color.black))
            holder.tvDescripcion.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
            holder.tvTitulo.paintFlags = 0
        }

        holder.cbCompletada.setOnCheckedChangeListener { _, isChecked ->
            onTareaCompletada(tarea, isChecked)
        }

        holder.btnEditar.setOnClickListener {
            onEditarTarea(tarea)
        }

        holder.btnEliminar.setOnClickListener {
            onEliminarTarea(tarea)
        }
    }

    override fun getItemCount(): Int = tareas.size

    fun actualizarTareas(nuevasTareas: List<Tarea>) {
        tareas = nuevasTareas
        notifyDataSetChanged()
    }
}