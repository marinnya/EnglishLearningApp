package com.example.englishlearningapp1;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.englishlearningapp1.data.Task;
import com.example.englishlearningapp1.ui.home.HomeFragment;
import com.example.englishlearningapp1.ui.matching.MatchingFragment;
import com.example.englishlearningapp1.ui.result.ResultFragment;
import com.example.englishlearningapp1.ui.sentence.SentenceFragment;
import com.example.englishlearningapp1.ui.yesno.YesNoFragment;
import com.example.englishlearningapp1.viewmodel.CourseViewModel;

public class MainActivity extends AppCompatActivity {

    private CourseViewModel viewModel; // поле, в котором будет храниться один экземпляр CourseViewModel

    // вызывается один раз при создании Activity, здесь инициализируется все приложение
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) { //
        super.onCreate(savedInstanceState); // вызывает onCreate родительского класса
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider( // объект, который управляет жизненным циклом ViewModel
                this, // MainActivity — владелец ViewModel, т.е. ViewModel живёт пока жива Activity
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()) // умеет передавать Application в ViewModel
        ).get(CourseViewModel.class); // создаёт ViewModel один раз (при повторных вызовах возвращает тот же экземпляр)

        // загрузка уровней
        viewModel.loadLevelsIfEmpty();

        // запускает загрузку слов из words.json (если таблица пустая), вызывается один раз при старте приложения
        viewModel.loadWordsIfEmpty();
        //viewModel.loadSentencesIfEmpty(); // загружаем предложения

        // всегда сначала показываем HomeFragment
        showHome();

        // Подписка на текущие задания
        // подписывает экран на изменения текущего задания, и при каждом изменении автоматически вызывает метод showFragmentForTask
        viewModel.getCurrentTaskLiveData().observe(this, this::showFragmentForTask);
    }


    // навигация: метод для показа главного экрана
    private void showHome() {
        getSupportFragmentManager() // получаем менеджер фрагментов Activity
                .beginTransaction() // начинаем транзакцию (изменение UI)
                .replace(R.id.container, new HomeFragment()) // заменяем содержимое container, создаём новый HomeFragment
                .commit(); // применяем изменения
    }

    // вызывается каждый раз, когда меняется задание
    private void showFragmentForTask(Task task) {
        Fragment fragment; // объявляем переменную под фрагмент

        // если задания закончились, показываем экарн результата
        if (task == null) {
            fragment = new ResultFragment();
        } else { // иначе смотрим на тип задания и запускаем соответсвующий фрагмент
            switch (task.getType()) {
                case YES_NO:
                    fragment = new YesNoFragment();
                    break;
                case MATCHING:
                    fragment = new MatchingFragment();
                    break;
                case SENTENCE:   // добавляем обработку SentenceTask
                    fragment = new SentenceFragment();
                    break;
                default:
                    fragment = new ResultFragment();
                    break;
            }
        }

        // Показ выбранного фрагмента (меняем экран)
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }

    // Вызывается из фрагментов (Next / Ответ)
    /*public void showNext() {
        viewModel.nextTask();
    }*/

    // Метод для доступа к ViewModel (из фрагментов)
    public CourseViewModel getViewModel() {
        return viewModel;
    }


    /*public void restartCourse() {
        viewModel.restartLastCourse();
    }*/


    public void goToHome() {
        viewModel.reset(); // очищает задания и историю
        showHome(); // возвращает на главный экран
    }

}
