package com.example.englishlearningapp1.ui.stats;


import static com.example.englishlearningapp1.data.Level.ELEMENTARY;
import static com.example.englishlearningapp1.data.Level.INTERMEDIATE;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.englishlearningapp1.MainActivity;
import com.example.englishlearningapp1.R;
import com.example.englishlearningapp1.data.Level;
import com.example.englishlearningapp1.data.database.AppDatabase;
import com.example.englishlearningapp1.data.entity.TrainingResultEntity;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;

import java.util.List;

public class StatsFragment extends Fragment {

    public StatsFragment() {
        super(R.layout.fragment_stats);
    }

    // Создаём объект SimpleDateFormat для форматирования даты из миллисекунд (timestamp) в формат "дд.мм.гггг"
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()); // используем локаль устройства, чтобы правильно отображались даты


    // преобразование режима (названий из бд)
    private String formatMode(String mode) {
        if (mode == null) return "";

        switch (mode) {
            case "YES_NO": return "Да / Нет";
            case "SPELLING": return "Правописание";
            case "MATCHING": return "Сопоставление";
            case "SENTENCE": return "Предложения";
            case "Марафон": return "Марафон";
            default: return mode;
        }
    }

    // форматирование уровня для отображения
    private String formatLevel(Level level) {
        if (level == null) return "";
        switch (level) {
            case ELEMENTARY: return "Elementary";
            case INTERMEDIATE: return "Intermediate";
            case ADVANCED: return "Advanced";
            default: return "";
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация View
        TextView levelText = view.findViewById(R.id.levelText);
        TextView bestPercent = view.findViewById(R.id.bestPercentText);
        TextView bestMode = view.findViewById(R.id.bestModeText);
        LinearLayout otherResults = view.findViewById(R.id.otherResultsContainer);
        Button btnHome = view.findViewById(R.id.btnHome);

        // Получение ViewModel, которая хранит данные пользователя и результаты
        CourseViewModel viewModel = new ViewModelProvider(requireActivity()).get(CourseViewModel.class);

        // для Room (получение уровня и приведение к строке)
        //String level = viewModel.getLevelString();

        int levelId = viewModel.getUserLevelId();


        // для UI
        levelText.setText(formatLevel(viewModel.getLevel()));


        // Получаем объект Room Database, чтобы читать результаты из таблицы training_results
        AppDatabase db = AppDatabase.getDatabase(requireContext());

        // Создаём новый поток, чтобы не блокировать UI при обращении к базе данных.
        new Thread(() -> {
            /*List<TrainingResultEntity> results =
                    db.trainingResultDao().getTopResultsByLevel(level);*/

            // берёт 3 лучших результата по проценту
            /*List<TrainingResultEntity> bestResults =
                    db.trainingResultDao().getTopResultsByLevel(level);*/

            // берёт 3 лучших результата по проценту
            List<TrainingResultEntity> bestResults =
                    db.trainingResultDao().getTopResultsByLevel(levelId);

            // берёт последние 5 результатов по времени
            List<TrainingResultEntity> lastResults =
                    db.trainingResultDao().getLastResultsByLevel(levelId);


            // Обновление UI в главном потоке
            requireActivity().runOnUiThread(() -> {

                // ЛУЧШИЙ РЕЗУЛЬТАТ
                if (bestResults == null || bestResults.isEmpty()) {
                    bestPercent.setText("—");
                    bestMode.setText("Нет результатов");
                } else {
                    TrainingResultEntity best = bestResults.get(0); // берем первый элемент
                    bestPercent.setText(best.percent + "%");
                    bestMode.setText("в режиме \"" + formatMode(best.mode) + "\"");

                }

                // ПОСЛЕДНИЕ 5
                otherResults.removeAllViews(); // Очищаем контейнер otherResults

                // если данных нет
                if (lastResults == null || lastResults.isEmpty()) {
                    TextView tv = new TextView(requireContext());
                    tv.setText("Нет данных");
                    tv.setTextSize(14);
                    otherResults.addView(tv);
                    return;
                }

                // Цикл по последним результатам
                for (TrainingResultEntity r : lastResults) {

                    String percentPart = r.percent + "% ";
                    String modePart = "в режиме \"" + formatMode(r.mode) + "\" ";

                    String datePart = dateFormat.format(new Date(r.timestamp));

                    String fullText = percentPart + modePart + datePart; // объединяем все в одну строку

                    // Создание Spannable для цвета текста
                    SpannableString spannable = new SpannableString(fullText);

                    // процент — синий
                    spannable.setSpan(
                            new ForegroundColorSpan(
                                    ContextCompat.getColor(requireContext(), R.color.blue_main)
                            ),
                            0,
                            percentPart.length(),
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    );

                    // режим + дата — серые
                    spannable.setSpan(
                            new ForegroundColorSpan(
                                    ContextCompat.getColor(requireContext(), android.R.color.darker_gray)
                            ),
                            percentPart.length(),
                            fullText.length(),
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    );

                    // Создаём TextView, задаём текст с цветами, размер шрифта, отступы
                    TextView tv = new TextView(requireContext());
                    tv.setText(spannable);
                    tv.setTextSize(16);
                    tv.setPadding(0, 8, 0, 8);

                    otherResults.addView(tv); // Добавляем в контейнер otherResults
                }

            });

        }).start();

        // При нажатии вызываем метод Activity, который сбрасывает всё и показывает HomeFragment
        btnHome.setOnClickListener(v ->
                ((MainActivity) requireActivity()).goToHome()
        );
    }
}
