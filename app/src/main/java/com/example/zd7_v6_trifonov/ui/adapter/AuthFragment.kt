package com.example.zd7_v6_trifonov.ui.adapter

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.zd7_v6_trifonov.R
import com.example.zd7_v6_trifonov.AuthManager

class AuthFragment : Fragment(R.layout.fragment_auth) {
    private lateinit var authManager: AuthManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authManager = AuthManager(requireContext())

        val emailInput = view.findViewById<EditText>(R.id.email_input)
        val loginInput = view.findViewById<EditText>(R.id.login_input)
        val passwordInput = view.findViewById<EditText>(R.id.password_input)
        val roleRadioGroup = view.findViewById<RadioGroup>(R.id.role_radio_group)
        val loginBtn = view.findViewById<Button>(R.id.login_button)

        loginBtn?.setOnClickListener {
            val email = emailInput?.text?.toString() ?: ""
            val login = loginInput?.text?.toString() ?: ""
            val password = passwordInput?.text?.toString() ?: ""

            if (!authManager.validateEmail(email)) {
                Toast.makeText(context, "Некорректная почта", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!authManager.validateLogin(login)) {
                Toast.makeText(context, "Логин должен быть длиннее 3 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!authManager.validatePassword(password)) {
                Toast.makeText(context, "Пароль должен быть длиннее 5 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedRole = when (roleRadioGroup?.checkedRadioButtonId) {
                R.id.role_commission -> "COMMISSION"
                R.id.role_teacher -> "TEACHER"
                else -> "STUDENT"
            }

            authManager.saveUserSession(email, selectedRole)

            findNavController().navigate(R.id.action_authFragment_to_mainDashboardFragment)
        }
    }
}