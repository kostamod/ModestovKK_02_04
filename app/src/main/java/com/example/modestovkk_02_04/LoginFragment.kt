package com.example.modestovkk_02_04

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class LoginFragment : Fragment(R.layout.fragment_login) {
    // Заполняет форму и проверяет поля при нажатии «Войти».
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val login = view.findViewById<EditText>(R.id.login)
        val password = view.findViewById<EditText>(R.id.password)
        val preferences = LoginPreferences(requireContext())
        if (savedInstanceState == null) {
            login.setText(preferences.readLogin())
            password.setText(runCatching { preferences.readPassword() }.getOrDefault(""))
        }

        view.findViewById<Button>(R.id.enter).setOnClickListener {
            if (login.text.isBlank() || password.text.isBlank()) {
                Toast.makeText(requireContext(), "Введите логин и пароль", Toast.LENGTH_SHORT).show()
            } else {
                runCatching { preferences.save(login.text.toString(), password.text.toString()) }
                    .onFailure { Toast.makeText(requireContext(), "Не удалось запомнить данные", Toast.LENGTH_SHORT).show() }
                parentFragmentManager.beginTransaction()
                    .replace(R.id.screenContainer, CalculatorFragment())
                    .addToBackStack("calculator")
                    .commit()
            }
        }
    }
}
