package com.example.zd7_v6_trifonov

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.zd7_v6_trifonov.AuthManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setupWithNavController(navController)

        val authManager = AuthManager(this)
        if (authManager.isLoggedIn()) {
            navController.navigate(R.id.mainDashboardFragment)
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.authFragment) {
                bottomNavigationView.visibility = View.GONE
            } else {
                bottomNavigationView.visibility = View.VISIBLE
            }
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            val role = authManager.getCurrentRole() ?: "STUDENT"

            when (item.itemId) {
                R.id.mainDashboardFragment -> {
                    if (navController.currentDestination?.id == R.id.analyticsFragment) {
                        navController.navigate(R.id.mainDashboardFragment)
                    } else {
                        navController.popBackStack(R.id.mainDashboardFragment, false)
                    }
                    true
                }
                R.id.studentManagerFragment -> {
                    if (role == "COMMISSION" || role == "TEACHER") {
                        navController.navigate(R.id.studentManagerFragment)
                        true
                    } else {
                        Toast.makeText(this, "Доступ запрещен! Только для Комиссии", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                R.id.teacherManagerFragment -> {
                    if (role == "TEACHER" || role == "COMMISSION") {
                        navController.navigate(R.id.teacherManagerFragment)
                        true
                    } else {
                        Toast.makeText(this, "Доступ запрещен! Только для Преподавателей", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                else -> false
            }
        }
    }
}