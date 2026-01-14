package com.example.englishlearningapp1.ui.yesno;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.englishlearningapp1.MainActivity;
import com.example.englishlearningapp1.R;
import com.example.englishlearningapp1.data.YesNoTask;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;
import android.graphics.Color;

// Создаётся Fragment — экран для заданий типа Yes / No
public class YesNoFragment extends Fragment {

    // Ссылка на CourseViewModel
    // Через неё фрагмент получает текущее задание и отправляет ответ пользователя
    private CourseViewModel viewModel;

    // Текущее задание типа YesNoTask
    // Хранится, чтобы знать правильный ответ и не доставать его каждый раз из ViewModel
    private YesNoTask task;

    // Временное хранилище ответа пользователя
    // сохраняем ответ, отправляем после нажатия "Дальше" (null - еще не ответил / true / false)
    private Boolean pendingAnswer = null;

    // Передаёт fragment_yes_no.xml в Fragment
    public YesNoFragment() {
        super(R.layout.fragment_yes_no);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = ((MainActivity) requireActivity()).getViewModel();

        // поиск элементов интерфейса (связываем Java-код с XML)
        TextView questionText = view.findViewById(R.id.questionText);
        Button btnYes = view.findViewById(R.id.btnYes);
        Button btnNo = view.findViewById(R.id.btnNo);
        Button btnNext = view.findViewById(R.id.btnNext);
        btnNext.setVisibility(View.GONE); // кнопка "Дальше" по умолчанию скрыта, появляется после ответа
        ImageButton btnBack = view.findViewById(R.id.btnBack);

        // Подписка на задание
        viewModel.getCurrentTaskLiveData().observe(getViewLifecycleOwner(), currentTask -> {
            if (!(currentTask instanceof YesNoTask)) return; // фрагмент работает только с YesNoTask (если пришел другой тип - просто выходим)

            task = (YesNoTask) currentTask; // сохраняем текущее задание
            pendingAnswer = null; // сбрасываем ответ пользователя

            // формируем текст вопроса "cat — кот?" и показываем пользователю
            questionText.setText(
                    task.getWord() + " — " + task.getTranslation() + "?"
            );

            // Сброс UI перед новым заданием (кнопки снова кликабельные)
            btnYes.setEnabled(true);
            btnNo.setEnabled(true);

            // возвращаем стандартный цвет кнопок (убираем зеленый/красный от прошлого задания)
            btnYes.setBackgroundTintList(
                    ContextCompat.getColorStateList(requireContext(), R.color.button_default)
            );
            btnNo.setBackgroundTintList(
                    ContextCompat.getColorStateList(requireContext(), R.color.button_default)
            );

            // скрываем кнопку "Дальше"
            btnNext.setVisibility(View.GONE);
        });

        // обработчики кнопок Да/Нет
        btnYes.setOnClickListener(v ->
                checkAnswer(true, btnYes, btnNo, btnNext) // передаем ответ пользователя и ссылки на кнопки
        );

        btnNo.setOnClickListener(v ->
                checkAnswer(false, btnYes, btnNo, btnNext)
        );

        // обработчик кнопки назад
        btnBack.setOnClickListener(v -> {
            // сбрасываем курс (ничего не сохраняем)
            viewModel.reset();

            // возвращаемся на главный экран
            ((MainActivity) requireActivity()).goToHome();
        });

        // обработчик кнопки "Дальше"
        // если ответ был, отправляем его в ViewModel (сохраняет в историю и переходит к следующему заданию)
        btnNext.setOnClickListener(v -> {
            if (pendingAnswer != null) {
                viewModel.submitAnswer(pendingAnswer);
                pendingAnswer = null;
            }
            /*((MainActivity) requireActivity()).showNext();*/
        });
    }

    // логика проверки
    private void checkAnswer(boolean userAnswer,
                             Button btnYes,
                             Button btnNo,
                             Button btnNext) {

        // если задания нет или пользователь уже ответил, то ничего не делаем
        if (task == null || pendingAnswer != null) return;

        pendingAnswer = userAnswer; // запоминаем ответ пользователя

        boolean correctAnswer = task.getCorrectAnswer(); // получаем правильный ответ из задания

        // запрещаем повторные клики
        btnYes.setEnabled(false);
        btnNo.setEnabled(false);

        // если ответ правильный, красим нажатую кнопку в зеленый, а текст делаем белым
        if (userAnswer == correctAnswer) {
            if (userAnswer) {
                btnYes.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.result_green)
                );
                btnYes.setTextColor(Color.WHITE);
            } else {
                btnNo.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.result_green)
                );
                btnNo.setTextColor(Color.WHITE);
            }
        }
        // если ответ неправильный, то красим выбранную кнопку в красный, а правильную в зеленый
        else {
            if (userAnswer) {
                btnYes.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.result_red)
                );
                btnYes.setTextColor(Color.WHITE);
            } else {
                btnNo.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.result_red)
                );
                btnNo.setTextColor(Color.WHITE);
            }

            if (correctAnswer) {
                btnYes.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.result_green)
                );
                btnYes.setTextColor(Color.WHITE);
            } else {
                btnNo.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.result_green)
                );
                btnNo.setTextColor(Color.WHITE);
            }
        }

        // после ответа показываем кнопку "Дальше"
        btnNext.setVisibility(View.VISIBLE);
    }

}
