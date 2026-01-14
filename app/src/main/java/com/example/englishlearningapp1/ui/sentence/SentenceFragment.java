package com.example.englishlearningapp1.ui.sentence;

import android.graphics.Color;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.google.android.flexbox.FlexboxLayout;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.englishlearningapp1.MainActivity;
import com.example.englishlearningapp1.R;
import com.example.englishlearningapp1.data.SentenceTask;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// объявляем Fragment — экран в Android
public class SentenceFragment extends Fragment {

    private CourseViewModel viewModel;
    private SentenceTask task;

    // TextView, где показывается правильный ответ, если ошибка
    private TextView correctAnswerText;

    private List<String> userOrder = new ArrayList<>();

    private TextView questionText;
    private FlexboxLayout container; // контейнер слов (чипов)
    private Button btnCheck;
    private Button btnNext;

    public SentenceFragment() {
        super(R.layout.fragment_sentence);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация UI элементов
        questionText = view.findViewById(R.id.questionText);
        container = view.findViewById(R.id.wordsContainer);
        correctAnswerText = view.findViewById(R.id.correctAnswerText);
        btnCheck = view.findViewById(R.id.btnCheck);
        btnNext = view.findViewById(R.id.btnNext);
        ImageButton btnBack = view.findViewById(R.id.btnBack);

        // Получаем ViewModel
        viewModel = ((MainActivity) requireActivity()).getViewModel();

        // Подписываемся на LiveData текущей задачи, код выполнится каждый раз, когда сменится задача
        viewModel.getCurrentTaskLiveData().observe(getViewLifecycleOwner(), currentTask -> {
            if (currentTask instanceof SentenceTask) { // проверяем тип задачи
                this.task = (SentenceTask) currentTask; // приведение типа
                showTask(); // рисуем задание
            }
        });

        // обработчик кнопки назад
        btnBack.setOnClickListener(v -> {
            // сбрасываем курс (ничего не сохраняем)
            viewModel.reset();

            // возвращаемся на главный экран
            ((MainActivity) requireActivity()).goToHome();
        });

        // Кнопка Далее
        /*btnNext.setOnClickListener(v -> ((MainActivity) requireActivity()).showNext());*/
        btnNext.setOnClickListener(v -> {
            if (task != null) {
                viewModel.submitAnswer(task.getUserOrder()); // передаём порядок слов пользователя в ViewModel
            }
            /*((MainActivity) requireActivity()).showNext();*/
        });

        // Кнопка Проверки
        btnCheck.setOnClickListener(v -> checkAnswer());
    }

