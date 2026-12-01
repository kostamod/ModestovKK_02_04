package com.example.modestovkk_02_04

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import java.util.Locale

class CalculatorFragment : Fragment(R.layout.fragment_calculator) {
    // Настраивает ползунок, проверяет срок и открывает результат.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val amount = view.findViewById<TextView>(R.id.amount)
        val slider = view.findViewById<SeekBar>(R.id.slider)
        amount.text = "Сумма кредита: ${30 + slider.progress} 000 ₽"
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            // Обновляет подпись суммы при движении ползунка.
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                amount.text = "Сумма кредита: ${30 + progress} 000 ₽"
            }

            // В начале и конце касания дополнительные действия не нужны.
            override fun onStartTrackingTouch(bar: SeekBar) {}
            override fun onStopTrackingTouch(bar: SeekBar) {}
        })
        val term = view.findViewById<EditText>(R.id.months)
        view.findViewById<Button>(R.id.calculate).setOnClickListener {
            val months = term.text.toString().toIntOrNull()
            if (months == null || months < 1) {
                term.error = "Введите срок в месяцах больше нуля"
                term.requestFocus()
                return@setOnClickListener
            }

            val sum = (30 + slider.progress) * 1000.0
            val lines = mutableListOf<String>()
            lines.add(paymentLine(1, minOf(months, 12), firstYear(sum, months)))
            if (months > 12) {
                lines.add(paymentLine(13, minOf(months, 24), secondYear(sum, months)))
            }
            if (months > 24) {
                lines.add(paymentLine(25, months, afterTwoYears(sum, months)))
            }

            val result = ResultFragment()
            result.arguments = Bundle().apply {
                putInt("sum", sum.toInt())
                putInt("months", months)
                putString("payments", lines.joinToString("\n"))
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.screenContainer, result)
                .addToBackStack("result")
                .commit()
        }
        view.findViewById<TextView>(R.id.back).setOnClickListener { parentFragmentManager.popBackStack() }
    }

    // Переводит платёж в тысячи рублей и подписывает период.
    private fun paymentLine(start: Int, end: Int, payment: Double): String {
        val period = if (start == end) "$start мес." else "$start–$end мес."
        val thousands = String.format(Locale.forLanguageTag("ru-RU"), "%.3f", payment / 1000)
        return "$period: $thousands тыс. ₽"
    }

    // Считает платёж за первые 12 месяцев.
    private fun firstYear(sum: Double, months: Int): Double {
        return sum / months + sum * 0.059
    }

    // Берёт 5,1 % от остатка после 12 месяцев.
    private fun secondYear(sum: Double, months: Int): Double {
        val monthlyPrincipal = sum / months
        val remaining = sum - monthlyPrincipal * 12
        return monthlyPrincipal + remaining * 0.051
    }

    // Берёт 4,2 % от остатка после 24 месяцев.
    private fun afterTwoYears(sum: Double, months: Int): Double {
        val monthlyPrincipal = sum / months
        val remaining = sum - monthlyPrincipal * 24
        return monthlyPrincipal + remaining * 0.042
    }
}
