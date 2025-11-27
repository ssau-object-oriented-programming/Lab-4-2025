import functions.Function;
import functions.Functions;
import functions.TabulatedFunction;
import functions.TabulatedFunctions;
import functions.basic.Cos;
import functions.basic.Exp;
import functions.basic.Log;
import functions.basic.Sin;

import java.io.*;

public class FunctionTest {
    public static void main(String[] args) {
        try {
            // 1. Тестирование Sin и Cos
            System.out.println("=== Тестирование Sin и Cos ===");
            testSinAndCos();

            // 2. Тестирование табулированных функций
            System.out.println("\n=== Тестирование табулированных функций ===");
            testTabulatedFunctions();

            // 3. Тестирование суммы квадратов
            System.out.println("\n=== Тестирование суммы квадратов ===");
            testSumOfSquares();

            // 4. Тестирование записи/чтения экспоненты
            System.out.println("\n=== Тестирование экспоненты ===");
            testExponential();

            // 5. Тестирование записи/чтения логарифма
            System.out.println("\n=== Тестирование логарифма ===");
            testLogarithm();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void testSinAndCos() {
        Sin sin = new Sin();
        Cos cos = new Cos();

        double start = 0;
        double end = Math.PI;
        double step = 0.1;

        System.out.println("x\t\tSin(x)\t\tCos(x)");
        for (double x = start; x <= end + 1e-10; x += step) {
            double sinValue = sin.getFunctionValue(x);
            double cosValue = cos.getFunctionValue(x);
            System.out.printf("%.3f\t\t%.6f\t\t%.6f%n", x, sinValue, cosValue);
        }
    }

    private static void testTabulatedFunctions() {
        Sin sin = new Sin();
        Cos cos = new Cos();

        double start = 0;
        double end = Math.PI;
        int pointsCount = 10;

        // Создаем табулированные функции
        TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sin, start, end, pointsCount);
        TabulatedFunction tabulatedCos = TabulatedFunctions.tabulate(cos, start, end, pointsCount);

        double step = 0.1;
        System.out.println("x\t\tSin\t\tTabSin\t\tCos\t\tTabCos");
        for (double x = start; x <= end + 1e-10; x += step) {
            double sinValue = sin.getFunctionValue(x);
            double cosValue = cos.getFunctionValue(x);
            double tabSinValue = tabulatedSin.getFunctionValue(x);
            double tabCosValue = tabulatedCos.getFunctionValue(x);

            System.out.printf("%.3f\t\t%.6f\t\t%.6f\t\t%.6f\t\t%.6f%n",
                    x, sinValue, tabSinValue, cosValue, tabCosValue);
        }
    }

    private static void testSumOfSquares() {
        Sin sin = new Sin();
        Cos cos = new Cos();

        double start = 0;
        double end = Math.PI;

        // Тестируем с разным количеством точек
        int[] pointsCounts = { 5, 10, 20, 50 };

        for (int pointsCount : pointsCounts) {
            System.out.println("\nКоличество точек: " + pointsCount);

            TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sin, start, end, pointsCount);
            TabulatedFunction tabulatedCos = TabulatedFunctions.tabulate(cos, start, end, pointsCount);

            // Создаем функцию суммы квадратов
            Function sinSquared = Functions.power(tabulatedSin, 2);
            Function cosSquared = Functions.power(tabulatedCos, 2);
            Function sumOfSquares = Functions.sum(sinSquared, cosSquared);

            double step = 0.1;
            System.out.println("x\t\tSin²+Cos²");
            for (double x = start; x <= end + 1e-10; x += step) {
                try {
                    double value = sumOfSquares.getFunctionValue(x);
                    System.out.printf("%.3f\t\t%.6f%n", x, value);
                } catch (IllegalArgumentException e) {
                    System.out.printf("%.3f\t\tERROR: %s%n", x, e.getMessage());
                }
            }
        }
    }

    private static void testExponential() throws IOException {
        Exp exp = new Exp();
        double start = 0;
        double end = 10;
        int pointsCount = 11;

        // Создаем табулированную экспоненту
        TabulatedFunction tabulatedExp = TabulatedFunctions.tabulate(exp, start, end, pointsCount);

        // Записываем в файл
        String filename = "exponential.txt";
        try (FileWriter writer = new FileWriter(filename)) {
            TabulatedFunctions.writeTabulatedFunction(tabulatedExp, writer);
        }
        
        // Читаем из файла
        TabulatedFunction readExp;
        try (FileReader reader = new FileReader(filename)) {
            readExp = TabulatedFunctions.readTabulatedFunction(reader);
        }
        // Сравниваем значения
        System.out.println("x\t\tИсходная\t\tИз файла");
        for (double x = start; x <= end + 1e-10; x += 1.0) {
            double original = tabulatedExp.getFunctionValue(x);
            double fromFile = readExp.getFunctionValue(x);
            System.out.printf("%.1f\t\t%.6f\t\t%.6f%n", x, original, fromFile);
        }

        // Выводим содержимое файла
        System.out.println("\nСодержимое файла " + filename + ":");
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        }
    }

    private static void testLogarithm() throws IOException {
        Log log = new Log(Math.E); // Натуральный логарифм
        double start = 0.1; // Логарифм определен для x > 0
        double end = 10;
        int pointsCount = 11;

        // Создаем табулированный логарифм
        TabulatedFunction tabulatedLog = TabulatedFunctions.tabulate(log, start, end, pointsCount);

        // Записываем в бинарный файл
        String filename = "logarithm.bin";
        try (FileOutputStream out = new FileOutputStream(filename)) {
            TabulatedFunctions.outputTabulatedFunction(tabulatedLog, out);
        }

        // Читаем из бинарного файла
        TabulatedFunction readLog;
        try (FileInputStream in = new FileInputStream(filename)) {
            readLog = TabulatedFunctions.inputTabulatedFunction(in);
        }

        // Сравниваем значения
        System.out.println("x\t\tИсходная\t\tИз файла");
        double step = (end - start) / (pointsCount - 1);
        for (int i = 0; i < pointsCount; i++) {
            double x = start + i * step;
            double original = tabulatedLog.getFunctionValue(x);
            double fromFile = readLog.getFunctionValue(x);
            System.out.printf("%.1f\t\t%.6f\t\t%.6f%n", x, original, fromFile);
        }

        // Анализируем размеры файлов
        File textFile = new File("exponential.txt");
        File binaryFile = new File("logarithm.bin");

        System.out.println("\nСравнение форматов:");
        System.out.println("Текстовый файл: " + textFile.length() + " байт");
        System.out.println("Бинарный файл: " + binaryFile.length() + " байт");
    }
}

