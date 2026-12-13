package com.example.zd7_v6_trifonov.ui.adapter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v6_trifonov.R
import com.example.zd7_v6_trifonov.data.AppDatabase
import com.example.zd7_v6_trifonov.data.SpecialtyStudentCount

class AnalyticsFragment : Fragment(R.layout.fragment_analytics) {
    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter
    private lateinit var specialtyAdapter: SpecialtyAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())

        val spinnerGroups = view.findViewById<Spinner>(R.id.spinner_groups)
        val groupRecycler = view.findViewById<RecyclerView>(R.id.group_students_recycler)
        val specialtiesRecycler = view.findViewById<RecyclerView>(R.id.specialties_recycler)

        studentAdapter = StudentAdapter { }
        groupRecycler.adapter = studentAdapter

        db.collegeDao().searchStudents("%%").asLiveData().observe(viewLifecycleOwner) { allStudents ->
            val uniqueGroups = allStudents.map { it.groupName }.distinct()
            if (uniqueGroups.isNotEmpty()) {
                val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, uniqueGroups)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerGroups.adapter = spinnerAdapter
            }
        }

        spinnerGroups.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedGroup = parent?.getItemAtPosition(position).toString()
                db.collegeDao().getStudentsByGroup(selectedGroup).asLiveData().observe(viewLifecycleOwner) { students ->
                    studentAdapter.setData(students)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        specialtyAdapter = SpecialtyAdapter()
        specialtiesRecycler.adapter = specialtyAdapter

        db.collegeDao().getSpecialtyStudentCounts().asLiveData().observe(viewLifecycleOwner) { counts ->
            specialtyAdapter.setData(counts)
        }
    }
}

class SpecialtyAdapter : RecyclerView.Adapter<SpecialtyAdapter.SVH>() {
    private var data = emptyList<SpecialtyStudentCount>()

    fun setData(newData: List<SpecialtyStudentCount>) {
        data = newData
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SVH {
        val v = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return SVH(v)
    }

    override fun onBindViewHolder(holder: SVH, position: Int) {
        val item = data[position]
        holder.t1.text = "Специальность: ${item.specialtyId} (${item.specialtyName})"
        holder.t2.text = "Всего студентов зачислено: ${item.studentCount} чел."
    }

    override fun getItemCount(): Int = data.size

    class SVH(v: View) : RecyclerView.ViewHolder(v) {
        val t1: TextView = v.findViewById(android.R.id.text1)
        val t2: TextView = v.findViewById(android.R.id.text2)
    }
}