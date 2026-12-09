package com.utxicotepec.proyecto_integrador_android_studio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContinueLearningAdapter(private val courses: List<CourseProgress>) :
    RecyclerView.Adapter<ContinueLearningAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivCourse: ImageView = view.findViewById(R.id.ivCourseThumb)
        val tvTitle: TextView = view.findViewById(R.id.tvCourseTitle)
        val tvInstructor: TextView = view.findViewById(R.id.tvInstructor)
        val pbCourseProgress: ProgressBar = view.findViewById(R.id.pbCourseProgress)
        val tvPercent: TextView = view.findViewById(R.id.tvPercent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_continue_learning, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = courses[position]
        holder.tvTitle.text = item.title
        holder.tvInstructor.text = item.instructor
        holder.ivCourse.setImageResource(item.imageRes)
        holder.pbCourseProgress.progress = item.progress
        holder.tvPercent.text = "${item.progress}%"
    }

    override fun getItemCount() = courses.size
}