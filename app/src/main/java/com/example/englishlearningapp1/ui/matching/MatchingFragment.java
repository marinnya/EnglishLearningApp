package com.example.englishlearningapp1.ui.matching;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.englishlearningapp1.MainActivity;
import com.example.englishlearningapp1.R;
import com.example.englishlearningapp1.data.MatchingTask;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// Создаётся Fragment — экран для заданий типа Matching
public class MatchingFragment extends Fragment {

    // поля класса
    private MatchingTask task; // объект задания из ViewModel (список англ. слов, рус. слов, правильные пары)
    private CourseViewModel viewModel; // ссылка на общую ViewModel, чтобы получить текущее задание и отправить ответ submitAnswer

    // кладем последнее нажатое англ./рус. слово, пока пара не создана
    private TextView selectedEnglish;
    private TextView selectedRussian;

    // хранение созданных пар в формате ключ-значение
    private final Map<TextView, TextView> pairs = new HashMap<>();

    // хранит для какого английского слова какой цвет был использован (чтобы удалить пару/вернуть цвет обратно в пул)
    private final Map<TextView, Integer> pairColorMap = new HashMap<>();

    // массив доступных цветов
    private final int[] pairColors = {
            R.color.pair_blue,
            R.color.pair_purple,
            R.color.pair_orange,
            R.color.pair_green,
            R.color.pair_red
    };

    // набор уже использованных цветов, чтобы не назначить один цвет двум парам
    private final Set<Integer> usedColors = new HashSet<>();

    // Этот фрагмент использует layout fragment_matching.xml
    public MatchingFragment() {
        super(R.layout.fragment_matching);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Получаем ViewModel и задание (приводим его к типу MatchingTask)
        viewModel = ((MainActivity) requireActivity()).getViewModel();
        task = (MatchingTask) viewModel.getCurrentTask();

        // Находим элементы UI
        LinearLayout engContainer = view.findViewById(R.id.englishContainer);
        LinearLayout rusContainer = view.findViewById(R.id.russianContainer);
        Button btnCheck = view.findViewById(R.id.btnCheck);
        Button btnNext = view.findViewById(R.id.btnNext);
        ImageButton btnBack = view.findViewById(R.id.btnBack);

        // Заполняем английские слова
        for (String w : task.getEnglishWords()) { // перебираем список английских слов из задания
            TextView tv = createWord(w); // создаём TextView программно
            tv.setOnClickListener(v -> onEnglishClick(tv)); // при клике вызываем метод обработки английского слова
            engContainer.addView(tv); // добавляем слово на экран
        }

        // Заполняем русские слова
        for (String w : task.getRussianWords()) {
            TextView tv = createWord(w);
            tv.setOnClickListener(v -> onRussianClick(tv));
            rusContainer.addView(tv);
        }

        // при нажатии на кнопку "Проверить"
        btnCheck.setOnClickListener(v -> {
            checkAnswers(); // сравниваем пары пользователя с правильными
            btnCheck.setVisibility(View.GONE); // скрываем "Проверить"
            btnNext.setVisibility(View.VISIBLE); // показываем "Далее"
        });

        // обработчик кнопки назад
        btnBack.setOnClickListener(v -> {
            // сбрасываем курс (ничего не сохраняем)
            viewModel.reset();

            // возвращаемся на главный экран
            ((MainActivity) requireActivity()).goToHome();
        });

        // при нажатии на кнопку "Далее"
        btnNext.setOnClickListener(v -> {
            // собираем пары пользователя
            HashMap<String, String> userPairs = new HashMap<>();
            // превращаем TextView в String
            for (Map.Entry<TextView, TextView> e : pairs.entrySet()) {
                userPairs.put(e.getKey().getText().toString(), e.getValue().getText().toString());
            }
            // отправляем ответ в ViewModel (он проверит рпавильность и перейдет к следующему заданию)
            viewModel.submitAnswer(userPairs);
            /*((MainActivity) requireActivity()).showNext();*/
        });
    }

    // обработка кликов
    // если слово уже в паре, то удаляем ее
    private void onEnglishClick(TextView tv) {
        if (pairs.containsKey(tv) || pairs.containsValue(tv)) {
            removePair(tv);
            return;
        }

        // повторный клик отменяет выбор
        if (selectedEnglish == tv) {
            resetWord(tv);
            selectedEnglish = null;
            return;
        }

        // сохраняем выбор, пробуем создать пару
        resetTempSelection(selectedEnglish);
        selectedEnglish = tv;
        setTempSelected(tv);
        tryCreatePair();
    }

    // аналогично для клика по русскому слову
    private void onRussianClick(TextView tv) {
        if (pairs.containsKey(tv) || pairs.containsValue(tv)) {
            removePair(tv);
            return;
        }

        if (selectedRussian == tv) {
            resetWord(tv);
            selectedRussian = null;
            return;
        }

        resetTempSelection(selectedRussian);
        selectedRussian = tv;
        setTempSelected(tv);
        tryCreatePair();
    }

