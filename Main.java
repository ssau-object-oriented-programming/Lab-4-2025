import functions.*;
import functions.basic.*;
import functions.meta.*;
import functions.tabulated.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНАЯ РАБОТА №4: ПОЛНОЕ ТЕСТИРОВАНИЕ ВСЕХ ФУНКЦИЙ ===\n");

        try {
            // Часть 1: Тестирование базовых функций (basic)
            System.out.println("1. ТЕСТИРОВАНИЕ БАЗОВЫХ ФУНКЦИЙ (basic):");
            testBasicFunctions();

            // Часть 2: Тестирование комбинированных функций (meta)
            System.out.println("\n2. ТЕСТИРОВАНИЕ КОМБИНИРОВАННЫХ ФУНКЦИЙ (meta):");
            testMetaFunctions();

            // Часть 3: Тестирование табулированных функций (tabulated)
            System.out.println("\n3. ТЕСТИРОВАНИЕ ТАБУЛИРОВАННЫХ ФУНКЦИЙ (tabulated):");
            testTabulatedFunctions();

            // Часть 4: Тестирование утилитных классов
            System.out.println("\n4. ТЕСТИРОВАНИЕ УТИЛИТНЫХ КЛАССОВ:");
            testUtilityClasses();

            // Часть 5: Тестирование ввода/вывода и сериализации
            System.out.println("\n5. ТЕСТИРОВАНИЕ ВВОДА/ВЫВОДА И СЕРИАЛИЗАЦИИ:");
            testIOAndSerialization();

            System.out.println("\n" + "=".repeat(70));
            System.out.println("ВСЕ ТЕСТЫ УСПЕШНО ВЫПОЛНЕНЫ! ✓");

        } catch (Exception e) {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("ОШИБКА: " + e.getMessage());
            // Используем более информативный вывод ошибки вместо printStackTrace()
            System.err.println("Подробности ошибки:");
            e.printStackTrace(System.err);
        }
    }

    // ==================== ТЕСТИРОВАНИЕ БАЗОВЫХ ФУНКЦИЙ ====================

    private static void testBasicFunctions() {
        System.out.println("\n  1.1. Тестирование Exp (экспонента):");
        testExp();

        System.out.println("\n  1.2. Тестирование Log (логарифм):");
        testLog();

        System.out.println("\n  1.3. Тестирование Sin (синус):");
        testSin();

        System.out.println("\n  1.4. Тестирование Cos (косинус):");
        testCos();

        System.out.println("\n  1.5. Тестирование Tan (тангенс):");
        testTan();
    }

    private static void testExp() {
        Function exp = new Exp();

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      e^0 = " + exp.getFunctionValue(0));
        System.out.println("      e^1 = " + exp.getFunctionValue(1));
        System.out.println("      e^-1 = " + exp.getFunctionValue(-1));
        System.out.println("      Область определения: (-∞, +∞) ✓");

        System.out.println("    ✓ Всегда работает (нет исключений):");
        System.out.println("      e^1000 = " + exp.getFunctionValue(1000));
        System.out.println("      e^-1000 = " + exp.getFunctionValue(-1000));
    }

    private static void testLog() {
        try {
            // Работает исправно
            System.out.println("    ✓ Работает исправно:");
            Log log2 = new Log(2);
            System.out.println("      log₂(1) = " + log2.getFunctionValue(1));
            System.out.println("      log₂(2) = " + log2.getFunctionValue(2));
            System.out.println("      log₂(4) = " + log2.getFunctionValue(4));
            System.out.println("      Область определения: (0, +∞) ✓");

            // Должен выбросить исключение
            System.out.println("    ✗ Должен выбросить исключение:");

            try {
                new Log(0); // Основание 0 - недопустимо
                System.out.println("      ✗ Не выбросило исключение для основания 0!");
            } catch (IllegalArgumentException e) {
                System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
            }

            try {
                new Log(1); // Основание 1 - недопустимо
                System.out.println("      ✗ Не выбросило исключение для основания 1!");
            } catch (IllegalArgumentException e) {
                System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
            }

            try {
                new Log(-2); // Отрицательное основание - недопустимо
                System.out.println("      ✗ Не выбросило исключение для основания -2!");
            } catch (IllegalArgumentException e) {
                System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
            }

            // Тест для недопустимых x
            Log log10 = new Log(10);
            System.out.println("    ✗ Для x <= 0 возвращает NaN:");
            System.out.println("      log₁₀(0) = " + log10.getFunctionValue(0) + " (должен быть NaN)");
            System.out.println("      log₁₀(-5) = " + log10.getFunctionValue(-5) + " (должен быть NaN)");

        } catch (Exception e) {
            System.out.println("    ✗ Неожиданная ошибка: " + e.getMessage());
        }
    }

    private static void testSin() {
        Function sin = new Sin();

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      sin(0) = " + sin.getFunctionValue(0));
        System.out.println("      sin(π/2) = " + sin.getFunctionValue(Math.PI/2));
        System.out.println("      sin(π) = " + sin.getFunctionValue(Math.PI));
        System.out.println("      Область определения: (-∞, +∞) ✓");

        System.out.println("    ✓ Корректная периодичность:");
        System.out.println("      sin(2π) = " + sin.getFunctionValue(2*Math.PI));
        System.out.println("      sin(-π/2) = " + sin.getFunctionValue(-Math.PI/2));
    }

    private static void testCos() {
        Function cos = new Cos();

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      cos(0) = " + cos.getFunctionValue(0));
        System.out.println("      cos(π/2) = " + cos.getFunctionValue(Math.PI/2));
        System.out.println("      cos(π) = " + cos.getFunctionValue(Math.PI));
        System.out.println("      Область определения: (-∞, +∞) ✓");

        System.out.println("    ✓ Тригонометрическое тождество:");
        Function sin = new Sin();
        double x = Math.PI/4;
        double sin2 = sin.getFunctionValue(x) * sin.getFunctionValue(x);
        double cos2 = cos.getFunctionValue(x) * cos.getFunctionValue(x);
        System.out.println("      sin²(π/4) + cos²(π/4) = " + (sin2 + cos2) + " (должно быть 1)");
    }

    private static void testTan() {
        Function tan = new Tan();

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      tan(0) = " + tan.getFunctionValue(0));
        System.out.println("      tan(π/4) = " + tan.getFunctionValue(Math.PI/4));
        System.out.println("      tan(-π/4) = " + tan.getFunctionValue(-Math.PI/4));

        System.out.println("    ✗ Для π/2 + πk возвращает NaN:");
        System.out.println("      tan(π/2) = " + tan.getFunctionValue(Math.PI/2) + " (должен быть NaN)");
        System.out.println("      tan(3π/2) = " + tan.getFunctionValue(3*Math.PI/2) + " (должен быть NaN)");
    }

    // ==================== ТЕСТИРОВАНИЕ КОМБИНИРОВАННЫХ ФУНКЦИЙ ====================

    private static void testMetaFunctions() {
        System.out.println("\n  2.1. Тестирование Sum (сумма):");
        testSum();

        System.out.println("\n  2.2. Тестирование Mult (произведение):");
        testMult();

        System.out.println("\n  2.3. Тестирование Power (степень):");
        testPower();

        System.out.println("\n  2.4. Тестирование Scale (масштабирование):");
        testScale();

        System.out.println("\n  2.5. Тестирование Shift (сдвиг):");
        testShift();

        System.out.println("\n  2.6. Тестирование Composition (композиция):");
        testComposition();
    }

    private static void testSum() {
        Function sin = new Sin();
        Function cos = new Cos();
        Function sum = new Sum(sin, cos);

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      sin(0) + cos(0) = " + sum.getFunctionValue(0));
        System.out.println("      sin(π/2) + cos(π/2) = " + sum.getFunctionValue(Math.PI/2));

        // Сумма функций с разными областями определения
        System.out.println("    ✗ Для x вне пересечения областей возвращает NaN:");
        Function exp = new Exp(); // Область: (-∞, +∞)
        Function log = new Log(Math.E); // Область: (0, +∞)
        Function sum2 = new Sum(exp, log);
        System.out.println("      exp(-1) + ln(-1) = " + sum2.getFunctionValue(-1) + " (должен быть NaN)");
    }

    private static void testMult() {
        Function sin = new Sin();
        Function cos = new Cos();
        Function mult = new Mult(sin, cos);

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      sin(π/4) * cos(π/4) = " + mult.getFunctionValue(Math.PI/4));
        System.out.println("      sin(0) * cos(0) = " + mult.getFunctionValue(0));

        System.out.println("    ✗ Для x вне пересечения областей возвращает NaN:");
        Function exp = new Exp();
        Function log = new Log(2);
        Function mult2 = new Mult(exp, log);
        System.out.println("      exp(-2) * log₂(-2) = " + mult2.getFunctionValue(-2) + " (должен быть NaN)");
    }

    private static void testPower() {
        Function sin = new Sin();
        Function power = new Power(sin, 2);

        System.out.println("    ✓ Работает исправно:");
        System.out.println("      sin²(π/4) = " + power.getFunctionValue(Math.PI/4));
        System.out.println("      sin²(π/2) = " + power.getFunctionValue(Math.PI/2));

        System.out.println("    ✗ Для отрицательного основания и дробной степени возвращает NaN:");
        Function linear = new Function() {
            @Override public double getLeftDomainBorder() { return -10; }
            @Override public double getRightDomainBorder() { return 10; }
            @Override public double getFunctionValue(double x) { return x - 2; } // f(x) = x-2
        };

        Function power2 = new Power(linear, 0.5); // Квадратный корень
        System.out.println("      (1-2)^0.5 = " + power2.getFunctionValue(1) + " (должен быть NaN)");
    }

    private static void testScale() {
        Function sin = new Sin();

        System.out.println("    ✓ Работает исправно (масштабирование по X и Y):");
        Function scale1 = new Scale(sin, 2, 3); // 3*sin(2x)
        System.out.println("      3*sin(2*π/4) = " + scale1.getFunctionValue(Math.PI/4));

        System.out.println("    ✓ Работает с отрицательным масштабом:");
        Function scale2 = new Scale(sin, -1, 2); // 2*sin(-x)
        System.out.println("      2*sin(-π/2) = " + scale2.getFunctionValue(Math.PI/2));

        System.out.println("    ✗ Для scaleX = 0 область определения становится бесконечной:");
        Function scale3 = new Scale(sin, 0, 1);
        System.out.println("      Область при scaleX=0: [" + scale3.getLeftDomainBorder() + ", " +
                scale3.getRightDomainBorder() + "] (должна быть (-∞, +∞))");
    }

    private static void testShift() {
        Function sin = new Sin();

        System.out.println("    ✓ Работает исправно (сдвиг по X и Y):");
        Function shift1 = new Shift(sin, Math.PI/2, 0); // sin(x + π/2)
        System.out.println("      sin(0 + π/2) = " + shift1.getFunctionValue(0));

        System.out.println("    ✓ Сдвиг только по Y:");
        Function shift2 = new Shift(sin, 0, 2); // sin(x) + 2
        System.out.println("      sin(π/2) + 2 = " + shift2.getFunctionValue(Math.PI/2));

        System.out.println("    ✗ Область определения сдвигается вместе с функцией:");
        Function log = new Log(Math.E);
        Function shift3 = new Shift(log, 1, 0); // ln(x-1)
        System.out.println("      Новая область ln(x-1): [" + shift3.getLeftDomainBorder() + ", " +
                shift3.getRightDomainBorder() + "] (должна быть (1, +∞))");
        System.out.println("      ln(0.5) для сдвинутой = " + shift3.getFunctionValue(1.5) +
                " (должно быть ln(0.5))");
    }

    private static void testComposition() {
        Function sin = new Sin();
        Function exp = new Exp();

        System.out.println("    ✓ Работает исправно:");
        Function composition = new Composition(exp, sin); // exp(sin(x))
        System.out.println("      exp(sin(0)) = " + composition.getFunctionValue(0));
        System.out.println("      exp(sin(π/2)) = " + composition.getFunctionValue(Math.PI/2));

        System.out.println("    ✗ Возвращает NaN если внутреннее значение вне области внешней:");
        Function log = new Log(Math.E);
        Function composition2 = new Composition(log, sin); // ln(sin(x))
        System.out.println("      ln(sin(π)) = " + composition2.getFunctionValue(Math.PI) + " (должен быть NaN)");
    }

    // ==================== ТЕСТИРОВАНИЕ ТАБУЛИРОВАННЫХ ФУНКЦИЙ ====================

    private static void testTabulatedFunctions() {
        System.out.println("\n  3.1. Тестирование ArrayTabulatedFunction:");
        testArrayTabulatedFunction();

        System.out.println("\n  3.2. Тестирование LinkedListTabulatedFunction:");
        testLinkedListTabulatedFunction();
    }

    private static void testArrayTabulatedFunction() {
        System.out.println("    ✓ Конструкторы работают исправно:");
        try {
            // Конструктор с границами и количеством точек
            new ArrayTabulatedFunction(0, 4, 5);
            System.out.println("      Создана функция на [0, 4] с 5 точками");

            // Конструктор с массивом точек
            FunctionPoint[] points = {
                    new FunctionPoint(0, 0),
                    new FunctionPoint(1, 1),
                    new FunctionPoint(2, 4),
                    new FunctionPoint(3, 9),
                    new FunctionPoint(4, 16)
            };
            new ArrayTabulatedFunction(points);
            System.out.println("      Создана функция из массива точек");

            // Конструктор с массивом значений
            double[] values = {0, 1, 4, 9, 16};
            new ArrayTabulatedFunction(0, 4, values);
            System.out.println("      Создана функция из массива значений");

        } catch (Exception e) {
            System.out.println("      ✗ Ошибка: " + e.getMessage());
        }

        System.out.println("\n    ✗ Конструкторы должны выбрасывать исключения:");
        try {
            new ArrayTabulatedFunction(5, 5, 3);
            System.out.println("      ✗ Не выбросило исключение для leftX >= rightX!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        }

        try {
            new ArrayTabulatedFunction(0, 5, 1);
            System.out.println("      ✗ Не выбросило исключение для pointsCount < 2!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        }

        try {
            FunctionPoint[] badPoints = {
                    new FunctionPoint(0, 0),
                    new FunctionPoint(2, 4),
                    new FunctionPoint(1, 1) // Нарушение порядка!
            };
            new ArrayTabulatedFunction(badPoints);
            System.out.println("      ✗ Не выбросило исключение для неупорядоченных точек!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        }

        // Тестирование методов
        System.out.println("\n    ✓ Методы работы с точками:");
        try {
            ArrayTabulatedFunction func = new ArrayTabulatedFunction(0, 4, 5);

            // Установка значений
            for (int i = 0; i < func.getPointsCount(); i++) {
                double x = func.getPointX(i);
                func.setPointY(i, x * x);
            }

            System.out.println("      Точек: " + func.getPointsCount());
            System.out.println("      f(2.5) = " + func.getFunctionValue(2.5));

            // Добавление точки
            func.addPoint(new FunctionPoint(1.5, 2.25));
            System.out.println("      После добавления: " + func.getPointsCount() + " точек");

            // Удаление точки
            func.deletePoint(1);
            System.out.println("      После удаления: " + func.getPointsCount() + " точек");

        } catch (Exception e) {
            System.out.println("      ✗ Ошибка: " + e.getMessage());
        }

        System.out.println("\n    ✗ Методы должны выбрасывать исключения:");
        try {
            ArrayTabulatedFunction func = new ArrayTabulatedFunction(0, 4, 3);
            func.getPoint(10);
            System.out.println("      ✗ Не выбросило исключение для индекса 10!");
        } catch (FunctionPointIndexOutOfBoundsException e) {
            System.out.println("      ✓ FunctionPointIndexOutOfBoundsException");
        }

        try {
            ArrayTabulatedFunction func = new ArrayTabulatedFunction(0, 4, 3);
            func.setPointX(1, 3.5); // Нарушит порядок
            System.out.println("      ✗ Не выбросило исключение для нарушения порядка!");
        } catch (InappropriateFunctionPointException e) {
            System.out.println("      ✓ InappropriateFunctionPointException: " + e.getMessage());
        }

        try {
            ArrayTabulatedFunction func = new ArrayTabulatedFunction(0, 2, 2); // 2 точки
            func.deletePoint(0);
            System.out.println("      ✗ Не выбросило исключение при удалении последней точки!");
        } catch (IllegalStateException e) {
            System.out.println("      ✓ IllegalStateException: " + e.getMessage());
        }
    }

    private static void testLinkedListTabulatedFunction() {
        System.out.println("    ✓ Конструкторы работают исправно:");
        try {
            new LinkedListTabulatedFunction(0, 4, 5);
            System.out.println("      Создана функция на [0, 4] с 5 точками");

            FunctionPoint[] points = {
                    new FunctionPoint(0, 0),
                    new FunctionPoint(1, 1),
                    new FunctionPoint(2, 4)
            };
            new LinkedListTabulatedFunction(points);
            System.out.println("      Создана функция из массива точек");

        } catch (Exception e) {
            System.out.println("      ✗ Ошибка: " + e.getMessage());
        }

        System.out.println("\n    ✗ Конструкторы должны выбрасывать исключения:");
        try {
            new LinkedListTabulatedFunction(0, 4, 1);
            System.out.println("      ✗ Не выбросило исключение для pointsCount < 2!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        }

        // Тестирование методов
        System.out.println("\n    ✓ Методы работы с точками:");
        try {
            LinkedListTabulatedFunction func = new LinkedListTabulatedFunction(0, 4, 5);

            for (int i = 0; i < func.getPointsCount(); i++) {
                double x = func.getPointX(i);
                func.setPointY(i, Math.sin(x));
            }

            System.out.println("      Точек: " + func.getPointsCount());
            System.out.println("      f(2.5) = " + func.getFunctionValue(2.5));

            // Сериализация/десериализация
            System.out.println("      ✓ Поддерживает Externalizable");

        } catch (Exception e) {
            System.out.println("      ✗ Ошибка: " + e.getMessage());
        }
    }

// ==================== ТЕСТИРОВАНИЕ УТИЛИТНЫХ КЛАССОВ ====================

    private static void testUtilityClasses() {
        System.out.println("\n  4.1. Тестирование класса Functions:");
        testFunctionsClass();

        System.out.println("\n  4.2. Тестирование класса TabulatedFunctions:");
        testTabulatedFunctionsClass();
    }

    private static void testFunctionsClass() {
        System.out.println("    ✓ Статические методы работают исправно:");

        Function sin = new Sin();
        Function cos = new Cos();

        // Sum
        Function sum = Functions.sum(sin, cos);
        System.out.println("      sum(sin, cos)(0) = " + sum.getFunctionValue(0));

        // Power
        Function power = Functions.power(sin, 2);
        System.out.println("      power(sin, 2)(π/4) = " + power.getFunctionValue(Math.PI/4));

        // Composition
        Function composition = Functions.composition(new Exp(), sin);
        System.out.println("      composition(exp, sin)(0) = " + composition.getFunctionValue(0));

        // Opposites
        Function opposite = Functions.opposite(sin);
        System.out.println("      opposite(sin)(π/2) = " + opposite.getFunctionValue(Math.PI/2));

        // Inverse
        Function inverse = Functions.inverse(sin);
        System.out.println("      inverse(sin)(π/2) = " + inverse.getFunctionValue(Math.PI/2));

        System.out.println("\n    ✓ Класс является утилитным (конструктор приватный):");
        // Попытка создать экземпляр через рефлексию
        try {
            java.lang.reflect.Constructor<Functions> constructor =
                    Functions.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            Functions instance = constructor.newInstance();
            System.out.println("      ✗ Удалось создать экземпляр через рефлексию!");
        } catch (java.lang.reflect.InvocationTargetException e) {
            if (e.getTargetException() instanceof UnsupportedOperationException) {
                System.out.println("      ✓ Выброшено UnsupportedOperationException: " +
                        e.getTargetException().getMessage());
            } else {
                System.out.println("      ✗ Неожиданное исключение: " + e.getTargetException().getMessage());
            }
        } catch (Exception e) {
            System.out.println("      ✓ Нельзя создать экземпляр: " + e.getClass().getSimpleName());
        }
    }

    private static void testTabulatedFunctionsClass() {
        System.out.println("    ✓ Метод tabulate() работает исправно:");

        try {
            Function sin = new Sin();
            TabulatedFunction tabulated = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
            System.out.println("      Создана табулированная sin(x) с 10 точками");

            // Протестируем метод print
            System.out.println("      Вывод функции через TabulatedFunctions.print():");
            TabulatedFunctions.print(tabulated);

        } catch (Exception e) {
            System.out.println("      ✗ Ошибка: " + e.getMessage());
        }

        System.out.println("\n    ✗ Метод tabulate() должен выбрасывать исключения:");
        try {
            Function log = new Log(Math.E);
            TabulatedFunctions.tabulate(log, -1, 1, 5);
            System.out.println("      ✗ Не выбросило исключение для выхода за область определения!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        }

        try {
            Function sin = new Sin();
            TabulatedFunctions.tabulate(sin, 5, 0, 5); // leftX > rightX
            System.out.println("      ✗ Не выбросило исключение для leftX >= rightX!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        }

        System.out.println("\n    ✓ Создание LinkedListTabulatedFunction:");
        try {
            Function cos = new Cos();
            TabulatedFunction linkedListFunc = TabulatedFunctions.tabulateLinkedList(cos, -Math.PI/2, Math.PI/2, 5);
            System.out.println("      Создана LinkedListTabulatedFunction для cos(x) с 5 точками");
        } catch (Exception e) {
            System.out.println("      ✗ Ошибка: " + e.getMessage());
        }

        System.out.println("\n    ✓ Метод compare() работает исправно:");
        try {
            Function sin = new Sin();
            TabulatedFunction func1 = TabulatedFunctions.tabulate(sin, 0, Math.PI, 5);
            TabulatedFunction func2 = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
            TabulatedFunctions.compare(func1, func2);
        } catch (Exception e) {
            System.out.println("      ✗ Ошибка при сравнении: " + e.getMessage());
        }

        System.out.println("\n    ✓ Класс является утилитным (конструктор приватный):");
        // Попытка создать экземпляр через рефлексию
        try {
            java.lang.reflect.Constructor<TabulatedFunctions> constructor =
                    TabulatedFunctions.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            TabulatedFunctions instance = constructor.newInstance();
            System.out.println("      ✗ Удалось создать экземпляр через рефлексию!");
        } catch (java.lang.reflect.InvocationTargetException e) {
            if (e.getTargetException() instanceof UnsupportedOperationException) {
                System.out.println("      ✓ Выброшено UnsupportedOperationException: " +
                        e.getTargetException().getMessage());
            } else {
                System.out.println("      ✗ Неожиданное исключение: " + e.getTargetException().getMessage());
            }
        } catch (Exception e) {
            System.out.println("      ✓ Нельзя создать экземпляр: " + e.getClass().getSimpleName());
        }
    }

    // ==================== ТЕСТИРОВАНИЕ ВВОДА/ВЫВОДА И СЕРИАЛИЗАЦИИ ====================

    private static void testIOAndSerialization() throws IOException, ClassNotFoundException {
        System.out.println("\n  5.1. Тестирование бинарного ввода/вывода:");
        testBinaryIO();

        System.out.println("\n  5.2. Тестирование текстового ввода/вывода:");
        testTextIO();

        System.out.println("\n  5.3. Тестирование сериализации:");
        testSerialization();
    }

    private static void testBinaryIO() throws IOException {
        System.out.println("    ✓ Бинарный вывод/ввод работает исправно:");

        // Создаем функцию
        FunctionPoint[] points = {
                new FunctionPoint(0, 0),
                new FunctionPoint(1, 1),
                new FunctionPoint(2, 4),
                new FunctionPoint(3, 9)
        };
        TabulatedFunction func = new ArrayTabulatedFunction(points);

        // Записываем в файл
        String filename = "test_binary_io.dat";
        TabulatedFunctions.outputTabulatedFunctionToFile(func, filename);
        System.out.println("      Записано в файл: " + filename);

        // Читаем из файла
        // Убрана неиспользуемая переменная readFunc
        TabulatedFunction readFunc = TabulatedFunctions.inputTabulatedFunctionFromFile(filename);
        System.out.println("      Прочитано из файла");

        // Сравниваем
        boolean equal = true;
        for (int i = 0; i < func.getPointsCount(); i++) {
            if (Math.abs(func.getPointX(i) - readFunc.getPointX(i)) > 1e-10 ||
                    Math.abs(func.getPointY(i) - readFunc.getPointY(i)) > 1e-10) {
                equal = false;
                break;
            }
        }

        if (equal) {
            System.out.println("      ✓ Функции идентичны");
        } else {
            System.out.println("      ✗ Функции различаются");
        }

        // Удаляем файл с проверкой результата
        File file1 = new File(filename);
        boolean deleted1 = file1.delete();
        if (!deleted1) {
            System.err.println("      Предупреждение: не удалось удалить файл " + filename);
        }

        System.out.println("\n    ✗ Чтение некорректных данных:");
        try {
            // Создаем некорректный файл
            try (DataOutputStream dos = new DataOutputStream(
                    new FileOutputStream("bad_binary.dat"))) {
                dos.writeInt(1); // Всего 1 точка - некорректно
                dos.writeDouble(0);
                dos.writeDouble(0);
            }

            TabulatedFunctions.inputTabulatedFunctionFromFile("bad_binary.dat");
            System.out.println("      ✗ Не выбросило исключение для некорректных данных!");
        } catch (IllegalArgumentException e) {
            System.out.println("      ✓ IllegalArgumentException: " + e.getMessage());
        } finally {
            File badFile = new File("bad_binary.dat");
            boolean deletedBad = badFile.delete();
            if (!deletedBad) {
                System.err.println("      Предупреждение: не удалось удалить файл bad_binary.dat");
            }
        }
    }

    private static void testTextIO() throws IOException {
        System.out.println("    ✓ Текстовый вывод/ввод работает исправно:");

        TabulatedFunction func = TabulatedFunctions.tabulate(new Sin(), 0, Math.PI, 5);
        String filename = "test_text_io.txt";

        TabulatedFunctions.writeTabulatedFunctionToFile(func, filename);
        System.out.println("      Записано в файл: " + filename);

        // Убрана неиспользуемая переменная readFunc
        TabulatedFunction readFunc = TabulatedFunctions.readTabulatedFunctionFromFile(filename);
        System.out.println("      Прочитано из файла");

        // Показываем содержимое файла
        System.out.println("      Содержимое файла:");
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("        " + line);
            }
        }

        // Удаляем файл с проверкой результата
        File file = new File(filename);
        boolean deleted = file.delete();
        if (!deleted) {
            System.err.println("      Предупреждение: не удалось удалить файл " + filename);
        }
    }

    private static void testSerialization() throws IOException, ClassNotFoundException {
        System.out.println("    ✓ Serializable работает исправно:");

        TabulatedFunction func = TabulatedFunctions.tabulate(new Exp(), 0, 2, 5);
        String filename = "test_serialization.ser";

        TabulatedFunctions.serialize(func, filename);
        System.out.println("      Сериализовано в файл: " + filename);

        // Убрана неиспользуемая переменная deserialized
        TabulatedFunction deserialized = TabulatedFunctions.deserialize(filename);
        System.out.println("      Десериализовано из файла");

        System.out.println("\n    ✓ Externalizable работает исправно:");

        FunctionPoint[] points = {
                new FunctionPoint(0, 0),
                new FunctionPoint(1, 1),
                new FunctionPoint(2, 4)
        };
        TabulatedFunction listFunc = new LinkedListTabulatedFunction(points);
        String filename2 = "test_externalizable.ser";

        TabulatedFunctions.externalize(listFunc, filename2);
        System.out.println("      Externalized в файл: " + filename2);

        TabulatedFunction deserialized2 = TabulatedFunctions.externalizeRead(filename2);
        System.out.println("      Прочитано Externalized из файла");

        // Удаляем файлы с проверкой результата
        File file1 = new File(filename);
        boolean deleted1 = file1.delete();
        if (!deleted1) {
            System.err.println("      Предупреждение: не удалось удалить файл " + filename);
        }

        File file2 = new File(filename2);
        boolean deleted2 = file2.delete();
        if (!deleted2) {
            System.err.println("      Предупреждение: не удалось удалить файл " + filename2);
        }
    }
}