package com.utxicotepec.proyecto_integrador_android_studio

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView

class PerfilAprendienteActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var tvDisplayUsername: TextView
    private lateinit var ivProfileAvatar: ShapeableImageView
    private lateinit var ivTopAvatar: ShapeableImageView

    // Selector de imagen moderno compatible con SDK 24+
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            ivProfileAvatar.setImageURI(it)
            ivTopAvatar.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfilaprendiente)

        // Configurar iconos oscuros en la barra de estado blanca y claros en la barra inferior azul
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true
        insetsController.isAppearanceLightNavigationBars = false
        val topBar = findViewById<View>(R.id.topBar)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        val topBarBasePaddingTop = topBar.paddingTop
        val bottomNavBasePaddingBottom = bottomNav.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            topBar.updatePadding(top = topBarBasePaddingTop + systemBars.top)
            bottomNav.updatePadding(bottom = bottomNavBasePaddingBottom + systemBars.bottom)
            insets
        }

        // Inicializar vistas
        etFullName = findViewById(R.id.etFullName)
        etUsername = findViewById(R.id.etUsername)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        tvDisplayUsername = findViewById(R.id.tvDisplayUsername)
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar)
        ivTopAvatar = findViewById(R.id.ivTopAvatar)

        // Colorear los asteriscos (*) de las etiquetas como en el diseño
        styleRequiredLabel(findViewById(R.id.lblFullName))
        styleRequiredLabel(findViewById(R.id.lblUsername))
        styleRequiredLabel(findViewById(R.id.lblEmail))
        styleRequiredLabel(findViewById(R.id.lblPhone))

        val btnEdit = findViewById<MaterialButton>(R.id.btnEdit)
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val btnChangePhoto = findViewById<ImageButton>(R.id.btnChangePhoto)

        // Habilitar campos al pulsar "Editar"
        btnEdit.setOnClickListener {
            setFieldsEnabled(true)
            etFullName.requestFocus()
            Toast.makeText(this, "Modo edición activado", Toast.LENGTH_SHORT).show()
        }

        // Guardar y bloquear campos al pulsar "Guardar"
        btnSave.setOnClickListener {
            if (validateFields()) {
                val updatedUsername = etUsername.text.toString().trim()
                if (updatedUsername.isNotEmpty()) {
                    tvDisplayUsername.text = updatedUsername
                }
                setFieldsEnabled(false)
                Toast.makeText(this, "Información guardada correctamente", Toast.LENGTH_SHORT).show()
            }
        }

        // Cambiar foto de perfil
        btnChangePhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Cerrar sesión
        btnLogout.setOnClickListener {
            Toast.makeText(this, "Cerrando sesión...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Navegación inferior
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, InicioAprendienteActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_explore -> {
                    Toast.makeText(this, "Explorar", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_learning -> {
                    Toast.makeText(this, "Aprendizaje", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_courses -> {
                    Toast.makeText(this, "Cursos", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun styleRequiredLabel(label: TextView) {
        val text = label.text.toString()
        val starIndex = text.indexOf('*')
        if (starIndex >= 0) {
            val spannable = SpannableString(text)
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#6366F1")),
                starIndex,
                starIndex + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            label.text = spannable
        }
    }

    private fun setFieldsEnabled(enabled: Boolean) {
        etFullName.isEnabled = enabled
        etUsername.isEnabled = enabled
        etEmail.isEnabled = enabled
        etPhone.isEnabled = enabled
    }

    private fun validateFields(): Boolean {
        val inputs = listOf(etFullName, etUsername, etEmail, etPhone)
        for (input in inputs) {
            if (input.text.toString().trim().isEmpty()) {
                input.error = "Este campo es obligatorio"
                input.requestFocus()
                return false
            }
        }
        return true
    }
}
