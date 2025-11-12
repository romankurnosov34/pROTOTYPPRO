package com.example.myapplication;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;
    private int stationHealth = 100;
    private int coins = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Полноэкранный режим
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        gameView = new GameView(this);
        setContentView(gameView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.pause();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
        }
    }

    public class GameView extends SurfaceView implements Runnable {
        private Thread gameThread;
        private volatile boolean playing;
        private SurfaceHolder surfaceHolder;
        private Paint paint;
        private Canvas canvas;

        // Игровые объекты
        private Player player;
        private List<Room> rooms;
        private int currentRoom = 0;
        private List<TaskZone> taskZones;
        private List<Door> doors;

        // Управление
        private Joystick joystick;

        // Флаги состояния игры
        private boolean isDialogShowing = false;
        private boolean isGameOver = false;
        private boolean isGameWon = false;

        // Таймер для срочных заданий
        private Handler urgentTaskHandler;
        private static final long URGENT_TASK_INTERVAL = 600000; // 10 минут

        // Размеры экрана
        private int screenWidth;
        private int screenHeight;

        // Отслеживание активной зоны задания
        private TaskZone activeTaskZone = null;
        private boolean wasInTaskZone = false;

        public GameView(GameActivity context) {
            super(context);
            surfaceHolder = getHolder();
            paint = new Paint();

            // Используем дефолтные размеры, они обновятся при первой отрисовке
            screenWidth = 1920;
            screenHeight = 1080;

            initializeGame();
            setupUrgentTasks();
        }

        private void initializeGame() {
            // Создаем игрока (енота) - центр экрана
            player = new Player(screenWidth / 2, screenHeight / 2, 8);
            player.setScreenBounds(screenWidth, screenHeight);

            // Создаем джойстик (слева внизу)
            joystick = new Joystick(150, screenHeight - 150, 100, 50);

            // Инициализируем комнаты и задания
            initializeRooms();
            initializeTaskZones();
            initializeDoors();
        }

        private void initializeRooms() {
            rooms = new ArrayList<>();
            // Создаем 6 комнат с разными фонами
            for (int i = 0; i < 6; i++) {
                rooms.add(new Room(i));
            }
        }

        private void initializeTaskZones() {
            taskZones = new ArrayList<>();
            Random random = new Random();

            // Создаем по 2 задания в каждой комнате
            for (int roomId = 0; roomId < 6; roomId++) {
                for (int i = 0; i < 2; i++) {
                    int x = 200 + i * (screenWidth - 400);
                    int y = 150 + random.nextInt(screenHeight - 300);
                    taskZones.add(new TaskZone(x, y, 80, roomId));
                }
            }
        }

        private void initializeDoors() {
            doors = new ArrayList<>();
            // Создаем двери между комнатами (справа по центру)
            for (int i = 0; i < 5; i++) {
                doors.add(new Door(screenWidth - 100, screenHeight / 2 - 75, 80, 150, i, i + 1));
            }
        }

        private void setupUrgentTasks() {
            urgentTaskHandler = new Handler();
            urgentTaskHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!isGameOver && !isGameWon) {
                        showUrgentTask();
                    }
                    urgentTaskHandler.postDelayed(this, URGENT_TASK_INTERVAL);
                }
            }, URGENT_TASK_INTERVAL);
        }

        @Override
        public void run() {
            while (playing) {
                if (player != null && !isGameOver && !isGameWon) {
                    update();
                }
                if (surfaceHolder != null) {
                    draw();
                }
                controlFPS();
            }
        }

        private void update() {
            // Обновляем движение игрока
            player.update(joystick);

            // Проверяем, находится ли игрок в зоне задания
            boolean isInTaskZone = false;
            TaskZone currentTaskZone = null;

            for (TaskZone task : taskZones) {
                if (task.getRoomId() == currentRoom && !task.isCompleted() &&
                        task.contains(player.getX(), player.getY())) {
                    isInTaskZone = true;
                    currentTaskZone = task;
                    break;
                }
            }

            // Если игрок вошел в зону задания и ранее не был в ней
            if (isInTaskZone && !wasInTaskZone && currentTaskZone != null && !isDialogShowing) {
                activeTaskZone = currentTaskZone;
                showTaskAcceptDialog(currentTaskZone);
            }

            // Если игрок вышел из зоны задания
            if (!isInTaskZone && wasInTaskZone) {
                activeTaskZone = null;
            }

            wasInTaskZone = isInTaskZone;

            // Проверяем столкновения с заданиями только если диалог не открыт
            if (!isDialogShowing) {
                checkDoorCollisions();
            }
        }

        private void draw() {
            if (!surfaceHolder.getSurface().isValid()) {
                return;
            }

            canvas = surfaceHolder.lockCanvas();
            if (canvas == null) return;

            // Обновляем размеры экрана при первой отрисовке
            if (screenWidth != canvas.getWidth() || screenHeight != canvas.getHeight()) {
                screenWidth = canvas.getWidth();
                screenHeight = canvas.getHeight();
                player.setScreenBounds(screenWidth, screenHeight);
                joystick = new Joystick(150, screenHeight - 150, 100, 50);
            }

            canvas.drawColor(Color.BLACK);

            // Рисуем текущую комнату
            if (rooms != null && currentRoom < rooms.size()) {
                rooms.get(currentRoom).draw(canvas, screenWidth, screenHeight);
            }

            // Рисуем задания в текущей комнате
            if (taskZones != null) {
                for (TaskZone task : taskZones) {
                    if (task.getRoomId() == currentRoom && !task.isCompleted()) {
                        task.draw(canvas);
                    }
                }
            }

            // Рисуем двери
            if (doors != null) {
                for (Door door : doors) {
                    if (door.getFromRoom() == currentRoom) {
                        door.draw(canvas);
                    }
                }
            }

            // Рисуем игрока
            if (player != null) {
                player.draw(canvas);
            }

            // Рисуем джойстик
            if (joystick != null) {
                joystick.draw(canvas);
            }

            // Рисуем UI
            drawUI(canvas);

            surfaceHolder.unlockCanvasAndPost(canvas);
        }

        private void drawUI(Canvas canvas) {
            paint.setColor(Color.WHITE);
            paint.setTextSize(40);

            // Здоровье станции
            canvas.drawText("Прочность: " + stationHealth + "%", 50, 50, paint);

            // Валюта
            canvas.drawText("Монеты: " + coins, 50, 100, paint);

            // Текущие задания
            int tasksInRoom = getTasksInCurrentRoom();
            int completedTasks = getCompletedTasksInCurrentRoom();
            canvas.drawText("Задания: " + completedTasks + "/" + tasksInRoom, 50, 150, paint);

            // Номер комнаты
            canvas.drawText("Комната: " + (currentRoom + 1) + "/6", 50, 200, paint);
        }

        private void controlFPS() {
            try {
                Thread.sleep(17); // ~60 FPS
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (isGameOver || isGameWon) {
                return true; // Игнорируем касания после окончания игры
            }

            int action = event.getActionMasked();
            int pointerIndex = event.getActionIndex();
            int pointerId = event.getPointerId(pointerIndex);

            switch (action) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_POINTER_DOWN:
                    // Новое касание - создаем джойстик в этой точке
                    if (!joystick.isPressed()) {
                        joystick.setPressed(true, event.getX(pointerIndex), event.getY(pointerIndex), pointerId);
                    }
                    break;

                case MotionEvent.ACTION_MOVE:
                    // Обновляем все активные касания
                    for (int i = 0; i < event.getPointerCount(); i++) {
                        if (event.getPointerId(i) == joystick.getPointerId()) {
                            joystick.setPressed(true, event.getX(i), event.getY(i), event.getPointerId(i));
                        }
                    }
                    break;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_POINTER_UP:
                    // Отпускаем джойстик если это его касание
                    if (pointerId == joystick.getPointerId()) {
                        joystick.setPressed(false, 0, 0, pointerId);
                    }
                    break;

                case MotionEvent.ACTION_CANCEL:
                    joystick.setPressed(false, 0, 0, joystick.getPointerId());
                    break;
            }
            return true;
        }

        private void checkDoorCollisions() {
            for (Door door : doors) {
                if (door.getFromRoom() == currentRoom && door.contains(player.getX(), player.getY())) {
                    if (door.isLocked()) {
                        // Проверяем выполнены ли все задания в комнате
                        if (areAllTasksCompletedInRoom(currentRoom)) {
                            door.unlock();
                            moveToNextRoom(door.getToRoom());
                        }
                    } else {
                        moveToNextRoom(door.getToRoom());
                    }
                    break;
                }
            }
        }

        private void moveToNextRoom(int nextRoom) {
            currentRoom = nextRoom;
            player.setX(100);
            player.setY(screenHeight / 2);
            activeTaskZone = null;
            wasInTaskZone = false;

            // Проверяем победу (все комнаты пройдены)
            if (currentRoom == 5 && areAllTasksCompletedInRoom(5)) {
                checkVictory();
            }
        }

        private void showTaskAcceptDialog(final TaskZone task) {
            if (isDialogShowing || isGameOver || isGameWon) {
                return;
            }

            isDialogShowing = true;

            runOnUiThread(() -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
                builder.setTitle("Обнаружено задание");
                builder.setMessage("Хотите выполнить это задание?");
                builder.setCancelable(true);

                builder.setPositiveButton("Взять задание", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        isDialogShowing = false;
                        // Только после подтверждения начинаем задание
                        startTask(task);
                    }
                });

                builder.setNegativeButton("Отмена", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Без штрафов - просто закрываем диалог
                        isDialogShowing = false;
                        // Игрок может снова увидеть диалог, только выйдя и зайдя в зону
                    }
                });

                builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        // Без штрафов при отмене
                        isDialogShowing = false;
                    }
                });

                builder.show();
            });
        }

        private void startTask(TaskZone task) {
            if (isDialogShowing || isGameOver || isGameWon) {
                return;
            }

            isDialogShowing = true;
            Question question = QuestionGenerator.generateQuestion(currentRoom);
            runOnUiThread(() -> showTaskQuestionDialog(question, task));
        }

        private void showTaskQuestionDialog(Question question, final TaskZone task) {
            AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
            builder.setTitle("Задание " + (currentRoom + 1));
            builder.setMessage(question.getQuestion());
            builder.setCancelable(false); // Нельзя отменить - только ответить

            final android.widget.EditText input = new android.widget.EditText(GameActivity.this);
            builder.setView(input);

            builder.setPositiveButton("Ответить", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    String answer = input.getText().toString();
                    checkAnswer(answer, question, task);
                    isDialogShowing = false;
                }
            });

            builder.show();
        }

        private void showUrgentTask() {
            if (isDialogShowing || isGameOver || isGameWon) {
                return;
            }

            isDialogShowing = true;
            Question urgentQuestion = QuestionGenerator.generateUrgentQuestion();

            runOnUiThread(() -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
                builder.setTitle("СРОЧНОЕ ЗАДАНИЕ!");
                builder.setMessage(urgentQuestion.getQuestion());
                builder.setCancelable(false);

                final android.widget.EditText input = new android.widget.EditText(GameActivity.this);
                builder.setView(input);

                builder.setPositiveButton("Ответить", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String answer = input.getText().toString();
                        checkUrgentAnswer(answer, urgentQuestion);
                        isDialogShowing = false;
                    }
                });

                builder.show();
            });
        }

        private void checkAnswer(String userAnswer, Question question, TaskZone task) {
            if (question.checkAnswer(userAnswer)) {
                task.setCompleted(true);
                coins += 10;
                if (stationHealth < 100) {
                    stationHealth = Math.min(100, stationHealth + 5);
                }
                showToast("Правильно! +10 монет, +5% прочности");

                // Проверяем победу после выполнения задания
                if (currentRoom == 5 && areAllTasksCompletedInRoom(5)) {
                    checkVictory();
                }
            } else {
                task.decrementAttempts();
                if (task.getAttempts() <= 0) {
                    // После 2 неправильных ответов задание НЕ пропадает, но наносит урон
                    stationHealth -= 15;
                    showToast("Неправильно! Попыток больше нет. -15% прочности");
                    checkGameOver();
                } else {
                    // Еще есть попытки
                    stationHealth -= 5;
                    showToast("Неправильно! Осталось попыток: " + task.getAttempts() + ". -5% прочности");
                    checkGameOver();
                }
            }
        }

        private void showToast(final String message) {
            runOnUiThread(() -> {
                android.widget.Toast.makeText(GameActivity.this, message, android.widget.Toast.LENGTH_SHORT).show();
            });
        }

        private void checkUrgentAnswer(String userAnswer, Question question) {
            if (!question.checkAnswer(userAnswer)) {
                stationHealth -= 10;
                checkGameOver();
            }
        }

        private void checkGameOver() {
            if (stationHealth <= 0 && !isGameOver) {
                isGameOver = true;
                urgentTaskHandler.removeCallbacksAndMessages(null); // Останавливаем таймер

                runOnUiThread(() -> {
                    AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
                    builder.setTitle("Игра окончена");
                    builder.setMessage("Станция разрушена! Ваша команда не вернется...\n\nНабрано монет: " + coins);
                    builder.setPositiveButton("В меню", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    });
                    builder.setCancelable(false);
                    builder.show();
                });
            }
        }

        private void checkVictory() {
            if (!isGameWon && areAllTasksCompletedInRoom(5)) {
                isGameWon = true;
                urgentTaskHandler.removeCallbacksAndMessages(null);

                runOnUiThread(() -> {
                    Intent victoryIntent = new Intent(GameActivity.this, VictoryActivity.class);
                    victoryIntent.putExtra("stationHealth", stationHealth);
                    victoryIntent.putExtra("coins", coins);
                    startActivity(victoryIntent);
                    finish();
                });
            }
        }

        private boolean areAllTasksCompletedInRoom(int roomId) {
            for (TaskZone task : taskZones) {
                if (task.getRoomId() == roomId && !task.isCompleted()) {
                    return false;
                }
            }
            return true;
        }

        private int getTasksInCurrentRoom() {
            if (taskZones == null) return 0;
            int count = 0;
            for (TaskZone task : taskZones) {
                if (task.getRoomId() == currentRoom) {
                    count++;
                }
            }
            return count;
        }

        private int getCompletedTasksInCurrentRoom() {
            if (taskZones == null) return 0;
            int count = 0;
            for (TaskZone task : taskZones) {
                if (task.getRoomId() == currentRoom && task.isCompleted()) {
                    count++;
                }
            }
            return count;
        }

        public void pause() {
            playing = false;
            try {
                if (gameThread != null) {
                    gameThread.join();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        public void resume() {
            playing = true;
            if (gameThread == null || !gameThread.isAlive()) {
                gameThread = new Thread(this);
                gameThread.start();
            }
        }
    }
}