    // Метод отображения задачи
    private void showTask() {
        if (task == null) return; // защита от ошибок

        // показываем русское предложение
        questionText.setText(task.getRussianText());

        container.removeAllViews(); // очищаем контейнер слов
        userOrder.clear(); // сбрасываем порядок пользователя
        btnNext.setVisibility(View.GONE); // скрываем кнопку "далее"

        // копируем слова
        List<String> shuffledWords = new ArrayList<>(task.getWords());
        Collections.shuffle(shuffledWords); // перемешиваем для нового порядка каждый раз

        for (String word : shuffledWords) {
            // для каждого слова создаём TextView, создаём View программно
            TextView tv = new TextView(requireContext());
            tv.setText(word); // текст слова
            tv.setTextSize(18f); // размер шрифта
            /*tv.setTypeface(null, android.graphics.Typeface.BOLD);*/ // null- текущий шрифт, жирный
            tv.setTextColor(android.graphics.Color.BLACK); // цвет текста
            tv.setBackgroundResource(R.drawable.word_bg); // стиль чипов

            // Отступы между словами (чипами)
            FlexboxLayout.LayoutParams params =
                    new FlexboxLayout.LayoutParams(
                            FlexboxLayout.LayoutParams.WRAP_CONTENT,
                            FlexboxLayout.LayoutParams.WRAP_CONTENT
                    );
            params.setMargins(8, 8, 8, 8); // отступы вокруг слова
            tv.setLayoutParams(params);

            // долгое нажатие — начало перетаскивания
            tv.setOnLongClickListener(v -> {
                View.DragShadowBuilder shadow = new View.DragShadowBuilder(tv); // создаём тень слова при перетаскивании
                tv.startDragAndDrop(null, shadow, tv, 0); // запускаем drag: null-передача данных между приложениями не нужна, shadow-визуальная тень, tv-объект который перетаскиваем, 0-стандартное поведение
                return true; // говорим Android: "событие обработано"
            });

            // Drop logic
            // targetView — View, над которой сейчас находится drag, event — текущее состояние перетаскивания
            tv.setOnDragListener((targetView, event) -> { // слушаем, что происходит при перетаскивании
                switch (event.getAction()) { // проверяем, какое именно событие происходит

                    case DragEvent.ACTION_DRAG_STARTED: // drag начался
                        return true; // разрешаем обработку дальше

                    // перетаскиваемый элемент вошёл в границы targetView
                    case DragEvent.ACTION_DRAG_ENTERED:
                        targetView.setAlpha(0.5f); // делаем его полупрозрачным
                        return true;

                    // drag покинул элемент
                    case DragEvent.ACTION_DRAG_EXITED:
                        targetView.setAlpha(1f); // возвращаем нормальный вид
                        return true;

                    // пользователь отпустил палец
                    case DragEvent.ACTION_DROP:
                        TextView dragged = (TextView) event.getLocalState(); // достаём объект из startDragAndDrop

                        int fromIndex = container.indexOfChild(dragged); // индекс перетаскиваемого слова
                        int toIndex = container.indexOfChild(targetView); // индекс цели, куда бросили

                        if (fromIndex != toIndex) { // если бросили не на себя же
                            container.removeView(dragged); // временно удаляем элемент
                            container.addView(dragged, toIndex); // вставляем его на новую позицию
                            updateUserOrder(); // сохраняем новый порядок слов
                        }

                        targetView.setAlpha(1f); // визуальный сброс
                        return true; // событие обработано

                    // drag закончился
                    case DragEvent.ACTION_DRAG_ENDED:
                        targetView.setAlpha(1f); // финальная очистка UI
                        return true;

                    default:
                        return false;
                }
            });

            container.addView(tv); // добавляем слово в FlexboxLayout, после чего оно появляется на экране
        }
    }


    // Обновляем порядок слов, который составил пользователь
    private void updateUserOrder() {
        userOrder.clear(); // очищаем список
        for (int i = 0; i < container.getChildCount(); i++) { // проходим по словам в том порядке, как они лежат в UI
            TextView tv = (TextView) container.getChildAt(i); // берём слово по позиции
            userOrder.add(tv.getText().toString()); // сохраняем текст
        }
        task.setUserOrder(new ArrayList<>(userOrder)); // передаём ответ в SentenceTask
    }

    // Проверка правильности ответа
    private void checkAnswer() {
        updateUserOrder(); // финальный порядок слов

        boolean allCorrect = true; // флаг ошибок

        for (int i = 0; i < container.getChildCount(); i++) {
            TextView tv = (TextView) container.getChildAt(i);
            String correctWord = task.getWords().get(i); // правильное слово на позиции i

            if (tv.getText().toString().equals(correctWord)) { // сравнение с пользовательским
                tv.setBackgroundResource(R.drawable.word_bg_correct); // зеленый фон
                tv.setTextColor(Color.WHITE);
            } else {
                tv.setBackgroundResource(R.drawable.word_bg_wrong); // красный фон
                tv.setTextColor(Color.WHITE);
                allCorrect = false; // если ошибка - запоминаем
            }

        }

        // меняем видимость кнопок
        btnCheck.setVisibility(View.GONE);
        btnNext.setVisibility(View.VISIBLE);

        // Если ошибка - показываем правильный ответ
        if (!allCorrect) {
            String correctSentence = String.join(" ", task.getWords()); // собираем правильное предложение
            // показываем пользователю
            correctAnswerText.setText(correctSentence);
            correctAnswerText.setVisibility(View.VISIBLE);
        }
    }

}
