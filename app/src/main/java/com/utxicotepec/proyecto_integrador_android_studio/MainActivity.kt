package com.utxicotepec.proyecto_integrador_android_studio

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var container: FrameLayout
    private var isEditModeEnabled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        container = findViewById(R.id.container)

        ViewCompat.setOnApplyWindowInsetsListener(container) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Cargar por defecto la pantalla de contenido del instructor
        showContentScreen()
    }

    private fun showContentScreen() {
        container.removeAllViews()
        val view = LayoutInflater.from(this).inflate(R.layout.item_instructor_content, container, false)
        container.addView(view)

        // Configurar valores por defecto en los contadores
        view.findViewById<TextView>(R.id.tvPublishedCoursesCount)?.text = "03"
        view.findViewById<TextView>(R.id.tvStudentsCount)?.text = "45"
        view.findViewById<TextView>(R.id.tvCertifiedStudentsCount)?.text = "38"
        view.findViewById<TextView>(R.id.tvLearningHoursCount)?.text = "120"

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav?.selectedItemId = R.id.nav_content

        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_profile -> {
                    showProfileScreen()
                    true
                }
                R.id.nav_home, R.id.nav_content -> {
                    true
                }
                R.id.nav_notifications -> {
                    Toast.makeText(this, getString(R.string.nav_notifications), Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun showProfileScreen() {
        container.removeAllViews()
        val view = LayoutInflater.from(this).inflate(R.layout.activity_profile_instructor, container, false)
        container.addView(view)

        val etFullName = view.findViewById<EditText>(R.id.etFullName)
        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val etBiography = view.findViewById<EditText>(R.id.etBiography)
        val etPersonalPhrase = view.findViewById<EditText>(R.id.etPersonalPhrase)

        val tvBiographyCounter = view.findViewById<TextView>(R.id.tvBiographyCounter)
        val tvPhraseCounter = view.findViewById<TextView>(R.id.tvPhraseCounter)
        val tvDisplayUsername = view.findViewById<TextView>(R.id.tvDisplayUsername)

        val btnEdit = view.findViewById<MaterialButton>(R.id.btnEdit)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSave)
        val btnLogout = view.findViewById<MaterialButton>(R.id.btnLogout)
        val btnChangePhoto = view.findViewById<ImageButton>(R.id.btnChangePhoto)

        val editableFields = listOf(etFullName, etUsername, etEmail, etPhone, etBiography, etPersonalPhrase)

        // Valores por defecto
        if (etFullName.text.isNullOrEmpty()) etFullName.setText("Juan Pérez")
        if (etUsername.text.isNullOrEmpty()) etUsername.setText("juan_instructor")
        if (etEmail.text.isNullOrEmpty()) etEmail.setText("juan.perez@example.com")
        if (etPhone.text.isNullOrEmpty()) etPhone.setText("555-1234567")
        if (etBiography.text.isNullOrEmpty()) etBiography.setText("Instructor apasionado con más de 10 años de experiencia en tejidos y bordados tradicionales.")
        if (etPersonalPhrase.text.isNullOrEmpty()) etPersonalPhrase.setText("El arte transmite la esencia del alma.")

        tvDisplayUsername.text = etUsername.text.toString()
        tvBiographyCounter.text = getString(R.string.counter_format, etBiography.text.length, 5000)
        tvPhraseCounter.text = getString(R.string.counter_format, etPersonalPhrase.text.length, 100)

        // TextWatcher para contadores
        etBiography.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tvBiographyCounter.text = getString(R.string.counter_format, s?.length ?: 0, 5000)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        etPersonalPhrase.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tvPhraseCounter.text = getString(R.string.counter_format, s?.length ?: 0, 100)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        fun setEditMode(enabled: Boolean) {
            isEditModeEnabled = enabled
            editableFields.forEach { it.isEnabled = enabled }
            btnSave.isEnabled = enabled
        }

        setEditMode(isEditModeEnabled)

        btnEdit.setOnClickListener {
            setEditMode(!isEditModeEnabled)
            if (isEditModeEnabled) {
                Toast.makeText(this, getString(R.string.msg_edit_mode_enabled), Toast.LENGTH_SHORT).show()
                etFullName.requestFocus()
            }
        }

        btnSave.setOnClickListener {
            var isValid = true
            editableFields.forEach { field ->
                if (field.text.isNullOrBlank()) {
                    field.error = getString(R.string.error_required_field)
                    isValid = false
                }
            }

            if (isValid) {
                tvDisplayUsername.text = etUsername.text.toString()
                setEditMode(false)
                Toast.makeText(this, getString(R.string.msg_info_saved), Toast.LENGTH_SHORT).show()
            }
        }

        btnLogout.setOnClickListener {
            Toast.makeText(this, getString(R.string.msg_logging_out), Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        btnChangePhoto?.setOnClickListener {
            Toast.makeText(this, getString(R.string.cd_change_profile_photo), Toast.LENGTH_SHORT).show()
        }

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav?.selectedItemId = R.id.nav_profile

        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home, R.id.nav_content -> {
                    showContentScreen()
                    true
                }
                R.id.nav_profile -> {
                    true
                }
                R.id.nav_notifications -> {
                    Toast.makeText(this, getString(R.string.nav_notifications), Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }
}
