package com.utxicotepec.proyecto_integrador_android_studio

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.utxicotepec.proyecto_integrador_android_studio.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: UserDatabaseHelper
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = UserDatabaseHelper(this)

        setupPasswordToggle()
        setupActions()
    }

    private fun setupPasswordToggle() {
        binding.btnToggleLoginPassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            val cursorPos = binding.etLoginPassword.selectionEnd

            if (isPasswordVisible) {
                binding.etLoginPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
                binding.btnToggleLoginPassword.setImageResource(R.drawable.ic_visibility_off)
            } else {
                binding.etLoginPassword.transformationMethod =
                    PasswordTransformationMethod.getInstance()
                binding.btnToggleLoginPassword.setImageResource(R.drawable.ic_visibility)
            }

            binding.etLoginPassword.setSelection(cursorPos.coerceAtLeast(0))
        }
    }

    private fun setupActions() {
        binding.btnLogin.setOnClickListener {
            if (validateLogin()) {
                val emailOrUser = binding.etLoginEmail.text.toString().trim()
                val password = binding.etLoginPassword.text.toString()

                val user = dbHelper.authenticateUser(emailOrUser, password)
                if (user != null) {
                    Toast.makeText(
                        this,
                        "¡Bienvenido, ${user.fullName}!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = if (user.role == "INSTRUCTOR") {
                        Intent(this, MainActivity::class.java)
                    } else {
                        Intent(this, InicioAprendienteActivity::class.java)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Credenciales incorrectas.\nCuentas de prueba:\n- Aprendiente: aprendiente@inspirat.com / 123456\n- Instructor: instructor@inspirat.com / 123456",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(
                this,
                getString(R.string.login_forgot_password),
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validateLogin(): Boolean {
        val email = binding.etLoginEmail.text.toString().trim()
        val password = binding.etLoginPassword.text.toString()

        if (email.isEmpty()) {
            binding.etLoginEmail.error = getString(R.string.error_invalid_email)
            binding.etLoginEmail.requestFocus()
            return false
        }

        if (password.isEmpty()) {
            binding.etLoginPassword.error = getString(R.string.error_empty_password)
            binding.etLoginPassword.requestFocus()
            return false
        }

        return true
    }
}
