package com.example.zd7_v6_trifonov.ui.adapter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v6_trifonov.R
import com.example.zd7_v6_trifonov.data.AppDatabase
import com.example.zd7_v6_trifonov.data.TeacherEntity

class TeacherManagerFragment : Fragment(R.layout.fragment_teacher_manager) {
    private lateinit var db: AppDatabase
    private lateinit var teacherAdapter: SimpleTeacherAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())

        val nameInput = view.findViewById<EditText>(R.id.input_teacher_name)
        val hoursInput = view.findViewById<EditText>(R.id.input_hours)
        val salaryResultTv = view.findViewById<TextView>(R.id.tv_calculated_salary)
        val saveBtn = view.findViewById<Button>(R.id.btn_save_teacher)
        val recyclerView = view.findViewById<RecyclerView>(R.id.teachers_recycler)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        teacherAdapter = SimpleTeacherAdapter(
            onClick = { teacher -> showEditDialog(teacher) },
            onLongClick = { teacher -> showDeleteDialog(teacher) }
        )
        recyclerView.adapter = teacherAdapter

        db.collegeDao().getAllTeachers().asLiveData().observe(viewLifecycleOwner) { list ->
            teacherAdapter.setData(list)
        }

        saveBtn.setOnClickListener {
            val fullName = nameInput.text.toString().trim()
            val hoursText = hoursInput.text.toString().trim()

            if (fullName.isEmpty() || hoursText.isEmpty()) {
                Toast.makeText(context, "Заполните все поля!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val hours = hoursText.toIntOrNull()
            if (hours == null || hours < 0) {
                hoursInput.error = "Введите корректное количество часов"
                hoursInput.requestFocus()
                return@setOnClickListener
            }

            if (hours > 1440) {
                hoursInput.error = "Превышен лимит! Максимум 1440 часов нагрузки в год"
                hoursInput.requestFocus()
                return@setOnClickListener
            }
            db.collegeDao().insertTeacher(TeacherEntity(fullName = fullName, annualHours = hours))

            Toast.makeText(context, "Преподаватель сохранен!", Toast.LENGTH_SHORT).show()
            nameInput.text.clear()
            hoursInput.text.clear()
        }
    }

    private fun showEditDialog(teacher: TeacherEntity) {
        val dialogView = layoutInflater.inflate(R.layout.fragment_teacher_manager, null)
        val nameInput = dialogView.findViewById<EditText>(R.id.input_teacher_name)
        val hoursInput = dialogView.findViewById<EditText>(R.id.input_hours)
        dialogView.findViewById<View>(R.id.btn_save_teacher).visibility = View.GONE
        dialogView.findViewById<View>(R.id.teachers_recycler).visibility = View.GONE

        nameInput.setText(teacher.fullName)
        hoursInput.setText(teacher.annualHours.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Редактирование преподавателя")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val updated = teacher.copy(
                    fullName = nameInput.text.toString().trim(),
                    annualHours = hoursInput.text.toString().toIntOrNull() ?: teacher.annualHours
                )
                db.collegeDao().updateTeacher(updated)
                Toast.makeText(context, "Изменено!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteDialog(teacher: TeacherEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление")
            .setMessage("Удалить преподавателя ${teacher.fullName}?")
            .setPositiveButton("Да") { _, _ ->
                db.collegeDao().deleteTeacher(teacher)
            }
            .setNegativeButton("Нет", null)
            .show()
    }
}

class SimpleTeacherAdapter(
    private val onClick: (TeacherEntity) -> Unit,
    private val onLongClick: (TeacherEntity) -> Unit
) : RecyclerView.Adapter<SimpleTeacherAdapter.VH>() {

    private var list = emptyList<TeacherEntity>()
    fun setData(newList: List<TeacherEntity>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        holder.text1.text = item.fullName
        val baseRate = 500.0
        val salary = if (item.annualHours > 1440) {
            (baseRate * item.annualHours) + ((item.annualHours - 1440) * baseRate * 1.5)
        } else {
            baseRate * item.annualHours
        }
        holder.text2.text = "Часы: ${item.annualHours} ч. • Зарплата: $salary руб."

        holder.itemView.setOnClickListener { onClick(item) }
        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }

    override fun getItemCount(): Int = list.size
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val text1: TextView = v.findViewById(android.R.id.text1)
        val text2: TextView = v.findViewById(android.R.id.text2)
    }
}