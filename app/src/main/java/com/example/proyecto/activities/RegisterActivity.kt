package com.example.proyecto.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto.R
import com.example.proyecto.models.User
import com.example.proyecto.network.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class RegisterActivity : AppCompatActivity() {


    // 1. DECLARACIÓN DE VARIABLES
    private lateinit var etUsuario: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegistrar: Button
    private lateinit var tvVolverLogin: TextView

    // 2. CREACIÓN DE LA ACTIVIDAD
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Inicializar vistas
        etUsuario = findViewById(R.id.etRegisterUsuario)
        etPassword = findViewById(R.id.etRegisterPassword)
        etConfirmPassword = findViewById(R.id.etRegisterConfirmPassword)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        tvVolverLogin = findViewById(R.id.tvVolverLogin)

        // Configurar eventos de los botones
        btnRegistrar.setOnClickListener {
            registrarUsuario()
        }

        tvVolverLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    // 3. REGISTRAR USUARIO
    private fun registrarUsuario() {
        // Obtener datos del formulario
        val usuario = etUsuario.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // 3.1 VALIDACIONES DEL FORMULARIO
        // Validar usuario no vacío
        if (usuario.isEmpty()) {
            etUsuario.error = "El usuario es requerido"
            etUsuario.requestFocus()
            return
        }

        // Validar longitud mínima del usuario
        if (usuario.length < 3) {
            etUsuario.error = "El usuario debe tener al menos 3 caracteres"
            etUsuario.requestFocus()
            return
        }

        // Validar contraseña no vacía
        if (password.isEmpty()) {
            etPassword.error = "La contraseña es requerida"
            etPassword.requestFocus()
            return
        }

        // Validar longitud mínima de la contraseña
        if (password.length < 4) {
            etPassword.error = "La contraseña debe tener al menos 4 caracteres"
            etPassword.requestFocus()
            return
        }

        // Validar que las contraseñas coincidan
        if (password != confirmPassword) {
            etConfirmPassword.error = "Las contraseñas no coinciden"
            etConfirmPassword.requestFocus()
            return
        }

        // Deshabilitar botón mientras se procesa
        btnRegistrar.isEnabled = false
        btnRegistrar.text = "Registrando..."

        // 3.2 ENVIAR PETICIÓN A LA API
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Crear objeto User
                val user = User(
                    UserName = usuario,
                    Password = password
                )

                // Ejecutar petición a la API
                val response = ApiClient.apiService.createUser(user).execute()

                // Procesar respuesta en el hilo principal
                withContext(Dispatchers.Main) {
                    // Restaurar estado del botón
                    btnRegistrar.isEnabled = true
                    btnRegistrar.text = "REGISTRARSE"

                    // Verificar si la respuesta fue exitosa
                    if (response.isSuccessful) {
                        // Mostrar mensaje de éxito
                        Toast.makeText(
                            this@RegisterActivity,
                            "✅ ¡Usuario creado exitosamente!",
                            Toast.LENGTH_LONG
                        ).show()

                        // Ir al Login con el usuario prellenado
                        val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                        intent.putExtra("usuario", usuario)
                        startActivity(intent)
                        finish()
                    } else {
                        // Mostrar mensaje de error según el código HTTP
                        when (response.code()) {
                            400 -> Toast.makeText(
                                this@RegisterActivity,
                                "❌ El usuario ya existe",
                                Toast.LENGTH_SHORT
                            ).show()
                            500 -> Toast.makeText(
                                this@RegisterActivity,
                                "❌ Error del servidor",
                                Toast.LENGTH_SHORT
                            ).show()
                            else -> Toast.makeText(
                                this@RegisterActivity,
                                "❌ Error al registrar: ${response.code()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (e: IOException) {
                // Error de conexión
                withContext(Dispatchers.Main) {
                    btnRegistrar.isEnabled = true
                    btnRegistrar.text = "REGISTRARSE"
                    Toast.makeText(
                        this@RegisterActivity,
                        "❌ Error de red: Verifica tu conexión",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: HttpException) {
                // Error del servidor
                withContext(Dispatchers.Main) {
                    btnRegistrar.isEnabled = true
                    btnRegistrar.text = "REGISTRARSE"
                    Toast.makeText(
                        this@RegisterActivity,
                        "❌ Error del servidor: ${e.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                // Error general
                withContext(Dispatchers.Main) {
                    btnRegistrar.isEnabled = true
                    btnRegistrar.text = "REGISTRARSE"
                    Toast.makeText(
                        this@RegisterActivity,
                        "❌ Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}