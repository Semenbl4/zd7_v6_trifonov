package com.example.zd7_v6_trifonov.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v6_trifonov.R
import com.example.zd7_v6_trifonov.data.StudentEntity
import com.squareup.picasso.Picasso

class StudentAdapter(
    private val onStudentClick: (StudentEntity) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    private var studentsList = emptyList<StudentEntity>()

    fun setData(newStudents: List<StudentEntity>) {
        this.studentsList = newStudents
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student_card, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val currentStudent = studentsList[position]
        holder.bind(currentStudent, onStudentClick)
    }

    override fun getItemCount(): Int = studentsList.size

    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTv: TextView = itemView.findViewById(R.id.student_name)
        private val detailsTv: TextView = itemView.findViewById(R.id.student_details)
        private val avatarIv: ImageView = itemView.findViewById(R.id.student_image)

        fun bind(student: StudentEntity, clickListener: (StudentEntity) -> Unit) {
            nameTv.text = student.fullName
            detailsTv.text = "Группа: ${student.groupName} • Курс: ${student.course}"

            if (student.photoUrl.isNotEmpty()) {
                val context = itemView.context
                val resourceId = context.resources.getIdentifier(
                    student.photoUrl,
                    "drawable",
                    context.packageName
                )

                if (resourceId != 0) {
                    Picasso.get()
                        .load(resourceId)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(avatarIv)
                } else {
                    avatarIv.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } else {
                avatarIv.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            itemView.setOnClickListener { clickListener(student) }
        }
    }
}