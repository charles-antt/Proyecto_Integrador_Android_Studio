package com.utxicotepec.proyecto_integrador_android_studio

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
class InicioAprendienteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicioaprendiente)

        // 1. Configurar lista horizontal "Continúa aprendiendo"
        val rvContinue = findViewById<RecyclerView>(R.id.rvContinueLearning)
        rvContinue.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val continueList = listOf(
            CourseProgress("Herbolaria Ancestral", "Maria Lopez", 75, R.drawable.sample_herbolaria),
            CourseProgress("Tejido en telar de cintura", "Juana Perez", 60, R.drawable.sample_tejido)
        )
        rvContinue.adapter = ContinueLearningAdapter(continueList)

        // 2. Configurar cuadrícula 2x2 "Recomendado para ti"
        val rvRecommended = findViewById<RecyclerView>(R.id.rvRecommended)
        rvRecommended.layoutManager = GridLayoutManager(this, 2)
        val recommendedList = listOf(
            RecommendedCourse("Cocina tradicional", "Pablo Hernandez", R.drawable.sample_cocina),
            RecommendedCourse("Medicina tradicional", "María Lopez", R.drawable.sample_medicina),
            RecommendedCourse("Arte popular mexicano", "Carlos Ramirez", R.drawable.sample_arte),
            RecommendedCourse("Alfareria Ancestral", "Juana Bautista", R.drawable.sample_alfareria)
        )
        rvRecommended.adapter = RecommendedAdapter(recommendedList)

        // 3. Configurar BottomNavigationView
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_inicio
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> true
                R.id.nav_explorar -> { /* Navegar a Explorar */ true }
                R.id.nav_aprendizaje -> { /* Navegar a Aprendizaje */ true }
                R.id.nav_cursos -> { /* Navegar a Cursos */ true }
                else -> false
            }
        }
    }
}