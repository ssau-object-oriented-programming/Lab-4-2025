import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;
import java.nio.file.Files;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНАЯ РАБОТА №4: ФУНКЦИИ И СЕРИАЛИЗАЦИЯ ===\n");

        try {
            // Тест 1: Создание и работа с базовыми функциями
            System.out.println("ТЕСТ 1: БАЗОВЫЕ ФУНКЦИИ");
            testBasicFunctions();

            // Тест 2: Создание табулированных функций
            System.out.println("\nТЕСТ 2: ТАБУЛИРОВАННЫЕ ФУНКЦИИ");
            testTabulatedFunctions();

            // Тест 3: Комбинации функций
            System.out.println("\nТЕСТ 3: КОМБИНАЦИИ ФУНКЦИЙ");
            testFunctionCombinations();

            // Тест 4: Методы ввода-вывода
            System.out.println("\nТЕСТ 4: ВВОД-ВЫВОД ФУНКЦИЙ");
            testInputOutput();

            // Тест 5: Сериализация
            System.out.println("\nТЕСТ 5: СЕРИАЛИЗАЦИЯ");
            testSerialization();

            // Тест 6: Сравнение форматов хранения
            System.out.println("\nТЕСТ 6: СРАВНЕНИЕ ФОРМАТОВ ХРАНЕНИЯ");
            compareStorageFormats();

        } catch (Exception e) {
            System.err.println("Ошибка при выполнении тестов: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ================= ТЕСТ 1: БАЗОВЫЕ ФУНКЦИИ =================

    private static void testBasicFunctions() {
        System.out.println("1.1. Тригонометрические функции:");

        // Создаем функции sin, cos, tan
        Sin sinFunc = new Sin();
        Cos cosFunc = new Cos();
        Tan tanFunc = new Tan();

        // Проверяем область определения
        System.out.println("   Область определения:");
        System.out.println("   - Sin: (" + sinFunc.getLeftDomainBorder() + ", " + sinFunc.getRightDomainBorder() + ")");
        System.out.println("   - Cos: (" + cosFunc.getLeftDomainBorder() + ", " + cosFunc.getRightDomainBorder() + ")");
        System.out.println("   - Tan: (" + tanFunc.getLeftDomainBorder() + ", " + tanFunc.getRightDomainBorder() + ")");

        // Вычисляем значения в нескольких точках
        System.out.println("\n1.2. Значения функций в точках:");
        double[] testPoints = {0, Math.PI/6, Math.PI/4, Math.PI/3, Math.PI/2};

        for (double x : testPoints) {
            // Получаем значения функций
            double sinValue = sinFunc.getFunctionValue(x);
            double cosValue = cosFunc.getFunctionValue(x);
            double tanValue = tanFunc.getFunctionValue(x);

            // Форматируем вывод тангенса
            String tanOutput;
            if (Double.isNaN(tanValue)) {
                tanOutput = "не опр."; // не определено
            } else if (Math.abs(tanValue) > 1e6) {
                tanOutput = "∞";       // бесконечность
            } else {
                tanOutput = String.format("%.4f", tanValue); // обычное число
            }

            System.out.printf("   x = %.4f: sin = %.4f, cos = %.4f, tan = %s%n",
                    x, sinValue, cosValue, tanOutput);
        }

        System.out.println("\n1.3. Экспонента и логарифм:");

        // Создаем экспоненту и логарифм
        Exp expFunc = new Exp();
        Log logFunc = new Log(Math.E); // Натуральный логарифм
        Log log10Func = new Log(10);   // Десятичный логарифм

        System.out.println("   Экспонента:");
        for (double x : new double[]{-1, 0, 1, 2}) {
            System.out.printf("   exp(%.1f) = %.4f%n", x, expFunc.getFunctionValue(x));
        }

        System.out.println("\n   Логарифмы:");
        for (double x : new double[]{0.5, 1, 2, 10}) {
            System.out.printf("   ln(%.1f) = %.4f, log10(%.1f) = %.4f%n",
                    x, logFunc.getFunctionValue(x), x, log10Func.getFunctionValue(x));
        }
    }

    // ================= ТЕСТ 2: ТАБУЛИРОВАННЫЕ ФУНКЦИИ =================

    private static void testTabulatedFunctions() throws InappropriateFunctionPointException {
        System.out.println("2.1. Создание ArrayTabulatedFunction:");

        // Создаем табулированную функцию y = x^2
        double[] values = {0, 1, 4, 9, 16};
        ArrayTabulatedFunction arrayFunc = new ArrayTabulatedFunction(0, 4, values);

        System.out.println("   Функция y = x^2 на [0, 4]:");
        System.out.println("   Количество точек: " + arrayFunc.getPointsCount());
        System.out.println("   Область определения: [" +
                arrayFunc.getLeftDomainBorder() + ", " + arrayFunc.getRightDomainBorder() + "]");

        // Выводим точки
        System.out.println("   Точки функции:");
        for (int i = 0; i < arrayFunc.getPointsCount(); i++) {
            System.out.printf("   [%d] (%.1f, %.1f)%n",
                    i, arrayFunc.getPointX(i), arrayFunc.getPointY(i));
        }

        // Проверяем интерполяцию
        System.out.println("\n   Интерполяция в промежуточных точках:");
        for (double x = 0.5; x <= 3.5; x += 0.5) {
            System.out.printf("   f(%.1f) = %.2f%n", x, arrayFunc.getFunctionValue(x));
        }

        System.out.println("\n2.2. Создание LinkedListTabulatedFunction:");

        // Создаем ту же функцию, но в виде связного списка
        LinkedListTabulatedFunction listFunc = new LinkedListTabulatedFunction(0, 4, values);

        System.out.println("   Функция y = x^2 (связный список):");
        System.out.println("   Количество точек: " + listFunc.getPointsCount());

        // Добавляем точку
        System.out.println("\n   Добавляем точку (2.5, 6.25):");
        listFunc.addPoint(new FunctionPoint(2.5, 6.25));
        System.out.println("   Новое количество точек: " + listFunc.getPointsCount());

        // Удаляем точку
        System.out.println("   Удаляем точку с индексом 2:");
        listFunc.deletePoint(2);
        System.out.println("   Количество точек после удаления: " + listFunc.getPointsCount());

        // Сравниваем значения
        System.out.println("\n2.3. Сравнение Array и LinkedList реализаций:");
        System.out.println("   Значения в точке x=2.5:");
        System.out.printf("   - Array: %.4f%n", arrayFunc.getFunctionValue(2.5));
        System.out.printf("   - LinkedList: %.4f%n", listFunc.getFunctionValue(2.5));
    }

    // ================= ТЕСТ 3: КОМБИНАЦИИ ФУНКЦИЙ =================

    private static void testFunctionCombinations() {
        System.out.println("3.1. Сумма функций (sin(x) + cos(x)):");

        Sin sin = new Sin();
        Cos cos = new Cos();

        // Создаем сумму sin(x) + cos(x)
        Function sumFunc = Functions.sum(sin, cos);

        System.out.println("   Область определения суммы: [" +
                sumFunc.getLeftDomainBorder() + ", " + sumFunc.getRightDomainBorder() + "]");

        System.out.println("   Значения в точках:");
        for (double x = 0; x <= Math.PI/2; x += Math.PI/6) {
            System.out.printf("   f(%.4f) = sin(%.4f) + cos(%.4f) = %.4f + %.4f = %.4f%n",
                    x, x, x, sin.getFunctionValue(x), cos.getFunctionValue(x), sumFunc.getFunctionValue(x));
        }

        System.out.println("\n3.2. Произведение функций (sin(x) * cos(x)):");

        // Создаем произведение sin(x) * cos(x)
        Function multFunc = Functions.mult(sin, cos);

        for (double x = 0; x <= Math.PI/2; x += Math.PI/6) {
            System.out.printf("   f(%.4f) = sin(%.4f) * cos(%.4f) = %.4f * %.4f = %.4f%n",
                    x, x, x, sin.getFunctionValue(x), cos.getFunctionValue(x), multFunc.getFunctionValue(x));
        }

        System.out.println("\n3.3. Композиция функций (sin(cos(x))):");

        // Создаем композицию sin(cos(x))
        Function compFunc = Functions.composition(sin, cos);

        for (double x = 0; x <= Math.PI/2; x += Math.PI/6) {
            System.out.printf("   f(%.4f) = sin(cos(%.4f)) = sin(%.4f) = %.4f%n",
                    x, x, cos.getFunctionValue(x), compFunc.getFunctionValue(x));
        }

        System.out.println("\n3.4. Сдвиг и масштабирование:");

        // Создаем сдвинутую функцию sin(x + π/2)
        Function shiftFunc = Functions.shift(sin, Math.PI/2, 0);
        System.out.println("   sin(x + π/2) ≈ cos(x):");

        for (double x = 0; x <= Math.PI/2; x += Math.PI/6) {
            double shifted = shiftFunc.getFunctionValue(x);
            double cosValue = cos.getFunctionValue(x);
            System.out.printf("   x=%.4f: sin(x+π/2)=%.4f, cos(x)=%.4f, разница=%.6f%n",
                    x, shifted, cosValue, Math.abs(shifted - cosValue));
        }

        // Создаем масштабированную функцию 2*sin(3x)
        Function scaleFunc = Functions.scale(sin, 3, 2);
        System.out.println("\n   2*sin(3x):");
        for (double x = 0; x <= Math.PI/6; x += Math.PI/18) {
            System.out.printf("   f(%.4f) = %.4f%n", x, scaleFunc.getFunctionValue(x));
        }
    }

    // ================= ТЕСТ 4: ВВОД-ВЫВОД ФУНКЦИЙ =================

    private static void testInputOutput() throws Exception {
        System.out.println("4.1. Табулирование функции и запись в файлы:");

        // Создаем табулированный sin(x) на [0, π] с 10 точками
        Sin sinFunc = new Sin();
        TabulatedFunction tabSin = TabulatedFunctions.tabulate(sinFunc, 0, Math.PI, 10);

        System.out.println("   Создана табулированная функция sin(x) с 10 точками");

        // Запись в текстовый файл
        File textFile = new File("sin_text.txt");
        try (FileWriter writer = new FileWriter(textFile)) {
            TabulatedFunctions.writeTabulatedFunction(tabSin, writer);
            System.out.println("   Записано в текстовый файл: " + textFile.getName());
            System.out.println("   Размер файла: " + textFile.length() + " байт");
        }

        // Чтение из текстового файла
        try (FileReader reader = new FileReader(textFile)) {
            TabulatedFunction readFromText = TabulatedFunctions.readTabulatedFunction(reader);
            System.out.println("   Прочитано из текстового файла: " +
                    readFromText.getPointsCount() + " точек");

            // Проверяем точность восстановления
            boolean textOk = true;
            for (int i = 0; i < tabSin.getPointsCount(); i++) {
                double diff = Math.abs(tabSin.getPointY(i) - readFromText.getPointY(i));
                if (diff > 1e-10) {
                    textOk = false;
                    break;
                }
            }
            System.out.println("   Точность восстановления: " + (textOk ? "OK" : "Ошибка"));
        }

        // Запись в бинарный файл
        File binaryFile = new File("sin_binary.bin");
        try (FileOutputStream fos = new FileOutputStream(binaryFile)) {
            TabulatedFunctions.outputTabulatedFunction(tabSin, fos);
            System.out.println("\n   Записано в бинарный файл: " + binaryFile.getName());
            System.out.println("   Размер файла: " + binaryFile.length() + " байт");
        }

        // Чтение из бинарного файла
        try (FileInputStream fis = new FileInputStream(binaryFile)) {
            TabulatedFunction readFromBinary = TabulatedFunctions.inputTabulatedFunction(fis);
            System.out.println("   Прочитано из бинарного файла: " +
                    readFromBinary.getPointsCount() + " точек");

            // Проверяем точность восстановления
            boolean binaryOk = true;
            for (int i = 0; i < tabSin.getPointsCount(); i++) {
                double diff = Math.abs(tabSin.getPointY(i) - readFromBinary.getPointY(i));
                if (diff > 1e-10) {
                    binaryOk = false;
                    break;
                }
            }
            System.out.println("   Точность восстановления: " + (binaryOk ? "OK" : "Ошибка"));
        }

        // Показываем содержимое текстового файла
        System.out.println("\n4.2. Содержимое текстового файла:");
        try (BufferedReader br = new BufferedReader(new FileReader(textFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Обрезаем слишком длинные строки для вывода
                if (line.length() > 80) {
                    line = line.substring(0, 80) + "...";
                }
                System.out.println("   " + line);
            }
        }

        // Показываем первые байты бинарного файла
        System.out.println("\n4.3. Первые 32 байта бинарного файла (HEX):");
        try (FileInputStream fis = new FileInputStream(binaryFile)) {
            byte[] buffer = new byte[32];
            int bytesRead = fis.read(buffer);
            System.out.print("   ");
            for (int i = 0; i < bytesRead; i++) {
                System.out.printf("%02X ", buffer[i]);
                if ((i + 1) % 16 == 0) System.out.println("   ");
            }
            System.out.println();
        }
    }

    // ================= ТЕСТ 5: СЕРИАЛИЗАЦИЯ =================

    private static void testSerialization() throws Exception {
        System.out.println("5.1. Сериализация ArrayTabulatedFunction:");

        // Создаем функцию y = x^3 на [0, 2] с 5 точками
        FunctionPoint[] points = {
                new FunctionPoint(0, 0),
                new FunctionPoint(0.5, 0.125),
                new FunctionPoint(1, 1),
                new FunctionPoint(1.5, 3.375),
                new FunctionPoint(2, 8)
        };

        ArrayTabulatedFunction arrayFunc = new ArrayTabulatedFunction(points);

        // Сериализуем
        File serFile1 = new File("array_serialized.ser");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile1))) {
            oos.writeObject(arrayFunc);
            System.out.println("   Записано в файл: " + serFile1.getName());
            System.out.println("   Размер файла: " + serFile1.length() + " байт");
        }

        // Десериализуем
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile1))) {
            ArrayTabulatedFunction restoredArrayFunc = (ArrayTabulatedFunction) ois.readObject();

            System.out.println("   Восстановлено точек: " + restoredArrayFunc.getPointsCount());

            // Сравниваем
            boolean ok = true;
            for (int i = 0; i < arrayFunc.getPointsCount(); i++) {
                double x1 = arrayFunc.getPointX(i);
                double y1 = arrayFunc.getPointY(i);
                double x2 = restoredArrayFunc.getPointX(i);
                double y2 = restoredArrayFunc.getPointY(i);

                if (Math.abs(x1 - x2) > 1e-10 || Math.abs(y1 - y2) > 1e-10) {
                    ok = false;
                    System.out.printf("   Ошибка в точке %d: (%.3f, %.3f) != (%.3f, %.3f)%n",
                            i, x1, y1, x2, y2);
                }
            }
            System.out.println("   Восстановление корректно: " + (ok ? "ДА" : "НЕТ"));
        }

        System.out.println("\n5.2. Сериализация LinkedListTabulatedFunction:");

        // Создаем ту же функцию в виде связного списка
        LinkedListTabulatedFunction listFunc = new LinkedListTabulatedFunction(points);

        // Сериализуем
        File serFile2 = new File("linkedlist_serialized.ser");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile2))) {
            oos.writeObject(listFunc);
            System.out.println("   Записано в файл: " + serFile2.getName());
            System.out.println("   Размер файла: " + serFile2.length() + " байт");
        }

        // Десериализуем
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile2))) {
            LinkedListTabulatedFunction restoredListFunc = (LinkedListTabulatedFunction) ois.readObject();

            System.out.println("   Восстановлено точек: " + restoredListFunc.getPointsCount());

            // Проверяем целостность списка
            boolean isConsistent = true;
            for (int i = 0; i < listFunc.getPointsCount(); i++) {
                double x1 = listFunc.getPointX(i);
                double y1 = listFunc.getPointY(i);
                double x2 = restoredListFunc.getPointX(i);
                double y2 = restoredListFunc.getPointY(i);

                if (Math.abs(x1 - x2) > 1e-10 || Math.abs(y1 - y2) > 1e-10) {
                    isConsistent = false;
                    break;
                }
            }
            System.out.println("   Восстановление корректно: " + (isConsistent ? "ДА" : "НЕТ"));
        }

        System.out.println("\n5.3. Сериализация композиции функций:");

        // Создаем композицию ln(exp(x)) = x
        Exp expFunc = new Exp();
        Log logFunc = new Log(Math.E);

        // Табулируем композицию
        TabulatedFunction tabulatedComp = TabulatedFunctions.tabulate(
                Functions.composition(logFunc, expFunc), 0, 2, 5);

        // Сериализуем
        File serFile3 = new File("composition_serialized.ser");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile3))) {
            oos.writeObject(tabulatedComp);
            System.out.println("   Записано в файл: " + serFile3.getName());
            System.out.println("   Размер файла: " + serFile3.length() + " байт");
        }

        // Десериализуем и проверяем
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile3))) {
            TabulatedFunction restoredComp = (TabulatedFunction) ois.readObject();

            System.out.println("   Проверка ln(exp(x)) = x:");
            for (int i = 0; i < restoredComp.getPointsCount(); i++) {
                double x = restoredComp.getPointX(i);
                double y = restoredComp.getPointY(i);
                System.out.printf("   x=%.2f, ln(exp(x))=%.6f, разница=%.10f%n",
                        x, y, Math.abs(x - y));
            }
        }
    }

    // ================= ТЕСТ 6: СРАВНЕНИЕ ФОРМАТОВ ХРАНЕНИЯ =================

    private static void compareStorageFormats() throws Exception {
        System.out.println("6.1. Создание тестовой функции (sin(x) с 10 точками):");

        Sin sinFunc = new Sin();
        TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sinFunc, 0, Math.PI, 10);

        System.out.println("   Функция sin(x) на [0, pi] с 10 точками");

        // Создаем файлы разных форматов
        File[] files = {
                new File("format_text.txt"),
                new File("format_binary.bin"),
                new File("format_serializable.ser"),
                new File("format_externalizable.ser") // если бы была Externalizable версия
        };

        // Записываем в разные форматы
        System.out.println("\n6.2. Запись в разные форматы:");

        // 1. Текстовый формат
        try (FileWriter writer = new FileWriter(files[0])) {
            TabulatedFunctions.writeTabulatedFunction(tabulatedSin, writer);
            System.out.printf("   Текстовый формат: %d байт%n", files[0].length());
        }

        // 2. Бинарный формат
        try (FileOutputStream fos = new FileOutputStream(files[1])) {
            TabulatedFunctions.outputTabulatedFunction(tabulatedSin, fos);
            System.out.printf("   Бинарный формат: %d байт%n", files[1].length());
        }

        // 3. Serializable формат
        if (tabulatedSin instanceof Serializable) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(files[2]))) {
                oos.writeObject(tabulatedSin);
                System.out.printf("   Serializable: %d байт%n", files[2].length());
            }
        }

        // Теоретический расчет размера данных
        System.out.println("\n6.3. Теоретический расчет размера данных:");
        System.out.println("   Для функции с 10 точками:");
        System.out.println("   - Каждая точка: 2 double (x и y) = 2 * 8 = 16 байт");
        System.out.println("   - 10 точек: 10 * 16 = 160 байт");
        System.out.println("   - Количество точек (int): 4 байта");
        System.out.println("   Итого минимально: 164 байта");

        System.out.println("\n6.4. Накладные расходы форматов:");
        System.out.println("   Формат       | Размер файла | Накладные расходы | %");
        System.out.println("   -------------|--------------|-------------------|-----");

        for (File file : files) {
            if (file.exists()) {
                long size = file.length();
                long overhead = size - 164; // 164 байта - минимальный размер данных
                double percent = (overhead * 100.0) / size;
                String formatName = file.getName().split("\\.")[1];
                System.out.printf("   %-12s | %12d | %17d | %.1f%%%n",
                        formatName, size, overhead, percent);
            }
        }

        // Анализ содержимого
        System.out.println("\n6.5. Анализ содержимого (первые 20 байт в HEX):");
        for (File file : files) {
            if (file.exists()) {
                System.out.printf("   %s:%n", file.getName());
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[20];
                    int bytesRead = fis.read(buffer);
                    System.out.print("     ");
                    for (int i = 0; i < bytesRead; i++) {
                        System.out.printf("%02X ", buffer[i]);
                    }
                    System.out.println();
                }
            }
        }

        // Очистка временных файлов
        System.out.println("\n6.6. Очистка временных файлов:");
        for (File file : files) {
            if (file.exists() && file.delete()) {
                System.out.println("   Удален: " + file.getName());
            }
        }

        // Удаляем остальные временные файлы
        String[] tempFiles = {
                "sin_text.txt", "sin_binary.bin",
                "array_serialized.ser", "linkedlist_serialized.ser",
                "composition_serialized.ser"
        };

        for (String filename : tempFiles) {
            File file = new File(filename);
            if (file.exists() && file.delete()) {
                System.out.println("   Удален: " + filename);
            }
        }
    }
}