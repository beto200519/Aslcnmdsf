package com.example.proyecto.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto.R
import com.example.proyecto.models.LoginRequest
import com.example.proyecto.network.ApiClient
import com.example.proyecto.utils.SharedPreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class LoginActivity : AppCompatActivity() {

    // ==========================================
    // 1. DECLARACIÓN DE VARIABLES
    // ==========================================
    private lateinit var etUsuario: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnAcceder: Button
    private lateinit var tvRegistrarse: TextView
    private lateinit var prefs: SharedPreferencesManager

    // ==========================================
    // 2. CREACIÓN DE LA ACTIVIDAD
    // ==========================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inicializar vistas
        etUsuario = findViewById(R.id.ctUsuario)
        etPassword = findViewById(R.id.ctPassword)
        btnAcceder = findViewById(R.id.btnAcceder)
        tvRegistrarse = findViewById(R.id.tvRegistrarse)
        prefs = SharedPreferencesManager(this)

        // Verificar si el usuario ya tiene sesión activa
        if (prefs.isLoggedIn()) {
            startActivity(Intent(this, Principal::class.java))
            finish()
        }

        // Si viene de la pantalla de registro, prellenar el usuario
        if (intent.hasExtra("usuario")) {
            val usuario = intent.getStringExtra("usuario")
            etUsuario.setText(usuario)
        }

        // Evento del botón ACCEDER
        btnAcceder.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Validar campos vacíos
            if (usuario.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            realizarLogin(usuario, password)
        }

        // Evento del botón REGISTRARSE
        tvRegistrarse.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    // ==========================================
    // 3. REALIZAR LOGIN
    // ==========================================
    private fun realizarLogin(username: String, password: String) {
        // Deshabilitar botón mientras se procesa
        btnAcceder.isEnabled = false
        btnAcceder.text = "Cargando..."

        // Ejecutar en un hilo secundario (IO)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Crear objeto con las credenciales
                val request = LoginRequest(
                    UserName = username,
                    Password = password
                )

                // Enviar petición a la API
                val response = ApiClient.apiService.login(request).execute()

                // Procesar respuesta en el hilo principal
                withContext(Dispatchers.Main) {
                    // Restaurar estado del botón
                    btnAcceder.isEnabled = true
                    btnAcceder.text = "ACCEDER"

                    // Verificar si el login fue exitoso
                    if (response.isSuccessful && response.body() != null) {
                        // Guardar el token y el nombre de usuario
                        val token = response.body()!!.token
                        prefs.saveToken(token)
                        prefs.saveUsername(username)

                        // Mostrar mensaje de bienvenida
                        Toast.makeText(
                            this@LoginActivity,
                            "¡Bienvenido $username!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Redirigir a la pantalla principal
                        startActivity(Intent(this@LoginActivity, Principal::class.java))
                        finish()
                    } else {
                        // Mostrar mensaje de error según el código HTTP
                        val errorMsg = when (response.code()) {
                            401 -> "Credenciales incorrectas"
                            404 -> "Servidor no encontrado"
                            500 -> "Error interno del servidor"
                            else -> "Error: ${response.code()}"
                        }

                        Toast.makeText(
                            this@LoginActivity,
                            errorMsg,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: IOException) {
                // Error de conexión
                withContext(Dispatchers.Main) {
                    btnAcceder.isEnabled = true
                    btnAcceder.text = "ACCEDER"
                    Toast.makeText(
                        this@LoginActivity,
                        "Error de red: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: HttpException) {
                // Error del servidor
                withContext(Dispatchers.Main) {
                    btnAcceder.isEnabled = true
                    btnAcceder.text = "ACCEDER"
                    Toast.makeText(
                        this@LoginActivity,
                        "Error del servidor: ${e.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                // Error general
                withContext(Dispatchers.Main) {
                    btnAcceder.isEnabled = true
                    btnAcceder.text = "ACCEDER"
                    Toast.makeText(
                        this@LoginActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}