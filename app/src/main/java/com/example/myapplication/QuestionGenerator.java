package com.example.myapplication;

import java.util.Random;

public class QuestionGenerator {
    private static Random random = new Random();

    // Уникальные вопросы для каждой комнаты (6 комнат × 2 задания = 12 уникальных вопросов)
    private static String[][] roomQuestions = {
            // Комната 1
            {
                    "Сколько будет 15 × 4?",
                    "Чему равен периметр квадрата со стороной 5 см?"
            },
            // Комната 2
            {
                    "Если 3x = 21, то x равен?",
                    "Сколько градусов в прямом угле?"
            },
            // Комната 3
            {
                    "Чему равна площадь прямоугольника 6×8?",
                    "Сколько будет 144 ÷ 12?"
            },
            // Комната 4
            {
                    "Решите уравнение: 2x² - 8 = 0, x = ?",
                    "Чему равен синус 30 градусов?"
            },
            // Комната 5
            {
                    "Найдите гипотенузу прямоугольного треугольника с катетами 3 и 4",
                    "Чему равно √144?"
            },
            // Комната 6
            {
                    "Решите: (x-2)(x+3)=0, меньший x = ?",
                    "Чему равен квадрат числа 11?"
            }
    };

    private static String[][] roomAnswers = {
            // Комната 1
            {"60", "20"},
            // Комната 2
            {"7", "90"},
            // Комната 3
            {"48", "12"},
            // Комната 4
            {"2", "0.5"},
            // Комната 5
            {"5", "12"},
            // Комната 6
            {"-3", "121"}
    };

    public static Question generateQuestion(int roomId) {
        if (roomId >= 0 && roomId < 6) {
            // Для каждой комнаты используем свои уникальные вопросы
            int questionIndex = random.nextInt(2); // 0 или 1 - выбираем один из двух вопросов комнаты
            return new Question(roomQuestions[roomId][questionIndex], roomAnswers[roomId][questionIndex]);
        }

        // Запасной вариант
        return new Question("Сколько будет 2 + 2?", "4");
    }

    public static Question generateUrgentQuestion() {
        // Срочные задания - простые математические из первых комнат
        int room = random.nextInt(3);
        int questionIndex = random.nextInt(2);
        return new Question("СРОЧНО! " + roomQuestions[room][questionIndex], roomAnswers[room][questionIndex]);
    }
}