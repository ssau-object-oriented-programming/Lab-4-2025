import functions.*;
import functions.basic.*;
import functions.meta.*;

import java.io.*;

public class Main {

    // Метод для печати значений функции
    public static void printFunction(Function f, String name, double from, double to, double step) {
        System.out.println("\n=== " + name + " ===");

        for (double x = from; x <= to + 1e-12; x += step) {
            System.out.printf("x = %.3f | y = %.6f%n", x, f.getFunctionValue(x));
        }
    }

    public static void main(String[] args) {

        double PI = Math.PI;

        try {

            //Аналитические функции и Табулирование
            System.out.println("--- Sin и Cos как базовые и табулированные функции ---");
            Function sin = new Sin();
            Function cos = new Cos();

            printFunction(sin, "Sin(x)", 0, PI, 0.1);
            printFunction(cos, "Cos(x)", 0, PI, 0.1);

            TabulatedFunction tabSin = TabulatedFunctions.tabulate(sin, 0, PI, 10);
            TabulatedFunction tabCos = TabulatedFunctions.tabulate(cos, 0, PI, 10);

            printFunction(tabSin, "Табулированный Sin(x) (10 точек)", 0, PI, 0.1);
            printFunction(tabCos, "Табулированный Cos(x) (10 точек)", 0, PI, 0.1);

            //Мета-функции (Сумма квадратов)
            System.out.println("\n--- Мета-функции (Sin² + Cos²) ---");
            Function sin2 = Functions.power(sin, 2);
            Function cos2 = Functions.power(cos, 2);
            Function sumSq = Functions.sum(sin2, cos2);


            printFunction(sumSq, "Sin²(x) + Cos²(x)", 0, PI, 0.1);

            TabulatedFunction TabsumSq = TabulatedFunctions.tabulate(sumSq, 0, PI, 10);
            printFunction(TabsumSq, "Sin²(x) + Cos²(x)", 0, PI, 0.1);

            Function sumSq2 = Functions.sum(sin2, cos2);
            printFunction(sumSq, "tabSin²(x) + tabCos²(x)", 0, PI, 0.1);


            //Символьный I/O (Exp)
            System.out.println("\n--- Символьный I/O (Exp) ---");
            TabulatedFunction tabExp = TabulatedFunctions.tabulate(new Exp(), 0, 10, 11);
            printFunction(tabExp, "Созданная Exp(x)", 0, 10, 1);


            try (Writer writer = new FileWriter("C:\\Users\\admin\\IdeaProjects\\Laba 4\\Laba 4\\src\\exp.txt")) {
                TabulatedFunctions.writeTabulatedFunction(tabExp, writer);
                System.out.println("Экспонента записана в exp.txt");
            }

            TabulatedFunction readExp;
            try (Reader reader = new FileReader("exp.txt")) {
                readExp = TabulatedFunctions.readTabulatedFunction(reader);
                System.out.println("\nЭкспонента считана из exp.txt");
            }

            printFunction(readExp, "Считанная Exp(x)", 0, 10, 1);


            // Байтовый I/O (Log)
            System.out.println("\n--- Байтовый I/O (Log) ---");
            TabulatedFunction tabLog = TabulatedFunctions.tabulate(new Log(Math.E), 1, 10, 11);
            printFunction(tabLog, "Созданный Log(x)", 0, 10, 1);

            try (OutputStream out = new FileOutputStream("C:\\Users\\admin\\IdeaProjects\\Laba 4\\Laba 4\\src\\log.bin")) {
                TabulatedFunctions.outputTabulatedFunction(tabLog, out);
                System.out.println("Логарифм записан в log.bin");
            }

            TabulatedFunction readLog;
            try (InputStream in = new FileInputStream("C:\\Users\\admin\\IdeaProjects\\Laba 4\\Laba 4\\src\\log.bin")) {
                readLog = TabulatedFunctions.inputTabulatedFunction(in);
                System.out.println("\nЛогарифм считан из log.bin");
            }

            printFunction(readLog, "Считанный Log(x)", 1, 10, 1);

            //Стандартная Сериализация (Serializable)
            System.out.println("\n--- Стандартная Сериализация (Serializable) ---");


            //ArrayTabulatedFunction (тест логарифма от экспоненты)
            System.out.println("\n-- ArrayTabulatedFunction (ln(exp(x))");

            //Создание исходной функции (ln(exp(x)))
            Function expFunc = new Exp(); // exp(x)
            Function logFunc = new Log(Math.E); // ln(x) (натуральный логарифм)

            // f(x) = ln(exp(x)). Используем композицию
            Function lnExpFunc = Functions.composition(logFunc, expFunc);


            TabulatedFunction tabLnExpOriginal = TabulatedFunctions.tabulate(lnExpFunc, 0, 10, 11);
            String serialFileNameLnExp = "C:\\Users\\admin\\IdeaProjects\\Laba 4\\Laba 4\\src\\ln_exp_array_serial.ser";

            //Сериализация
            try (OutputStream fileOut = new FileOutputStream(serialFileNameLnExp)) {
                TabulatedFunctions.serialize(tabLnExpOriginal, fileOut);
                System.out.println("Array ln(exp(x)) сериализован в " + serialFileNameLnExp);
            }

            //Десериализация (Восстановление)
            TabulatedFunction tabLnExpRestored;
            try (InputStream fileIn = new FileInputStream(serialFileNameLnExp)) {
                tabLnExpRestored = TabulatedFunctions.deserialize(fileIn);
                System.out.println("Array ln(exp(x)) десериализован");
            }

            // Вывод и проверка
            System.out.println("\nРезультаты (Шаг 1, от 0 до 10):");
            System.out.println("   X   | Исходный Y (Original) | Считанный Y (Restored)");
            for (int i = 0; i <= 10; i++) {
                double x = (double) i;
                double yOriginal = tabLnExpOriginal.getFunctionValue(x);
                double yRestored = tabLnExpRestored.getFunctionValue(x);

                System.out.printf(" %.2f | %.9f             | %.9f%n", x, yOriginal, yRestored);
            }
            double xTest = 3.7; // Проверка промежуточной точки
            double yOriginalTest = tabLnExpOriginal.getFunctionValue(xTest);
            double yRestoredTest = tabLnExpRestored.getFunctionValue(xTest);
            boolean areEqual = Math.abs(yOriginalTest - yRestoredTest) < 1e-9;
            System.out.printf("\nПроверка промежуточной точки (X=%.1f): Исходный Y=%.9f, Восстановленный Y=%.9f%n",
                    xTest, yOriginalTest, yRestoredTest);
            System.out.println("Результаты совпадают: " + areEqual);

            // Ручная Сериализация (Externalizable)

            System.out.println("\n--- Ручная Сериализация (Externalizable) ---");

            //ArrayTabulatedFunctionExternalizable (ln(exp(x))
            //Создание мета-функции ln(exp(x))
            Function expFuncExt = new Exp();
            Function logFuncExt = new Log(Math.E);
            Function lnExpFuncExt = Functions.composition(logFuncExt, expFuncExt);

            ArrayTabulatedFunctionExternalizable arrayExtOriginal = TabulatedFunctionsExternalizable.tabulate(lnExpFuncExt, 0, 10, 11);

            String arrayExtFileName = "C:\\Users\\admin\\IdeaProjects\\Laba 4\\Laba 4\\src\\array_ext.bin";

            //Сохранение (Externalizable)
            try (OutputStream out = new FileOutputStream(arrayExtFileName)) {
                TabulatedFunctionsExternalizable.outputExternalizable(arrayExtOriginal, out);
                System.out.println("Array ln(exp(x)) (Externalizable) записан в " + arrayExtFileName);
            }

            //Восстановление
            ArrayTabulatedFunctionExternalizable arrayExtRestored;
            try (InputStream in = new FileInputStream(arrayExtFileName)) {
                arrayExtRestored = (ArrayTabulatedFunctionExternalizable) TabulatedFunctionsExternalizable.inputExternalizable(in);
                System.out.println("Array ln(exp(x)) (Externalizable) восстановлен.");
            }
            System.out.println("   X   | Исходный Y (Original) | Считанный Y (Restored)");
            for (int i = 0; i <= 10; i++) { // Шаг 1 (0, 1, 2, ..., 10)
                double x = (double) i;
                double yOriginal = lnExpFuncExt.getFunctionValue(x);
                double yRestored = arrayExtRestored.getFunctionValue(x);

                System.out.printf(" %.2f | %.9f             | %.9f%n", x, yOriginal, yRestored);
            }
            //Сравнение значений
            // Проверяем точку, которой не было в узлах
            double xExtTest = 3.7;
            double yExtOriginal = arrayExtOriginal.getFunctionValue(xExtTest);
            double yExtRestored = arrayExtRestored.getFunctionValue(xExtTest);

            System.out.printf("Проверка (X=%.1f): Исходный Y=%.9f, Восстановленный Y=%.9f%n",
                    xExtTest, yExtOriginal, yExtRestored);
            System.out.println("Результаты совпадают: " + (Math.abs(yExtOriginal - yExtRestored) < 1e-9));

        } catch (IOException e) {
            System.err.println("Ошибка ввода/вывода (IO): " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Ошибка десериализации: класс не найден! " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка аргументов: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Непредвиденная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}