package com.example.modestovkk_02_04

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.FragmentManager

class ResultFragment : Fragment(R.layout.fragment_result) {
    // Показывает переданные значения и возвращает к форме входа.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sum = requireArguments().getInt("sum", 0)
        val months = requireArguments().getInt("months", 0)
        view.findViewById<TextView>(R.id.resultSum).text = "Сумма кредита: $sum ₽"
        view.findViewById<TextView>(R.id.resultTerm).text = "Срок кредита: $months мес."
        val payments = requireArguments().getString("payments").orEmpty()
        view.findViewById<TextView>(R.id.resultPayment).text = "Ежемесячный платёж\n$payments"

        view.findViewById<Button>(R.id.registration).setOnClickListener {
            parentFragmentManager.popBackStack("calculator", FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }
}
