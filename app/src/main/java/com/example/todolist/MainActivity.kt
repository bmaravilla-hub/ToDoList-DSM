package com.example.todolist

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todoappfirebase.TareaAdapter
import com.example.todolist.AgregarTareaActivity
import com.example.todolist.LoginActivity
import com.example.todolist.R
import com.example.todolist.model.Tarea
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var tvWelcome: TextView
    private lateinit var rvTareas: RecyclerView
    private lateinit var fabAgregarTarea: FloatingActionButton
    private lateinit var database: FirebaseDatabase
    private lateinit var tareasRef: DatabaseReference
    private lateinit var tareaAdapter: TareaAdapter

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById(R.id.toolbar))
        auth = Firebase.auth
        database = FirebaseDatabase.getInstance()

        // Inicializar vistas
        tvWelcome = findViewById(R.id.tvWelcome)
        rvTareas = findViewById(R.id.rvTareas)
        fabAgregarTarea = findViewById(R.id.fabAgregarTarea)


        rvTareas.layoutManager = LinearLayoutManager(this)
        tareaAdapter = TareaAdapter(
            emptyList(),
            onTareaCompletada = { tarea, completada -> marcarTareaCompletada(tarea, completada) },
            onEditarTarea = { tarea -> editarTarea(tarea) },
            onEliminarTarea = { tarea -> eliminarTarea(tarea) }
        )
        rvTareas.adapter = tareaAdapter

        // Configurar usuario y cargar tareas
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val nombreUsuario = currentUser.email?.substringBefore("@") ?: "Usuario"
            tvWelcome.text = "Bienvenida, $nombreUsuario"

            tareasRef = database.getReference("tareas").child(currentUser.uid)
            cargarTareas()
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        fabAgregarTarea.setOnClickListener {
            val intent = Intent(this, AgregarTareaActivity::class.java)
            startActivity(intent)
        }
    }

    private fun cargarTareas() {
        tareasRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tareasList = mutableListOf<Tarea>()
                for (tareaSnapshot in snapshot.children) {
                    val tarea = tareaSnapshot.getValue(Tarea::class.java)
                    tarea?.let {
                        tareasList.add(it.copy(id = tareaSnapshot.key ?: ""))
                    }
                }
                tareasList.sortByDescending { it.fechaCreacion }
                tareaAdapter.actualizarTareas(tareasList)

                if (tareasList.isEmpty()) {
                    Toast.makeText(this@MainActivity, "No hay tareas. Presiona + para agregar una.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error al cargar tareas", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun marcarTareaCompletada(tarea: Tarea, completada: Boolean) {
        val tareaActualizada = tarea.copy(completada = completada)
        tareasRef.child(tarea.id).setValue(tareaActualizada)
    }

    private fun editarTarea(tarea: Tarea) {
        val intent = Intent(this, AgregarTareaActivity::class.java).apply {
            putExtra("tarea_id", tarea.id)
            putExtra("tarea_titulo", tarea.titulo)
            putExtra("tarea_descripcion", tarea.descripcion)
            putExtra("tarea_completada", tarea.completada)
        }
        startActivity(intent)
    }

    private fun eliminarTarea(tarea: Tarea) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Tarea")
            .setMessage("¿Estás seguro de que quieres eliminar esta tarea?")
            .setPositiveButton("Eliminar") { dialog, _ ->
                tareasRef.child(tarea.id).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error al eliminar tarea", Toast.LENGTH_SHORT).show()
                    }
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sign_out -> {
                auth.signOut()
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        cargarTareas()
    }
}