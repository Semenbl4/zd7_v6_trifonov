package com.example.zd7_v6_trifonov.ui.adapter

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.asLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v6_trifonov.R
import com.example.zd7_v6_trifonov.data.AppDatabase
import com.example.zd7_v6_trifonov.data.TeacherEntity
import com.example.zd7_v6_trifonov.AuthManager

class MainDashboardFragment : Fragment(R.layout.fragment_main_dashboard) {
    private lateinit var studentAdapter: StudentAdapter
    private lateinit var teacherAdapter: SimpleTeacherAdapter
    private lateinit var db: AppDatabase
    private lateinit var authManager: AuthManager
    private lateinit var recyclerView: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        authManager = AuthManager(requireContext())

        val searchLayout = view.findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.search_layout)
        val searchInput = view.findViewById<EditText>(R.id.search_input)
        recyclerView = view.findViewById<RecyclerView>(R.id.search_results_recycler)
        val toggleGroup = view.findViewById<RadioGroup>(R.id.toggle_list_group)

        val cardStudents = view.findViewById<CardView>(R.id.card_students)
        val cardTeachers = view.findViewById<CardView>(R.id.card_teachers)
        val cardSpecialties = view.findViewById<CardView>(R.id.card_specialties)

        studentAdapter = StudentAdapter { student ->
            showStudentOptionsDialog(student)
        }

        teacherAdapter = SimpleTeacherAdapter(
            onClick = { teacher -> showTeacherOptionsDialog(teacher) },
            onLongClick = { }
        )

        recyclerView.adapter = studentAdapter
        loadAllStudents()

        toggleGroup?.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rb_show_students) {
                recyclerView.adapter = studentAdapter
                loadAllStudents()
                searchLayout?.hint = "Поиск по ФИО или группе"
            } else {
                recyclerView.adapter = teacherAdapter
                loadAllTeachers()
                searchLayout?.hint = "Поиск преподавателя"
            }
            searchInput?.text?.clear()
        }

        searchInput?.doAfterTextChanged { text ->
            val query = "%${text.toString()}%"
            if (toggleGroup?.checkedRadioButtonId == R.id.rb_show_students) {
                db.collegeDao().searchStudents(query).asLiveData().observe(viewLifecycleOwner) { studentAdapter.setData(it) }
            } else {
                db.collegeDao().getAllTeachers().asLiveData().observe(viewLifecycleOwner) { teachers ->
                    val filtered = teachers.filter { it.fullName.contains(text.toString(), ignoreCase = true) }
                    teacherAdapter.setData(filtered)
                }
            }
        }

        val currentRole = authManager.getCurrentRole() ?: "STUDENT"

        cardStudents?.setOnClickListener {
            if (currentRole == "COMMISSION" || currentRole == "TEACHER") {
                findNavController().navigate(R.id.studentManagerFragment)
            } else {
                Toast.makeText(context, "Доступ запрещен для Студента!", Toast.LENGTH_SHORT).show()
            }
        }

        cardTeachers?.setOnClickListener {
            if (currentRole == "TEACHER" || currentRole == "COMMISSION") {
                findNavController().navigate(R.id.teacherManagerFragment)
            } else {
                Toast.makeText(context, "Доступ запрещен! Только для сотрудников", Toast.LENGTH_SHORT).show()
            }
        }

        cardSpecialties?.setOnClickListener {
            findNavController().navigate(R.id.analyticsFragment)
        }
    }

    private fun loadAllStudents() {
        db.collegeDao().searchStudents("%%").asLiveData().observe(viewLifecycleOwner) { studentAdapter.setData(it) }
    }

    private fun loadAllTeachers() {
        db.collegeDao().getAllTeachers().asLiveData().observe(viewLifecycleOwner) { teacherAdapter.setData(it) }
    }

    private fun showStudentOptionsDialog(student: com.example.zd7_v6_trifonov.data.StudentEntity) {
        val options = arrayOf("Редактировать", "Удалить")
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Студент: ${student.fullName}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val dialogView = layoutInflater.inflate(R.layout.fragment_student_manager, null)
                        val nameInput = dialogView.findViewById<android.widget.EditText>(R.id.input_name)
                        val groupInput = dialogView.findViewById<android.widget.EditText>(R.id.input_group)
                        val courseInput = dialogView.findViewById<android.widget.EditText>(R.id.input_course)
                        val dateBtn = dialogView.findViewById<android.widget.Button>(R.id.btn_date_picker)
                        val budgetCheckBox = dialogView.findViewById<android.widget.CheckBox>(R.id.check_box_budget)
                        val saveBtn = dialogView.findViewById<android.widget.Button>(R.id.btn_save_student)
                        val avatarSpinner = dialogView.findViewById<android.widget.Spinner>(R.id.spinner_avatar_select)

                        val avatarOptions = arrayOf(
                            "аниме пацан",
                            "дедлок",
                            "диман",
                            "кошка",
                            "костян",
                            "ромчик",
                            "саша",
                            "волк"
                        )

                        val avatarFileNames = arrayOf(
                            "animepacan",
                            "deadlockgangsta",
                            "diman",
                            "koshka",
                            "kostyan",
                            "romchick",
                            "sasha_naumov",
                            "volk"
                        )

                        val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, avatarOptions)
                        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        avatarSpinner?.adapter = spinnerAdapter

                        val currentAvatarIndex = avatarFileNames.indexOf(student.photoUrl)
                        if (currentAvatarIndex != -1) {
                            avatarSpinner?.setSelection(currentAvatarIndex)
                        }

                        nameInput.setText(student.fullName)
                        groupInput.setText(student.groupName)
                        courseInput.setText(student.course.toString())
                        dateBtn.text = "Дата: ${student.birthDate}"

                        saveBtn.visibility = View.GONE
                        budgetCheckBox.visibility = View.GONE

                        var tempDate = student.birthDate
                        dateBtn.setOnClickListener {
                            val calendar = java.util.Calendar.getInstance()
                            android.app.DatePickerDialog(requireContext(), { _, y, m, d ->
                                tempDate = "$y-${m + 1}-$d"
                                dateBtn.text = "Дата: $tempDate"
                            }, calendar.get(java.util.Calendar.YEAR) - 18, calendar.get(java.util.Calendar.MONTH), calendar.get(java.util.Calendar.DAY_OF_MONTH)).show()
                        }

                        androidx.appcompat.app.AlertDialog.Builder(requireContext())
                            .setTitle("Редактирование")
                            .setView(dialogView)
                            .setPositiveButton("Сохранить") { _, _ ->
                                // Считываем измененную картинку из Спиннера
                                val selectedPosition = avatarSpinner?.selectedItemPosition ?: 0
                                val chosenAvatarFile = avatarFileNames[selectedPosition]

                                val updatedStudent = student.copy(
                                    fullName = nameInput.text.toString().trim(),
                                    groupName = groupInput.text.toString().trim(),
                                    course = courseInput.text.toString().toIntOrNull() ?: student.course,
                                    birthDate = tempDate,
                                    photoUrl = chosenAvatarFile
                                )
                                db.collegeDao().updateStudent(updatedStudent)
                                loadAllStudents()
                                android.widget.Toast.makeText(context, "Данные обновлены!", android.widget.Toast.LENGTH_SHORT).show()
                            }
                            .setNegativeButton("Отмена", null)
                            .show()
                    }
                    1 -> {
                        db.collegeDao().deleteStudent(student)
                        loadAllStudents()
                        android.widget.Toast.makeText(context, "Студент удален!", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }.show()
    }

    private fun showTeacherOptionsDialog(teacher: TeacherEntity) {
        val options = arrayOf("Редактировать", "Удалить")
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Преподаватель: ${teacher.fullName}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showTeacherEditDialog(teacher)
                    1 -> {
                        db.collegeDao().deleteTeacher(teacher)
                        loadAllTeachers()
                        Toast.makeText(context, "Преподаватель удален", Toast.LENGTH_SHORT).show()
                    }
                }
            }.show()
    }

    private fun showTeacherEditDialog(teacher: TeacherEntity) {
        val dialogView = layoutInflater.inflate(R.layout.fragment_teacher_manager, null)
        val nameInput = dialogView.findViewById<EditText>(R.id.input_teacher_name)
        val hoursInput = dialogView.findViewById<EditText>(R.id.input_hours)
        dialogView.findViewById<View>(R.id.btn_save_teacher)?.visibility = View.GONE
        dialogView.findViewById<View>(R.id.teachers_recycler)?.visibility = View.GONE

        nameInput.setText(teacher.fullName)
        hoursInput.setText(teacher.annualHours.toString())

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Редактирование данных")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val hoursText = hoursInput.text.toString().trim()
                val hours = hoursText.toIntOrNull() ?: teacher.annualHours

                if (hours > 1440) {
                    Toast.makeText(context, "Ошибка: Максимум 1440 часов нагрузки в год!", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                val updated = teacher.copy(
                    fullName = nameInput.text.toString().trim(),
                    annualHours = hours
                )
                db.collegeDao().updateTeacher(updated)
                loadAllTeachers()
                Toast.makeText(context, "Данные обновлены", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}