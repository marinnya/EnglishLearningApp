package com.example.englishlearningapp1.ui.result;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.englishlearningapp1.MainActivity;
import com.example.englishlearningapp1.R;
import com.example.englishlearningapp1.data.UserAnswer;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;

import java.util.List;

public class ResultFragment extends Fragment {

    public ResultFragment() {
        super(R.layout.fragment_result);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // получение ViewModel
        CourseViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(CourseViewModel.class);

        // ДАННЫЕ
        int percent = viewModel.getResultPercent(); // сюда сохраняется итоговый процент правильных ответов
        List<UserAnswer> history = viewModel.getHistory(); // получаем историю ответов: каждый UserAnswer = 1 задание (id, ответ, правильность)
        boolean success = percent > 70; // определяем успех курса

        // VIEW
        ImageView resultImage = view.findViewById(R.id.resultImage);
        TextView percentText = view.findViewById(R.id.resultPercent);
        LinearLayout tasksContainer = view.findViewById(R.id.tasksContainer);
        Button btnRepeat = view.findViewById(R.id.btnRepeat);
        Button btnHome = view.findViewById(R.id.btnHome);

        // КАРТИНКА + ПРОЦЕНТ
        percentText.setText(percent + "%"); // переводим число в текст 45 в "45%"
        percentText.setTextColor(ContextCompat.getColor( // зеленый текст при успехе, красный при неудаче
                requireContext(),
                success ? R.color.result_green : R.color.result_red
        ));

        // устанавливаем картинку
        resultImage.setImageResource(
                success ? R.drawable.result_success : R.drawable.result_fail
        );

        // СПИСОК ЗАДАНИЙ
        // Вместо tasksContainer с TextView создаём один TextView
        TextView tasksResultText = new TextView(requireContext());
        tasksResultText.setTextSize(16f); // размер текста
        tasksResultText.setPadding(8, 8, 8, 8); // внутренние отступы
        //tasksResultText.setLineSpacing(8f, 1f); // чтобы строки не слипались
        tasksResultText.setLineSpacing(16f, 1f); // 16px дополнительного пространства между строками

        // позволяет частично стилизовать текст
        SpannableStringBuilder builder = new SpannableStringBuilder();

        // идём по всем заданиям
        for (int i = 0; i < history.size(); i++) {
            UserAnswer ua = history.get(i); // текущий ответ пользователя

            // текст левой и правом частей
            String taskPart = "Задание " + (i + 1);
            String resultPart = ua.isCorrect() ? "   Верно" : "   Неверно"; // цвет зависит от верно/неверно

            int startTask = builder.length(); // запоминаем позицию начала
            builder.append(taskPart); // добавляем текст

            // Задание — чёрный, жирный, немного крупнее, красим только "Задание X"
            builder.setSpan(
                    new ForegroundColorSpan(Color.BLACK),
                    startTask,
                    startTask + taskPart.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            builder.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    startTask,
                    startTask + taskPart.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            builder.setSpan(
                    new RelativeSizeSpan(1.1f), // 10% больше
                    startTask,
                    startTask + taskPart.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            int startResult = builder.length(); // позиция второй части
            builder.append(resultPart); // добавляем текст

            // Верно / Неверно — цвет + жирный
            builder.setSpan( // Применить стиль к определённому диапазону символов
                    new ForegroundColorSpan(
                            ua.isCorrect()
                                    ? ContextCompat.getColor(requireContext(), R.color.result_green)
                                    : ContextCompat.getColor(requireContext(), R.color.result_red)
                    ),
                    startResult, // Это индекс начала диапазона, с которого применяется стиль
                    startResult + resultPart.length(), // стиль начнётся ровно с начала слова "Верно" / "Неверно"
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE // Не расширяться ни слева, ни справа, если текст будет изменён
            );

            builder.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    startResult,
                    startResult + resultPart.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            builder.append("\n"); // новая строка
        }

        tasksResultText.setText(builder); // установка стилизованного текста

        // Добавляем TextView в контейнер
        tasksContainer.removeAllViews(); // очищаем контейнер
        tasksContainer.addView(tasksResultText); // добавляем один TextView


        // КНОПКИ
        if (success) {
            // хороший результат
            btnRepeat.setVisibility(View.GONE); // убираем кнопку повтора
            btnHome.setBackgroundTintList( // кнопка домой активная
                    ContextCompat.getColorStateList(requireContext(), R.color.button_next)
            );
        } else {
            // плохой результат
            btnRepeat.setVisibility(View.VISIBLE); // показываем кнопку повтора
            btnRepeat.setOnClickListener(v -> {
                viewModel.reset(); // очищаем историю и задания
                // запускаем заново курс того же типа
                if (viewModel.getLastStartedType() != null) {
                    viewModel.startTaskType(viewModel.getLastStartedType());
                }
            });

            // кнопка домой серая (не яркая)
            btnHome.setBackgroundTintList(
                    ContextCompat.getColorStateList(requireContext(), R.color.button_disabled)
            );
        }

        // кнопка домой
        // вызываем метод Activity, происходит замена фрагмента на Home
        btnHome.setOnClickListener(v ->
                ((MainActivity) requireActivity()).goToHome()
        );
    }
}
