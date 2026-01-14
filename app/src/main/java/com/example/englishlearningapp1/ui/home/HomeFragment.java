package com.example.englishlearningapp1.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishlearningapp1.MainActivity;
import com.example.englishlearningapp1.R;
import com.example.englishlearningapp1.data.Level;
import com.example.englishlearningapp1.data.TaskType;
import com.example.englishlearningapp1.ui.stats.StatsFragment;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;

public class HomeFragment extends Fragment {

    private CourseViewModel viewModel; // ссылка на CourseViewModel (для чтения уровня, запуска заданий)

    @Nullable
    @Override
    public View onCreateView( // метод создания интерфейса фрагмента
            @NonNull LayoutInflater inflater, // превращает XML в реальные View
            @Nullable ViewGroup container, // родитель, куда будет вставлен фрагмент
            @Nullable Bundle savedInstanceState // данные для восстановления состояния (если есть)
    ) {

        // создание View, связь с fragment_home.xml
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Получаем ViewModel из MainActivity
        // ViewModel одна на Activity, а не на Fragment, поэтому уровень, прогресс и т.д. сохраняются при переключении фрагментов
        viewModel = ((MainActivity) requireActivity()).getViewModel();


        // Выбор уровня, ищем RadioGroup в разметке
        RadioGroup radioGroup = view.findViewById(R.id.radioGroupLevel);

        // восстанавливаем выбранный уровень
        switch (viewModel.getUserLevel()) { // берём текущий уровень из ViewModel
            case ELEMENTARY: // если уровень легкий, то выделяем RadioButton "Лёгкий"
                radioGroup.check(R.id.rbEasy);
                break;
            case INTERMEDIATE:
                radioGroup.check(R.id.rbMedium);
                break;
            case ADVANCED:
                radioGroup.check(R.id.rbHard);
                break;
        }

        // Сохраняем выбор пользователя
        // слушатель вызывается каждый раз, когда пользователь меняет выбор
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbEasy) { // пользователь выбрал легкий
                viewModel.setLevel(Level.ELEMENTARY); // сохраняем уровень в ViewModel
            } else if (checkedId == R.id.rbMedium) {
                viewModel.setLevel(Level.INTERMEDIATE);
            } else if (checkedId == R.id.rbHard) {
                viewModel.setLevel(Level.ADVANCED);
            }
        });


        // Кнопки заданий
        Button btnYesNo = view.findViewById(R.id.btnYesNo); // находим кнопку
        // по нажатию создаются задания типа YES/NO и начинается курс
        btnYesNo.setOnClickListener(v ->
                viewModel.startTaskType(TaskType.YES_NO)
        );

        Button btnMatching = view.findViewById(R.id.btnMatching);
        btnMatching.setOnClickListener(v ->
                viewModel.startTaskType(TaskType.MATCHING)
        );

        Button btnSentence = view.findViewById(R.id.btnSentence);
        btnSentence.setOnClickListener(v -> {
            viewModel.startTaskType(TaskType.SENTENCE);
        });


        Button btnMarathon = view.findViewById(R.id.btnMarathon);
        btnMarathon.setOnClickListener(v ->
                viewModel.startMarathon()
        );

        Button btnStats = view.findViewById(R.id.btnStats); // находим кнопку статистики
        btnStats.setOnClickListener(v -> // обработчик клика
                // возвращает Activity, в которой сейчас находится фрагмент (MainActivity)
                requireActivity()
                        // получаем FragmentManager для работы с добавлением, удалением, заменой фрагментов
                        .getSupportFragmentManager()
                        .beginTransaction()
                        // создаётся новый экземпляр фрагмента статистики, добавляет StatsFragment вместо удаленного текущего фрагмента из container
                        .replace(R.id.container, new StatsFragment())
                        .commit() // применяем транзацию, удаляем старый фрагмент, добавляем новый, перерисовываем UI
        );

        return view;
    }
}
