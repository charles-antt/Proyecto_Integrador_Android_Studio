package com.utxicotepec.proyecto_integrador_android_studio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class RecommendedAdapter(private val courses: List<RecommendedCourse>) :
    RecyclerView.Adapter<RecommendedAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivCourse: ImageView = view.findViewById(R.id.ivRecCourse)
        val tvTitle: TextView = view.findViewById(R.id.tvRecTitle)
        val tvInstructor: TextView = view.findViewById(R.id.tvRecInstructor)
        val btnEnroll: MaterialButton = view.findViewById(R.id.btnEnroll)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recommended_course, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val course = courses[position]
        holder.tvTitle.text = course.title
        holder.tvInstructor.text = course.instructor
        holder.ivCourse.setImageResource(course.imageRes)

        holder.btnEnroll.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Inscrito en ${course.title}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount() = courses.size
}