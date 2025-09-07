package com.example.todolist

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.todolist.model.Tarea
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AgregarTareaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var tareasRef: DatabaseReference
    private lateinit var etTitulo: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnCancelar: Button

    private var esEdicion: Boolean = false
    private var tareaId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_tarea)

        auth = Firebase.auth
        database = FirebaseDatabase.getInstance()


        etTitulo = findViewById(R.id.etTitulo)
        etDescripcion = findViewById(R.id.etDescripcion)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCancelar = findViewById(R.id.btnCancelar)

        // Verificar si es edición o creación
        esEdicion = intent.hasExtra("tarea_id")
        if (esEdicion) {
            tareaId = intent.getStringExtra("tarea_id") ?: ""
            val titulo = intent.getStringExtra("tarea_titulo") ?: ""
            val descripcion = intent.getStringExtra("tarea_descripcion") ?: ""

            etTitulo.setText(titulo)
            etDescripcion.setText(descripcion)

            btnGuardar.text = "Actualizar"
        }

        val currentUser = auth.currentUser
        currentUser?.uid?.let { userId ->
            tareasRef = database.getReference("tareas").child(userId)
        }

        btnGuardar.setOnClickListener {
            val titulo = etTitulo.text.toString().trim()
            val descripcion = etDescripcion.text.toString().trim()

            if (validarDatos(titulo)) {
                guardarTarea(titulo, descripcion)
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun validarDatos(titulo: String): Boolean {
        if (titulo.isEmpty()) {
            etTitulo.error = "El título es obligatorio"
            return false
        }

        if (titulo.length < 3) {
            etTitulo.error = "El título debe tener al menos 3 caracteres"
            return false
        }

        if (titulo.length > 100) {
            etTitulo.error = "El título no puede exceder 100 caracteres"
            return false
        }

        val descripcion = etDescripcion.text.toString().trim()
        if (descripcion.length > 500) {
            etDescripcion.error = "La descripción no puede exceder 500 caracteres"
            return false
        }

        return true
    }

    private fun guardarTarea(titulo: String, descripcion: String) {
        val currentUser = auth.currentUser
        currentUser?.uid?.let { userId ->
            val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

            // Si es edición, usar el ID existente, sino crear uno nuevo
            val id = if (esEdicion) tareaId else UUID.randomUUID().toString()

            // Obtener el estado actual (si es edición) o false si es nueva
            val completada = if (esEdicion) {
                intent.getBooleanExtra("tarea_completada", false)
            } else {
                false
            }

            // Obtener la fecha original si es edición, sino usar la fecha actual
            val fechaCreacion = if (esEdicion) {
                intent.getStringExtra("tarea_fecha") ?: fechaActual
            } else {
                fechaActual
            }

            val tarea = Tarea(
                id = id,
                titulo = titulo,
                descripcion = descripcion,
                completada = completada,
                fechaCreacion = fechaCreacion
            )

            tareasRef.child(id).setValue(tarea)
                .addOnSuccessListener {
                    val mensaje = if (esEdicion) "Tarea actualizada" else "Tarea guardada"
                    Toast.makeText(this, "$mensaje exitosamente", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(this, "Error al guardar la tarea: ${error.message}", Toast.LENGTH_SHORT).show()
                }
        } ?: run {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}