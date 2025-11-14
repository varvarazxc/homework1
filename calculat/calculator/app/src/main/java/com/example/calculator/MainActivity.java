package com.example.calculator; // Убедитесь, что это соответствует имени вашего пакета!

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast; // Для всплывающих сообщений

import java.text.DecimalFormat; // Для форматирования чисел

public class MainActivity extends AppCompatActivity {

    private TextView resultTextView;

    private double operand1 = 0; // Первый операнд для вычисления
    private String currentOperator = null; // Текущий выбранный оператор (+, -, *, /)
    private boolean isNewNumber = true; // Флаг: true, если ожидаем ввод нового числа (например, после оператора или "=")

    // Форматтер для отображения чисел (убирает ".0" если число целое, например 5.0 -> 5)
    private DecimalFormat decimalFormat = new DecimalFormat("#.########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Устанавливаем макет activity_main.xml

        resultTextView = findViewById(R.id.resultTextView); // Находим наш TextView

        // Находим все кнопки и устанавливаем им общий слушатель нажатий.
        // `this::onButtonClick` - это ссылка на метод, которая упрощает код по сравнению с `new View.OnClickListener() {...}`
        findViewById(R.id.button0).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button1).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button2).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button3).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button4).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button5).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button6).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button7).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button8).setOnClickListener(this::onButtonClick);
        findViewById(R.id.button9).setOnClickListener(this::onButtonClick);
        findViewById(R.id.buttonDot).setOnClickListener(this::onButtonClick);

        findViewById(R.id.buttonPlus).setOnClickListener(this::onButtonClick);
        findViewById(R.id.buttonMinus).setOnClickListener(this::onButtonClick);
        findViewById(R.id.buttonMultiply).setOnClickListener(this::onButtonClick);
        findViewById(R.id.buttonDivide).setOnClickListener(this::onButtonClick);
        findViewById(R.id.buttonEquals).setOnClickListener(this::onButtonClick);
        findViewById(R.id.buttonC).setOnClickListener(this::onButtonClick);
    }

    /**
     * Универсальный обработчик нажатий для всех кнопок калькулятора.
     * Определяет тип кнопки и вызывает соответствующий метод.
     */
    private void onButtonClick(View v) {
        Button button = (Button) v; // Преобразуем View в Button
        String buttonText = button.getText().toString(); // Получаем текст с кнопки

        switch (buttonText) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
            case ".":
                onNumberOrDotClick(buttonText); // Обработка цифр и точки
                break;
            case "+": case "-": case "*": case "/":
                onOperatorClick(buttonText); // Обработка операторов
                break;
            case "=":
                onEqualsClick(); // Обработка кнопки "="
                break;
            case "C":
                onClearClick(); // Обработка кнопки "C" (очистка)
                break;
            default:
                // Это не должно произойти, но на всякий случай
                Toast.makeText(this, "Неизвестная кнопка: " + buttonText, Toast.LENGTH_SHORT).show();
                break;
        }
    }

    /**
     * Обработка нажатий на цифры и десятичную точку.
     */
    private void onNumberOrDotClick(String digit) {
        if (isNewNumber) {
            // Если ожидаем новое число, заменяем текущий текст на дисплее
            resultTextView.setText(digit);
            isNewNumber = false; // Теперь мы вводим число, это не "новое"
        } else {
            // Предотвращаем ввод нескольких десятичных точек
            if (digit.equals(".") && resultTextView.getText().toString().contains(".")) {
                return;
            }
            // Если текущий текст "0" и вводим не точку, заменяем "0"
            if (resultTextView.getText().toString().equals("0") && !digit.equals(".")) {
                resultTextView.setText(digit);
            } else {
                resultTextView.append(digit); // Добавляем цифру к текущему числу
            }
        }
    }

    /**
     * Обработка нажатий на кнопки операторов (+, -, *, /).
     */
    private void onOperatorClick(String operator) {
        // Если уже есть оператор и это не первое число после оператора,
        // сначала вычисляем предыдущую операцию.
        // Это позволяет делать цепочки: 5 + 3 + 2
        if (currentOperator != null && !isNewNumber) {
            calculateResult();
        }
        try {
            operand1 = Double.parseDouble(resultTextView.getText().toString()); // Сохраняем текущее число как первый операнд
            currentOperator = operator; // Сохраняем выбранный оператор
            isNewNumber = true; // Указываем, что следующее число будет новым операндом
        } catch (NumberFormatException e) {
            resultTextView.setText("Ошибка");
            onClearClick(); // Сбросим калькулятор при ошибке парсинга числа
        }
    }

    /**
     * Обработка нажатия на кнопку "=".
     */
    private void onEqualsClick() {
        if (currentOperator != null && !isNewNumber) {
            calculateResult(); // Выполняем вычисление
            currentOperator = null; // Сбрасываем оператор после вычисления
            isNewNumber = true; // После "=" всегда начинается новое число
        }
    }

    /**
     * Обработка нажатия на кнопку "C" (Clear - очистка).
     */
    private void onClearClick() {
        resultTextView.setText("0"); // Устанавливаем дисплей в "0"
        operand1 = 0; // Сбрасываем первый операнд
        currentOperator = null; // Сбрасываем оператор
        isNewNumber = true; // Устанавливаем флаг нового числа
    }

    /**
     * Выполняет математическое вычисление на основе сохраненных операндов и оператора.
     */
    private void calculateResult() {
        try {
            double operand2 = Double.parseDouble(resultTextView.getText().toString()); // Получаем второй операнд с дисплея
            double result = 0;

            switch (currentOperator) {
                case "+":
                    result = operand1 + operand2;
                    break;
                case "-":
                    result = operand1 - operand2;
                    break;
                case "*":
                    result = operand1 * operand2;
                    break;
                case "/":
                    if (operand2 == 0) {
                        Toast.makeText(this, "Деление на ноль невозможно", Toast.LENGTH_SHORT).show();
                        resultTextView.setText("Ошибка");
                        onClearClick(); // Сбросим все после ошибки деления на ноль
                        return;
                    }
                    result = operand1 / operand2;
                    break;
            }
            operand1 = result; // Результат становится первым операндом для следующей операции (для цепочек)
            resultTextView.setText(decimalFormat.format(result)); // Обновляем дисплей отформатированным результатом
        } catch (NumberFormatException e) {
            resultTextView.setText("Ошибка");
            onClearClick();
        }
    }
}
