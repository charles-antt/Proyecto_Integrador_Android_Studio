package com.utxicotepec.proyecto_integrador_android_studio

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.utxicotepec.proyecto_integrador_android_studio.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: UserDatabaseHelper
    private var selectedRole: String = "APRENDIENTE"
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = UserDatabaseHelper(this)

        setupRoleSelector()
        setupPasswordToggles()
        setupActions()
    }

    private fun setupRoleSelector() {
        // Aprendiente queda seleccionado al abrir el formulario.
        selectRole(isLearnerSelected = true)

        // Se puede seleccionar tocando cualquier parte de cada tarjeta.
        binding.cardLearner.setOnClickListener {
            selectRole(isLearnerSelected = true)
        }
        binding.cardInstructor.setOnClickListener {
            selectRole(isLearnerSelected = false)
        }

        // Los círculos también son controles seleccionables.
        binding.rbLearner.setOnClickListener {
            selectRole(isLearnerSelected = true)
        }
        binding.rbInstructor.setOnClickListener {
            selectRole(isLearnerSelected = false)
        }
    }

    private fun selectRole(isLearnerSelected: Boolean) {
        selectedRole = if (isLearnerSelected) "APRENDIENTE" else "INSTRUCTOR"
        updateRoleUi(isLearnerSelected)
    }

    private fun updateRoleUi(isLearnerSelected: Boolean) {
        val teal = ContextCompat.getColor(this, R.color.teal_selected)
        val grayHint = ContextCompat.getColor(this, R.color.text_hint)
        val graySec = ContextCompat.getColor(this, R.color.text_secondary)

        if (isLearnerSelected) {
            binding.cardLearner.setBackgroundResource(R.drawable.bg_role_card_selected)
            binding.cardInstructor.setBackgroundResource(R.drawable.bg_role_card_unselected)

            binding.rbLearner.isChecked = true
            binding.rbInstructor.isChecked = false

            binding.rbLearner.buttonTintList = ColorStateList.valueOf(teal)
            binding.rbInstructor.buttonTintList = ColorStateList.valueOf(grayHint)

            binding.ivLearnerIcon.imageTintList = ColorStateList.valueOf(teal)
            binding.ivInstructorIcon.imageTintList = ColorStateList.valueOf(graySec)
        } else {
            binding.cardLearner.setBackgroundResource(R.drawable.bg_role_card_unselected)
            binding.cardInstructor.setBackgroundResource(R.drawable.bg_role_card_selected)

            binding.rbLearner.isChecked = false
            binding.rbInstructor.isChecked = true

            binding.rbLearner.buttonTintList = ColorStateList.valueOf(grayHint)
            binding.rbInstructor.buttonTintList = ColorStateList.valueOf(teal)

            binding.ivLearnerIcon.imageTintList = ColorStateList.valueOf(graySec)
            binding.ivInstructorIcon.imageTintList = ColorStateList.valueOf(teal)
        }
    }

    private fun setupPasswordToggles() {
        binding.btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            togglePasswordField(binding.etPassword, binding.btnTogglePassword, isPasswordVisible)
        }

        binding.btnToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            togglePasswordField(
                binding.etConfirmPassword,
                binding.btnToggleConfirmPassword,
                isConfirmPasswordVisible
            )
        }
    }

    private fun togglePasswordField(editText: EditText, button: ImageButton, visible: Boolean) {
        val cursorPosition = editText.selectionEnd
        if (visible) {
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            button.setImageResource(R.drawable.ic_visibility_off)
        } else {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            button.setImageResource(R.drawable.ic_visibility)
        }
        editText.setSelection(cursorPosition.coerceAtLeast(0))
    }

    private fun setupActions() {
        binding.btnCreateAccount.setOnClickListener {
            if (validateForm()) {
                val fullName = binding.etFullName.text.toString().trim()
                val email = binding.etEmail.text.toString().trim()
                val username = binding.etUsername.text.toString().trim()
                val password = binding.etPassword.text.toString()

                if (dbHelper.emailExists(email)) {
                    binding.etEmail.error = "Este correo ya está registrado"
                    binding.etEmail.requestFocus()
                    return@setOnClickListener
                }

                val success = dbHelper.addUser(fullName, email, username, password, selectedRole)
                if (success) {
                    val roleLabel = if (selectedRole == "APRENDIENTE") {
                        getString(R.string.role_learner_title)
                    } else {
                        getString(R.string.role_instructor_title)
                    }

                    Toast.makeText(
                        this,
                        "Cuenta creada exitosamente como $roleLabel",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = if (selectedRole == "INSTRUCTOR") {
                        Intent(this, MainActivity::class.java)
                    } else {
                        Intent(this, InicioAprendienteActivity::class.java)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Error al registrar usuario en la base de datos", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun validateForm(): Boolean {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        if (fullName.isEmpty()) {
            binding.etFullName.error = getString(R.string.error_empty_name)
            binding.etFullName.requestFocus()
            return false
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = getString(R.string.error_invalid_email)
            binding.etEmail.requestFocus()
            return false
        }
        if (username.isEmpty()) {
            binding.etUsername.error = getString(R.string.error_empty_username)
            binding.etUsername.requestFocus()
            return false
        }
        if (password.length < 6) {
            binding.etPassword.error = getString(R.string.error_short_password)
            binding.etPassword.requestFocus()
            return false
        }
        if (confirmPassword != password) {
            binding.etConfirmPassword.error = getString(R.string.error_password_mismatch)
            binding.etConfirmPassword.requestFocus()
            return false
        }
        return true
    }
}
