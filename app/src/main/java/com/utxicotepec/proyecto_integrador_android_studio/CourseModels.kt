package com.utxicotepec.proyecto_integrador_android_studio

data class CourseProgress(
    val title: String,
    val instructor: String,
    val progress: Int,
    val imageRes: Int
)

data class RecommendedCourse(
    val title: String,
    val instructor: String,
    val imageRes: Int
)