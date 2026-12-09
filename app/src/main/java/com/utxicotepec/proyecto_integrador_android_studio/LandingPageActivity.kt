package com.utxicotepec.proyecto_integrador_android_studio

import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlin.math.abs

class LandingPageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_landingpage)

        // Mantiene el ajuste seguro para la barra de navegación inferior
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        configurarTituloMulticolor()
        configurarNavegacion()
        configurarCarruselOferta()
    }

    private fun configurarTituloMulticolor() {
        val tvHeroTitle = findViewById<TextView>(R.id.tvHeroTitle)
        val textoCompleto = "Aprende comparte y\npreserva nuestros\nsaberes ancestrales"
        val spannable = SpannableString(textoCompleto)

        val inicioComparte = textoCompleto.indexOf("comparte")
        val finComparte = inicioComparte + "comparte".length
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.brand_purple)),
            inicioComparte,
            finComparte,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        val inicioPreserva = textoCompleto.indexOf("preserva")
        val finPreserva = inicioPreserva + "preserva".length
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.brand_teal)),
            inicioPreserva,
            finPreserva,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        tvHeroTitle.text = spannable
    }

    private fun configurarNavegacion() {
        findViewById<MaterialButton>(R.id.btnIniciarSesion).setOnClickListener {
            Toast.makeText(this, "Abriendo Iniciar Sesión...", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialCardView>(R.id.cardAgricultura).setOnClickListener {
            Toast.makeText(this, "Explorando: Agricultura", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialCardView>(R.id.cardArtesanias).setOnClickListener {
            Toast.makeText(this, "Explorando: Artesanías", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialCardView>(R.id.cardMedicina).setOnClickListener {
            Toast.makeText(this, "Explorando: Medicina tradicional", Toast.LENGTH_SHORT).show()
        }
    }

    // --- NUEVO APARTADO PARA EL CARRUSEL ---
    private fun configurarCarruselOferta() {
        val cardAgricultura = findViewById<MaterialCardView>(R.id.cardAgricultura)
        val cardArtesanias = findViewById<MaterialCardView>(R.id.cardArtesanias)
        val cardMedicina = findViewById<MaterialCardView>(R.id.cardMedicina)
        val tarjetas = listOf(cardAgricultura, cardArtesanias, cardMedicina)

        // Obtiene el HorizontalScrollView que envuelve al contenedor de las tarjetas
        val contenedorTarjetas = cardAgricultura.parent as? ViewGroup ?: return
        val scrollCarrusel = contenedorTarjetas.parent as? HorizontalScrollView ?: return

        val actualizarEscalaTarjetas = {
            val centroPantalla = scrollCarrusel.width / 2f
            for (card in tarjetas) {
                val centroCard = (card.left + card.right) / 2f - scrollCarrusel.scrollX
                val distancia = abs(centroPantalla - centroCard)
                val factor = (1f - (distancia / scrollCarrusel.width)).coerceIn(0f, 1f)

                // La tarjeta del centro crece hasta 1.12x y las laterales quedan en 0.90x
                val escala = 0.90f + (0.22f * factor)
                card.scaleX = escala
                card.scaleY = escala
            }
        }

        // Actualiza el tamaño dinámicamente al deslizar
        scrollCarrusel.viewTreeObserver.addOnScrollChangedListener {
            actualizarEscalaTarjetas()
        }

        // Inicia centrado en la tarjeta de en medio (Artesanías) como en tu imagen
        scrollCarrusel.post {
            val scrollXInicial = cardArtesanias.left - (scrollCarrusel.width / 2) + (cardArtesanias.width / 2)
            scrollCarrusel.scrollTo(scrollXInicial, 0)
            actualizarEscalaTarjetas()
        }
    }
}