    // СОЗДАНИЕ ПАРЫ
    private void tryCreatePair() {
        if (selectedEnglish == null || selectedRussian == null) return; // проверяем наличие обоих слов

        // ищем свободный цвет
        Integer colorRes = null;
        for (int c : pairColors) {
            if (!usedColors.contains(c)) {
                colorRes = c;
                break;
            }
        }
        if (colorRes == null) return;

        int color = ContextCompat.getColor(requireContext(), colorRes);
        usedColors.add(colorRes); // помечаем цвет как использованный

        resetTempSelection(selectedEnglish);
        resetTempSelection(selectedRussian);

        // красим слова одним цветом
        applyColor(selectedEnglish, color);
        applyColor(selectedRussian, color);

        //сохраняем пару
        pairs.put(selectedEnglish, selectedRussian);
        pairColorMap.put(selectedEnglish, colorRes);

        // сбрасываем выбор
        selectedEnglish = null;
        selectedRussian = null;
    }

    // УДАЛЕНИЕ ПАРЫ
    private void removePair(TextView tv) {
        TextView other = null; // второе слово пары
        Integer colorRes = null; // ресурс цвета, которым была окрашена пара
        // находим второе слово пары, освобождаем цвет, возвращаем стандартный стиль
        if (pairs.containsKey(tv)) { // Проверяем: кликнули по английскому слову?
            other = pairs.get(tv); // получаем русское слово, связанное с этим английским
            colorRes = pairColorMap.get(tv); // получаем цвет, который был назначен этой паре
            pairs.remove(tv); // удаляем пару из pairs
            pairColorMap.remove(tv); // удаляем цвет
        } else { // иначе (если кликнули по русскому слову)
            for (Map.Entry<TextView, TextView> e : pairs.entrySet()) {
                if (e.getValue() == tv) {
                    other = e.getKey();
                    colorRes = pairColorMap.get(e.getKey());
                    pairs.remove(e.getKey());
                    pairColorMap.remove(e.getKey());
                    break;
                }
            }
        }

        // убеждаемся, что пара реально найдена
        if (other != null && colorRes != null) {
            usedColors.remove(colorRes); // освобождаем цвет
            // возвращаем оба слова к стандартному виду
            resetWord(tv);
            resetWord(other);
        }

        // сбрасываем временный выбор
        selectedEnglish = null;
        selectedRussian = null;
    }

    // ПРОВЕРКА отвтеов при нажатии на "Проверить"
    private void checkAnswers() {
        for (Map.Entry<TextView, TextView> e : pairs.entrySet()) { // перебираем все пары пользователя
            boolean correct = task.getCorrectPairs() // правильные пары из задания
                    .get(e.getKey().getText().toString()) // берем правильный перевод для англ. слова
                    .equals(e.getValue().getText().toString()); // сравниваем с тем что выбрал пользователь (результат true/false)

            // получаем цвет из ресуров, правильно-зеленый, нет-красный
            int color = ContextCompat.getColor(
                    requireContext(),
                    correct ? R.color.result_green : R.color.result_red
            );

            // красим оба слова одним цветом
            applyColor(e.getKey(), color);
            applyColor(e.getValue(), color);
        }
    }

    // UI
    private TextView createWord(String text) {
        TextView tv = new TextView(requireContext()); // создаём TextView программно
        tv.setText(text); // задаём текст слова
        tv.setTextSize(18); // размер шрифта
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.word_text_default)); // стандартный цвет текста

        // задаём фон с закруглёнными углами
        tv.setBackground(createBackground(
                ContextCompat.getColor(requireContext(), R.color.word_bg_default)
        ));

        // внутренние отступы
        tv.setPadding(48, 28, 48, 28);

        // параметры размещения внутри LinearLayout
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 16, 0, 16); // внешние отступы между словами
        tv.setLayoutParams(lp);

        tv.setStateListAnimator(null); // убираем стандартную анимацию нажатия
        tv.setSoundEffectsEnabled(false); // отключаем звук клика

        return tv; // возвращаем готовое слово
    }

    private GradientDrawable createBackground(int color) {
        GradientDrawable d = new GradientDrawable(); // создаём рисуемый фон
        d.setCornerRadius(32f); // закругляем углы
        d.setColor(color); // задаем цвет
        return d;
    }

    private void applyColor(TextView tv, int color) {
        ((GradientDrawable) tv.getBackground()).setColor(color);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.word_text_active));
    }

    private void resetWord(TextView tv) {
        ((GradientDrawable) tv.getBackground()).setColor( // меняем цвет фона
                ContextCompat.getColor(requireContext(), R.color.word_bg_default)
        );
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.word_text_default)); // делаем текст активным
        tv.setAlpha(1f); // убираем прозрачность
    }

    private void setTempSelected(TextView tv) {
        tv.setAlpha(0.85f);
    } // визуально показываем "выбрано"

    private void resetTempSelection(TextView tv) {
        if (tv != null) tv.setAlpha(1f);
    } // if (tv != null) tv.setAlpha(1f);

}
