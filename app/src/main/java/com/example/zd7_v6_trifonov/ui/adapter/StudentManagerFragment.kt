package com.example.zd7_v6_trifonov.ui.adapter

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.zd7_v6_trifonov.R
import com.example.zd7_v6_trifonov.data.AppDatabase
import com.example.zd7_v6_trifonov.data.StudentEntity
import com.example.zd7_v6_trifonov.data.StudentSpecialtyCrossRef
import java.util.Calendar

class StudentManagerFragment : Fragment(R.layout.fragment_student_manager) {
    private lateinit var db: AppDatabase
    private var selectedDate = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())

        val nameInput = view.findViewById<EditText>(R.id.input_name)
        val groupInput = view.findViewById<EditText>(R.id.input_group)
        val courseInput = view.findViewById<EditText>(R.id.input_course)
        val dateBtn = view.findViewById<Button>(R.id.btn_date_picker)
        val budgetCheckBox = view.findViewById<CheckBox>(R.id.check_box_budget)
        val saveBtn = view.findViewById<Button>(R.id.btn_save_student)
        val avatarSpinner = view.findViewById<Spinner>(R.id.spinner_avatar_select)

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

        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, avatarOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        avatarSpinner.adapter = spinnerAdapter

        dateBtn.setOnClickListener {
            val calendar = Calendar.getInstance()
            val currentYear = calendar.get(Calendar.YEAR)
            val datePickerDialog = DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedDate = "$y-${m + 1}-$d"
                dateBtn.text = "Дата: $selectedDate"
            }, currentYear - 18, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

            val minCalendar = Calendar.getInstance().apply { set(Calendar.YEAR, currentYear - 50) }
            val maxCalendar = Calendar.getInstance().apply { set(Calendar.YEAR, currentYear - 15) }
            datePickerDialog.datePicker.minDate = minCalendar.timeInMillis
            datePickerDialog.datePicker.maxDate = maxCalendar.timeInMillis
            datePickerDialog.show()
        }

        saveBtn.setOnClickListener {
            val fullName = nameInput.text.toString().trim()
            val groupName = groupInput.text.toString().trim()
            val courseText = courseInput.text.toString().trim()

            if (fullName.isEmpty()) {
                nameInput.error = "Введите ФИО студента"
                nameInput.requestFocus()
                return@setOnClickListener
            }
            if (groupName.isEmpty()) {
                groupInput.error = "Введите наименование группы"
                groupInput.requestFocus()
                return@setOnClickListener
            }
            if (courseText.isEmpty()) {
                courseInput.error = "Укажите курс"
                courseInput.requestFocus()
                return@setOnClickListener
            }
            val course = courseText.toIntOrNull()
            if (course == null || course !in 1..5) {
                courseInput.error = "Курс должен быть числом от 1 до 5"
                courseInput.requestFocus()
                return@setOnClickListener
            }
            if (selectedDate.isEmpty()) {
                Toast.makeText(context, "Пожалуйста, выберите дату рождения!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedPosition = avatarSpinner.selectedItemPosition
            val chosenAvatarFile = avatarFileNames[selectedPosition]

            val student = StudentEntity(
                fullName = fullName,
                groupName = groupName,
                course = course,
                birthDate = selectedDate,
                photoUrl = chosenAvatarFile
            )

            val newId = db.collegeDao().insertStudent(student)

            if (budgetCheckBox.isChecked) {
                val currentSubscriptions = db.collegeDao().getStudentSubscriptions(newId)
                if (currentSubscriptions.contains(true)) {
                    Toast.makeText(context, "Ошибка: Только 1 специальность может быть бюджетной!", Toast.LENGTH_LONG).show()
                } else {
                    db.collegeDao().insertStudentSpecialty(StudentSpecialtyCrossRef(newId, "09.02.07", true))
                }
            }

            Toast.makeText(context, "Студент успешно сохранен!", Toast.LENGTH_SHORT).show()

            nameInput.text.clear()
            groupInput.text.clear()
            courseInput.text.clear()
            selectedDate = ""
            dateBtn.text = "Выбрать дату рождения"
            budgetCheckBox.isChecked = false
            avatarSpinner.setSelection(0)
        }
    }
}