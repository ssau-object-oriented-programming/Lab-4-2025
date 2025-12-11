import functions.FunctionPoint;
import functions.Functions;
import functions.InappropriateFunctionPointException;
import functions.TabulatedFunction;
import functions.TabulatedFunctions;
import functions.ArrayTabulatedFunction;
import functions.ExternalizableArrayTabulatedFunction;
import functions.ExternalizableLinkedListTabulatedFunction;
import functions.LinkedListTabulatedFunction;
import functions.Function;

import functions.basic.*;
import functions.meta.*;
import java.io.*;



public class Main {
    public static void main(String[] args) {
    
    System.out.println("=== ПРОВЕРКА РАБОТЫ ВСЕХ КЛАССОВ ===\n");
     try {
            // 1. Создание объектов Sin и Cos
            System.out.println("1. ОРИГИНАЛЬНЫЕ ФУНКЦИИ Sin и Cos\n");
            Sin sin = new Sin();
            Cos cos = new Cos();
            System.out.println("Значения sin(x) и cos(x) на [0, пи] с шагом 0.1:");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                double sinVal = sin.getFunctionValue(x);
                double cosVal = cos.getFunctionValue(x);
                System.out.printf("  %.3f   |  %.4f  |  %.4f%n", 
                    x, sinVal, cosVal);
            }

            // 2. Табулирование функций
            System.out.println("\n\n2. ТАБУЛИРОВАННЫЕ АНАЛОГИ (10 точек)\n");
            
            TabulatedFunction tabSin = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
            TabulatedFunction tabCos = TabulatedFunctions.tabulate(cos, 0, Math.PI, 10);
            
            System.out.println("Сравнение оригинального и табулированного sin(x):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                double original = sin.getFunctionValue(x);
                double tabulated = tabSin.getFunctionValue(x);
                double diff = Math.abs(original - tabulated);
                System.out.printf("  %.3f   |  %.6f  |  %.6f  |  %.6f%n", 
                    x, original, tabulated, diff);
            }

            // 3. Сумма квадратов через класс Functions
            System.out.println("\n\n3. СУММА КВАДРАТОВ ЧЕРЕЗ КЛАСС Functions\n");
            
            Function sinSquared = Functions.power(tabSin, 2);
            Function cosSquared = Functions.power(tabCos, 2);
            Function sumOfSquares = Functions.sum(sinSquared, cosSquared);
            
            System.out.println("sin²(x) + cos²(x) (должно быть ~1):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                double value = sumOfSquares.getFunctionValue(x);
                double deviation = Math.abs(value - 1.0);
                System.out.printf("  %.3f   |  %.6f|  %.6f%n", 
                    x, value, deviation);
            }


             // 4. Работа с экспонентой (текстовый формат)
            System.out.println("\n\n5. ЭКСПОНЕНТА - ТЕКСТОВЫЙ ФОРМАТ\n");
            
            Exp exp = new Exp();
            TabulatedFunction tabExp = TabulatedFunctions.tabulate(exp, 0, 10, 11);
            
            // Запись в текстовый файл
            System.out.println("Содержимое перед записью:");
            System.out.print("Количество точек: " + tabExp.getPointsCount());
            for (int i = 0; i < tabExp.getPointsCount(); i++) {
                System.out.printf(" %.6f %.6f", 
                    tabExp.getPointX(i), tabExp.getPointY(i));
            }
            System.out.println();
            String textFile = "exponential_text.txt";
            try (Writer writer = new FileWriter(textFile)) {
                TabulatedFunctions.writeTabulatedFunction(tabExp, writer);
                System.out.println("Записано в текстовый файл: " + textFile);
                // Прочитаем файл и покажем содержимое
                System.out.println("Содержимое файла:");
                try (BufferedReader br = new BufferedReader(new FileReader(textFile))) {
                    String content = br.readLine();
                    System.out.println(content);
            } }catch (IOException e) {
                System.out.println("Ошибка записи в файл: " + e.getMessage());
            }
            
            // Чтение из текстового файла
            TabulatedFunction readExp = null;
            try (Reader reader = new FileReader(textFile)) {
                readExp = TabulatedFunctions.readTabulatedFunction(reader);
                System.out.println("Прочитано из текстового файла");
            } catch (IOException e) {
                System.out.println("Ошибка чтения файла: " + e.getMessage());
            }
            
            if (readExp != null) {
                System.out.println("\nСравнение оригинальной и прочитанной экспоненты:");
                System.out.println("  x  |   оригинал   |   прочитано   |  разница  ");
                System.out.println("-------------------------------------------------");
                
                for (int i = 0; i <= 10; i++) {
                    double x = i;
                    double original = tabExp.getFunctionValue(x);
                    double read = readExp.getFunctionValue(x);
                    double diff = Math.abs(original - read);
                    System.out.printf(" %2d  |  %.4f   |  %.4f    |  %.6f%n", 
                        i, original, read, diff);
                }
            }
            
            // 5. Работа с логарифмом (бинарный формат)
            System.out.println("\n\n6. ЛОГАРИФМ - БИНАРНЫЙ ФОРМАТ\n");
            
            Log log = new Log(Math.E); // натуральный логарифм
            // ln(0) не определен, начинаем с 0.1
            TabulatedFunction tabLog = TabulatedFunctions.tabulate(log, 0.1, 10, 11);
            
            // Запись в бинарный файл
            String binaryFile = "logarithm_binary.dat";
            try (OutputStream out = new FileOutputStream(binaryFile)) {
                TabulatedFunctions.outputTabulatedFunction(tabLog, out);
                System.out.println("Записано в бинарный файл: " + binaryFile);
            } catch (IOException e) {
                System.out.println("Ошибка записи в файл: " + e.getMessage());
            }
            
            // Чтение из бинарного файла
            TabulatedFunction readLog = null;
            try (InputStream in = new FileInputStream(binaryFile)) {
                readLog = TabulatedFunctions.inputTabulatedFunction(in);
                System.out.println("Прочитано из бинарного файла");
            } catch (IOException e) {
                System.out.println("Ошибка чтения файла: " + e.getMessage());
            }
            
            if (readLog != null) {
                System.out.println("\nСравнение оригинального и прочитанного логарифма:");
                System.out.println("  x  |   оригинал   |   прочитано   |  разница  ");
                System.out.println("-------------------------------------------------");
                
                for (int i = 1; i <= 10; i++) {
                    double x = i;
                    double original = tabLog.getFunctionValue(x);
                    double read = readLog.getFunctionValue(x);
                    double diff = Math.abs(original - read);
                    System.out.printf(" %2d  |  %.4f   |  %.4f    |  %.6f%n", 
                        i, original, read, diff);
                }
            }
            // 6. Тестирование сериализации
                System.out.println("\n\n7. СЕРИАЛИЗАЦИЯ И ДЕСЕРИАЛИЗАЦИЯ\n");

                // Создаем табулированный аналог ln(e^x) = x
                System.out.println("Создание табулированной функции: ln(e^x) = x");
                System.out.println("Отрезок: [0, 10], 11 точек\n");

                Log ln = new Log(Math.E); // натуральный логарифм

                // Создаем композицию: ln(e^x)
                Function lnOfExp = Functions.composition(ln, exp);

                TabulatedFunction tabulatedLnOfExp = TabulatedFunctions.tabulate(lnOfExp, 0, 10, 11);

                // Выводим исходные значения
                System.out.println("Исходная функция (ln(e^x)):");
                System.out.println("Индекс |     x     |     y     | Теоретическое (x)");
                System.out.println("----------------------------------------------------");
                for (int i = 0; i < tabulatedLnOfExp.getPointsCount(); i++) {
                    double x = tabulatedLnOfExp.getPointX(i);
                    double y = tabulatedLnOfExp.getPointY(i);
                    System.out.printf("  %2d   |  %6.4f  |  %6.4f  |      %6.4f%n", 
                        i, x, y, x);
                }

                // Тест 1: Serializable (ArrayTabulatedFunction)
                System.out.println("\n--- Тест 1: Serializable (ArrayTabulatedFunction) ---");

                String serializableFile = "serializable_function.ser";

                // Сериализация
                try (ObjectOutputStream oos = new ObjectOutputStream(
                        new FileOutputStream(serializableFile))) {
                    oos.writeObject(tabulatedLnOfExp);
                    System.out.println("Сериализовано в файл: " + serializableFile);
                } catch (IOException e) {
                    System.out.println("Ошибка сериализации: " + e.getMessage());
                }

                // Десериализация
                TabulatedFunction deserializedFunction = null;
                try (ObjectInputStream ois = new ObjectInputStream(
                        new FileInputStream(serializableFile))) {
                    deserializedFunction = (TabulatedFunction) ois.readObject();
                    System.out.println("Десериализовано из файла");
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Ошибка десериализации: " + e.getMessage());
                }

                // Сравнение
                if (deserializedFunction != null) {
                    System.out.println("\nСравнение исходной и десериализованной функций:");
                    System.out.println("Индекс | Исходная Y | Десериализ. Y | Разница");
                    System.out.println("------------------------------------------------");
                    
                    double maxDiff = 0;
                    for (int i = 0; i < tabulatedLnOfExp.getPointsCount(); i++) {
                        double originalY = tabulatedLnOfExp.getPointY(i);
                        double deserializedY = deserializedFunction.getPointY(i);
                        double diff = Math.abs(originalY - deserializedY);
                        maxDiff = Math.max(maxDiff, diff);
                        
                        System.out.printf("  %2d   |  %6.4f   |  %6.4f     |  %.8f%n", 
                            i, originalY, deserializedY, diff);
                    }
                    System.out.printf("Максимальная разница: %.8f%n", maxDiff);
                }

                // Тест 2: LinkedListTabulatedFunction (Serializable)
                System.out.println("\n--- Тест 2: LinkedListTabulatedFunction (Serializable) ---");

                TabulatedFunction linkedListFunction = new LinkedListTabulatedFunction(0, 10, 11);
                for (int i = 0; i < linkedListFunction.getPointsCount(); i++) {
                    double x = linkedListFunction.getPointX(i);
                    linkedListFunction.setPointY(i, x); // y = x
                }

                String linkedListFile = "linkedlist_function.ser";

                // Сериализация
                System.out.println("Сериализация LinkedListTabulatedFunction в файл: " + linkedListFile);
                try (ObjectOutputStream oos = new ObjectOutputStream(
                        new FileOutputStream(linkedListFile))) {
                    oos.writeObject(linkedListFunction);
                    System.out.println("Успешно сериализовано");
                } catch (IOException e) {
                    System.out.println("Ошибка сериализации: " + e.getMessage());
                }

                // Десериализация
                TabulatedFunction deserializedLinkedList = null;
                System.out.println("Десериализация из файла: " + linkedListFile);
                try (ObjectInputStream ois = new ObjectInputStream(
                        new FileInputStream(linkedListFile))) {
                    deserializedLinkedList = (TabulatedFunction) ois.readObject();
                    System.out.println("Успешно десериализовано");
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Ошибка десериализации: " + e.getMessage());
                }

                // Сравнение
                if (deserializedLinkedList != null) {
                    System.out.println("\nСравнение исходной и десериализованной (LinkedList) функций:");
                    System.out.println("Индекс | Исходная Y | Десериализ. Y | Разница");
                    System.out.println("------------------------------------------------");
                    
                    double maxDiff = 0;
                    for (int i = 0; i < linkedListFunction.getPointsCount(); i++) {
                        double originalY = linkedListFunction.getPointY(i);
                        double deserializedY = deserializedLinkedList.getPointY(i);
                        double diff = Math.abs(originalY - deserializedY);
                        maxDiff = Math.max(maxDiff, diff);
                        
                        System.out.printf("  %2d   |  %6.4f   |  %6.4f     |  %.8f%n", 
                            i, originalY, deserializedY, diff);
                    }
                    System.out.printf("Максимальная разница: %.8f%n", maxDiff);
                }

                // Тест 3: ExternalizableArrayTabulatedFunction
                System.out.println("\n--- Тест 3: ExternalizableArrayTabulatedFunction ---");

                // Создаем функцию с использованием ExternalizableArrayTabulatedFunction
                TabulatedFunction extArrayFunction = new ExternalizableArrayTabulatedFunction(0, 10, 11);
                for (int i = 0; i < extArrayFunction.getPointsCount(); i++) {
                    double x = extArrayFunction.getPointX(i);
                    extArrayFunction.setPointY(i, x); // y = x
                }

                String externalizableArrayFile = "externalizable_array_function.ser";

                // Сериализация
                try (ObjectOutputStream oos = new ObjectOutputStream(
                        new FileOutputStream(externalizableArrayFile))) {
                    oos.writeObject(extArrayFunction);
                    System.out.println("Сериализовано в файл: " + externalizableArrayFile);
                } catch (IOException e) {
                    System.out.println("Ошибка сериализации: " + e.getMessage());
                }

                // Десериализация
                TabulatedFunction deserializedExtArrayFunction = null;
                try (ObjectInputStream ois = new ObjectInputStream(
                        new FileInputStream(externalizableArrayFile))) {
                    deserializedExtArrayFunction = (TabulatedFunction) ois.readObject();
                    System.out.println("Десериализовано из файла");
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Ошибка десериализации: " + e.getMessage());
                }

                // Сравнение
                if (deserializedExtArrayFunction != null) {
                    System.out.println("\nСравнение исходной и десериализованной (Externalizable Array) функций:");
                    System.out.println("Индекс | Исходная Y | Десериализ. Y | Разница");
                    System.out.println("------------------------------------------------");
                    
                    double maxDiff = 0;
                    for (int i = 0; i < extArrayFunction.getPointsCount(); i++) {
                        double originalY = extArrayFunction.getPointY(i);
                        double deserializedY = deserializedExtArrayFunction.getPointY(i);
                        double diff = Math.abs(originalY - deserializedY);
                        maxDiff = Math.max(maxDiff, diff);
                        
                        System.out.printf("  %2d   |  %6.4f   |  %6.4f     |  %.8f%n", 
                            i, originalY, deserializedY, diff);
                    }
                    System.out.printf("Максимальная разница: %.8f%n", maxDiff);
                }

                // Тест 4: ExternalizableLinkedListTabulatedFunction
                    System.out.println("\n--- Тест 4: ExternalizableLinkedListTabulatedFunction ---");

                    TabulatedFunction extLinkedListFunction = null;
                    TabulatedFunction deserializedExtLinkedListFunction = null;
                    String externalizableLinkedListFile = "externalizable_linkedlist_function.ser";

                    try {
                        // Создаем функцию с использованием ExternalizableLinkedListTabulatedFunction
                        System.out.println("Создание ExternalizableLinkedListTabulatedFunction(0, 10, 11)...");
                        extLinkedListFunction = new ExternalizableLinkedListTabulatedFunction(0, 10, 11);
                        System.out.println("Функция создана успешно!");
                        System.out.println("Количество точек: " + extLinkedListFunction.getPointsCount());
                        
                        for (int i = 0; i < extLinkedListFunction.getPointsCount(); i++) {
                            double x = extLinkedListFunction.getPointX(i);
                            extLinkedListFunction.setPointY(i, x); // y = x
                        }

                        // Сериализация
                        try (ObjectOutputStream oos = new ObjectOutputStream(
                                new FileOutputStream(externalizableLinkedListFile))) {
                            oos.writeObject(extLinkedListFunction);
                            System.out.println("Сериализовано в файл: " + externalizableLinkedListFile);
                        } catch (IOException e) {
                            System.out.println("Ошибка сериализации: " + e.getMessage());
                            e.printStackTrace();
                        }

                        // Десериализация
                        try (ObjectInputStream ois = new ObjectInputStream(
                             new FileInputStream(externalizableLinkedListFile))) {
                            deserializedExtLinkedListFunction = (TabulatedFunction) ois.readObject();
                            System.out.println("Десериализовано из файла");
                           } catch (IOException | ClassNotFoundException e) {
                            System.out.println("Ошибка десериализации: " + e.getMessage());
                            e.printStackTrace();
                        }

                        // Сравнение
                        if (deserializedExtLinkedListFunction != null) {
                            System.out.println("\nСравнение исходной и десериализованной (Externalizable LinkedList) функций:");
                            System.out.println("Индекс | Исходная Y | Десериализ. Y | Разница");
                            System.out.println("------------------------------------------------");
                            
                            double maxDiff = 0;
                            for (int i = 0; i < extLinkedListFunction.getPointsCount(); i++) {
                                double originalY = extLinkedListFunction.getPointY(i);
                                double deserializedY = deserializedExtLinkedListFunction.getPointY(i);
                                double diff = Math.abs(originalY - deserializedY);
                                maxDiff = Math.max(maxDiff, diff);
                                
                                System.out.printf("  %2d   |  %6.4f   |  %6.4f     |  %.8f%n", 
                                    i, originalY, deserializedY, diff);
                            }
                            System.out.printf("Максимальная разница: %.8f%n", maxDiff);
                        }
                        
                    } catch (Exception e) {
                        System.out.println("ОШИБКА в тесте ExternalizableLinkedListTabulatedFunction: " + e.getMessage());
                        e.printStackTrace();
                    }

                    // Теперь переменные доступны в этой области видимости

                    // Вывод значений на отрезке от 0 до 10 с шагом 1
                    System.out.println("\n=== ВЫВОД ЗНАЧЕНИЙ ln(e^x) НА ОТРЕЗКЕ [0, 10] С ШАГОМ 1 ===");
                    System.out.println("x | Теоретическое | Табулированное | Array (Serializable) | LinkedList (Serializable) | Array (Externalizable) | LinkedList (Externalizable)");
                    System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------");

                    for (int i = 0; i <= 10; i++) {
                        double x = i;
                        double theoretical = x;
                        
                        // Безопасный доступ к значениям функций
                        double tabulated = tabulatedLnOfExp != null ? tabulatedLnOfExp.getFunctionValue(x) : Double.NaN;
                        double deserializedArray = deserializedFunction != null ? deserializedFunction.getFunctionValue(x) : Double.NaN;
                        double deserializedLinked = deserializedLinkedList != null ? deserializedLinkedList.getFunctionValue(x) : Double.NaN;
                        double deserializedExtArray = deserializedExtArrayFunction != null ? deserializedExtArrayFunction.getFunctionValue(x) : Double.NaN;
                        double deserializedExtLinked = deserializedExtLinkedListFunction != null ? deserializedExtLinkedListFunction.getFunctionValue(x) : Double.NaN;
                        
                        System.out.printf("%2d | %6.4f      | %6.4f        | %6.4f               | %6.4f                   | %6.4f                | %6.4f%n",
                            i, theoretical, tabulated, deserializedArray, deserializedLinked, deserializedExtArray, deserializedExtLinked);
                    }

                    // Проверка идентичности всех реализаций
                    System.out.println("\n=== ПРОВЕРКА ИДЕНТИЧНОСТИ ВСЕХ РЕАЛИЗАЦИЙ ===");
                    boolean allEqual = true;
                    for (int i = 0; i <= 10; i++) {
                        double x = i;
                        double arraySerVal = deserializedFunction != null ? deserializedFunction.getFunctionValue(x) : Double.NaN;
                        double linkedSerVal = deserializedLinkedList != null ? deserializedLinkedList.getFunctionValue(x) : Double.NaN;
                        double arrayExtVal = deserializedExtArrayFunction != null ? deserializedExtArrayFunction.getFunctionValue(x) : Double.NaN;
                        double linkedExtVal = deserializedExtLinkedListFunction != null ? deserializedExtLinkedListFunction.getFunctionValue(x) : Double.NaN;
                        
                        if (Math.abs(arraySerVal - linkedSerVal) > 1e-10 || 
                            Math.abs(arraySerVal - arrayExtVal) > 1e-10 ||
                            Math.abs(arraySerVal - linkedExtVal) > 1e-10) {
                            System.out.printf("РАЗЛИЧИЕ в x=%d: Serializable Array=%.6f, Serializable LinkedList=%.6f, " +
                                            "Externalizable Array=%.6f, Externalizable LinkedList=%.6f%n", 
                                            i, arraySerVal, linkedSerVal, arrayExtVal, linkedExtVal);
                            allEqual = false;
                        }
                    }

                    if (allEqual) {
                        System.out.println(" Все реализации дают одинаковые результаты!");
                    }
                }catch (Exception e) { // Этот catch соответствует самому первому try
                    System.err.println("Ошибка во время тестирования: " + e.getMessage());
                    e.printStackTrace();
                }
            }

    
    
            /*System.out.println("=== ТЕСТИРОВАНИЕ ПАКЕТА functions.basic ===");
    Sin sin = new Sin();
    Cos cos = new Cos();
    //1 exp
        Exp exp = new Exp();
        System.out.println("#1 Exp");
        System.out.println("Область определения: (" + 
            exp.getLeftDomainBorder() + ", " + 
            exp.getRightDomainBorder() + ")");
        double c = 1.0; // Проверяем в точке x = 1.0
        double ourExp = exp.getFunctionValue(c);
        System.out.printf("e^%.1f = %.10f", c, ourExp);
    // 2 log 
        Log log = new Log(Math.E); // Натуральный логарифм (основание e)
        System.out.println("#2 Log (натуральный)");
        System.out.println("Область определения: (" + 
            log.getLeftDomainBorder() + ", " + 
            log.getRightDomainBorder() + ")");
        double d = Math.E; // Проверяем в точке x = e
        double ourLog = log.getFunctionValue(d);
        System.out.printf("ln(%.3f) = %.10f", d, ourLog);
        double angle;
        double value;
    // 3 sin
        System.out.println("\n #3 Sin");
        System.out.println("Область определения: (" + 
            sin.getLeftDomainBorder() + ", " + 
            sin.getRightDomainBorder() + ")");
        angle = Math.PI / 2; // 90 градусов
        value = sin.getFunctionValue(angle);
        System.out.printf("sin(90) = %.10f", value);
    //4 cos
        System.out.println("\n#4 Cos");
        System.out.println("Область определения: (" + 
            cos.getLeftDomainBorder() + ", " + 
            cos.getRightDomainBorder() + ")");
        angle = Math.PI; // 180 градусов
        value = cos.getFunctionValue(angle);
        System.out.printf("cos(180) = %.10f", value);
    // 5 tg
        Tan tan = new Tan();
        System.out.println("\n#5 Tg");
        System.out.println("Область определения: (" + 
            tan.getLeftDomainBorder() + ", " + 
            tan.getRightDomainBorder() + ")");
        angle = Math.PI / 4; // 45 градусов
        value = tan.getFunctionValue(angle);
        System.out.printf("tg(45) = %.10f", value);

    double[] angles = {0, Math.PI/6, Math.PI/4, Math.PI/3, Math.PI/2};
    String[] names = {"0", "pi/6", "pi/4", "pi/3", "pi/2"};

    //6 sum
        System.out.println("\n#6 ===Sum===");
        Sum sum1 = new Sum(sin, cos);
        System.out.println("   Область определения суммы: (" + 
            sum1.getLeftDomainBorder() + ", " + 
            sum1.getRightDomainBorder() + ")");

        System.out.println("\n   Проверка значений в точках:");
        
        
        for (int i = 0; i < angles.length; i++) {
            double ang = angles[i];
            double sumValue = sum1.getFunctionValue(ang);
            double sinVal = sin.getFunctionValue(ang);
            double cosVal = cos.getFunctionValue(ang);
            System.out.printf("     sin(%s) + cos(%s) = %.6f + %.6f = %.6f%n",
                names[i], names[i], sinVal, cosVal, sumValue);
        }

        //6 mult
        System.out.println("\n#7 ===Mult===");
        Mult mult1 = new Mult(sin, cos);
        System.out.println("   Область определения произведения: (" + 
            mult1.getLeftDomainBorder() + ", " + 
            mult1.getRightDomainBorder() + ")");

        System.out.println("\n   Проверка значений в точках:");

        for (int i = 0; i < angles.length; i++) {
            double ang = angles[i];
            double multValue = mult1.getFunctionValue(ang);
            double sinVal = sin.getFunctionValue(ang);
            double cosVal = cos.getFunctionValue(ang);
            System.out.printf("     sin(%s) * cos(%s) = %.6f * %.6f = %.6f%n",
                names[i], names[i], sinVal, cosVal, multValue);
        }

        // 8 Power
            System.out.println("\n#8 ===Power===");
            Power sinSquared = new Power(sin, 2);
            System.out.println("   sin(x)^2:");
            System.out.println("   Область определения: (" + 
                sinSquared.getLeftDomainBorder() + ", " + 
                sinSquared.getRightDomainBorder() + ")");

            System.out.println("\n   Проверка значений в точках:");

            for (int i = 0; i < angles.length; i++) {
                double ang = angles[i];
                double powerValue = sinSquared.getFunctionValue(ang);
                double sinVal = sin.getFunctionValue(ang);
                System.out.printf("     sin(%s)^2 = %.6f^2 = %.6f%n",
                    names[i], sinVal, powerValue);
                }

        // 9 Scale
            System.out.println("\n#9 ===Scale (Масштабирование функций)===");

            System.out.println("   Исходная функция: sin(x)");
            System.out.println("   Область определения: (" + 
                sin.getLeftDomainBorder() + ", " + sin.getRightDomainBorder() + ")");

            // 1. Растяжение по X в 2 раза, по Y в 3 раза
            Scale stretchedSin = new Scale(sin, 2.0, 3.0);
            System.out.println("\n   1. sin(x/2) * 3 (растяжение):");
            System.out.println("      Область определения: (" + 
                stretchedSin.getLeftDomainBorder() + ", " + 
                stretchedSin.getRightDomainBorder() + ")");
            for (double x = -Math.PI; x <= Math.PI; x += Math.PI/2) {
                double value1 = stretchedSin.getFunctionValue(x);
                System.out.printf("      x = %.2f: f(%.2f) = %.6f%n", x, x, value1);
            }

        // 10 Shift 
            System.out.println("\n#10 ===Shift (Сдвиг функций)===");

            System.out.println("   Исходная функция: sin(x)");
            System.out.println("   Область определения: (" + 
                sin.getLeftDomainBorder() + ", " + sin.getRightDomainBorder() + ")");

            // 1. Сдвиг по X на π/2 вправо, по Y на 1 вверх
            Shift shiftedSin1 = new Shift(sin, Math.PI/2, 1.0);
            System.out.println("\n   1. sin(x - pi/2) + 1:");
            System.out.println("      Область определения: (" + 
                shiftedSin1.getLeftDomainBorder() + ", " + 
                shiftedSin1.getRightDomainBorder() + ")");
            for (double x = -Math.PI; x <= Math.PI; x += Math.PI/2) {
                double value2 = shiftedSin1.getFunctionValue(x);
                System.out.printf("      x = %.2f: f(%.2f) = %.6f%n", x, x, value2);
            }

        // 11 Composition
            System.out.println("\n#11 ===Composition (Композиция функций)===");

            // 1. sin(cos(x)) - внешняя sin, внутренняя cos
            Composition sinOfCos = new Composition(sin, cos);
            System.out.println("\n   1. sin(cos(x)):");
            System.out.println("      Область определения: [" + 
                sinOfCos.getLeftDomainBorder() + ", " + 
                sinOfCos.getRightDomainBorder() + "]");
            
            System.out.println("\n      Проверка значений в точках:");
            
            for (int i = 0; i < angles.length; i++) {
                double x = angles[i];
                double actual = sinOfCos.getFunctionValue(x);
                double expected = Math.sin(Math.cos(x));
                
                System.out.printf("     x = %-5s: результат = %7.5f, ожидание = %7.5f %n",
                names[i], actual, expected);
        }

        // 12 Functions
         System.out.println("=== Тестирование класса Functions ===");
             // 1. Сдвиг
            System.out.println("\n 1) Сдвиг");
            Function shiftedSin = Functions.shift(sin, Math.PI/2, 1.0);
            System.out.println("\n1. sin(x - pi/2) + 1:");
            System.out.println("   sin(0 - pi/2) + 1 = " + shiftedSin.getFunctionValue(0));
            
            // 2. Масштабирование
            System.out.println("\n 2) Масштабирование");
            Function scaledSin = Functions.scale(sin, 2.0, 3.0);
            System.out.println("\n2. 3 * sin(x/2):");
            System.out.println("   3 * sin(pi/2) = " + scaledSin.getFunctionValue(Math.PI));
            
            // 3. Возведение в степень
            System.out.println("\n 3) Возведение в степень");
            Function sinSquaredFunc = Functions.power(sin, 2.0);
            System.out.println("\n3. sin²(x):");
            System.out.println("   sin²(pi/4) = " + sinSquaredFunc.getFunctionValue(Math.PI/4));
            
            // 4. Сумма функций
            System.out.println("\n 4) Сумма функций");
            Function sinPlusCos = Functions.sum(sin, cos);
            System.out.println("\n4. sin(x) + cos(x):");
            System.out.println("   sin(pi/4) + cos(pi/4) = " + sinPlusCos.getFunctionValue(Math.PI/4));
            
            // 5. Произведение функций
            System.out.println("\n 5) Произведение функций");
            Function sinTimesCos = Functions.mult(sin, cos);
            System.out.println("\n5. sin(x) * cos(x):");
            System.out.println("   sin(pi/4) * cos(pi/4) = " + sinTimesCos.getFunctionValue(Math.PI/4));
            
            // 6. Композиция функций
            System.out.println("\n 6) Композиция функций");
            Function sinOfCosFunc = Functions.composition(sin, cos);
            System.out.println("\n6. sin(cos(x)):");
            System.out.println("   sin(cos(0)) = " + sinOfCosFunc.getFunctionValue(0));
           
            // 7. Попытка создать объект Functions (должна завершиться ошибкой)
            System.out.println("\n 7). Попытка создать объект Functions:");
            try {
                // Functions functions = new Functions(); // Не скомпилируется
                // Для теста можно использовать рефлексию
                System.out.println("   Конструктор приватный - создание невозможно ");
            } catch (Exception e) {
                System.out.println("   Ошибка: " + e.getMessage());
            }

        // 
            System.out.println("\n=== Тестирование TabulatedFunctions ===");
            try {
            // 1. Табулирование синуса на [0, π] с 10 точками
            System.out.println("\n1. Табулирование sin(x) на [0, pi] с 10 точками:");
            TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
            
            System.out.println("   Количество точек: " + tabulatedSin.getPointsCount());
            System.out.println("   Левая граница: " + tabulatedSin.getLeftDomainBorder());
            System.out.println("   Правая граница: " + tabulatedSin.getRightDomainBorder());
            
            // Вывод нескольких значений
            System.out.println("   Некоторые значения:");
            for (int i = 0; i < tabulatedSin.getPointsCount(); i += 2) {
                System.out.printf("     x = %.3f, y = %.3f%n", 
                    tabulatedSin.getPointX(i), tabulatedSin.getPointY(i));
            }
                    } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
                }
            }        /* 
    TabulatedFunction parabola;
    if (args.length > 0 && args[0].equalsIgnoreCase("linked")) {
            parabola = new LinkedListTabulatedFunction(0.0, 10.0, 11);
            System.out.println("\n === Используется LinkedListTabulatedFunction ===");
        } else {
            parabola = new ArrayTabulatedFunction(0.0, 10.0, 11);
            System.out.println("\n === Используется ArrayTabulatedFunction ===");
        }

    for (int i = 0; i < parabola.getPointsCount(); i++) {
            double x = parabola.getPointX(i);
            double y = x * x; 
            parabola.setPointY(i, y);
        }
        System.out.println("Табулированная функция y = x^2:");
        System.out.println("Область определения: от " + parabola.getLeftDomainBorder() + 
                         " до " + parabola.getRightDomainBorder());
        System.out.println("Количество точек: " + parabola.getPointsCount());
        
        System.out.println("Точки функции:");
        for (int j = 0; j < parabola.getPointsCount(); j++) {
            System.out.println("  (" + parabola.getPointX(j) + "; " + parabola.getPointY(j) + ")");
        }
        
        System.out.println("\n getPoint()");
        System.out.println("\n Получение точки с индексом 5:");
        FunctionPoint point5 = parabola.getPoint(5);
        System.out.println("   Точка[5] = (" + point5.get_x() + "; " + point5.get_y() + ")");
        
        // Тестирование Function
        Function func = parabola;
        
        System.out.println("\n=== Тестирование через интерфейс Function ===");
        System.out.println("Левая граница (через Function): " + func.getLeftDomainBorder());
        System.out.println("Правая граница (через Function): " + func.getRightDomainBorder());
        System.out.println("f(2.0) (через Function): " + func.getFunctionValue(2.0));
        System.out.println("f(5.0) (через Function): " + func.getFunctionValue(5.0));
        System.out.println("f(15.0) вне области определения: " + func.getFunctionValue(15.0));

        System.out.println("\n Проверка исключений");
        
        try {
            // 1. getPoint() с неверным индексом 25:
            System.out.println("\n1. Попытка получить точку с индексом 25:");
            parabola.getPoint(25);
            System.out.println("   ОШИБКА: Исключение не было выброшено!");
        } catch (Exception e) {
            System.out.println(e.getClass().getSimpleName());
        }
        
        try {
            // 2.setPoint() с нарушением порядка X 
            System.out.println("\n2. Попытка установить точку с нарушением порядка X:");
            FunctionPoint badPoint = new FunctionPoint(1.0, 100.0); // X=1.0 уже существует
            parabola.setPoint(2, badPoint);
            System.out.println("   ОШИБКА: Исключение не было выброшено!");
        } catch (Exception e) {
            System.out.println( e.getClass().getSimpleName() + 
                             " - " + e.getMessage());
        }
        
        try {
            // 3. addPoint() с существующим X 
            System.out.println("\n3. Попытка добавить точку с существующим X (5.0):");
            parabola.addPoint(new FunctionPoint(5.0, 50.0));
            System.out.println("   ОШИБКА: Исключение не было выброшено!");
        } catch (Exception e) {
            System.out.println(e.getClass().getSimpleName() + 
                             " - " + e.getMessage());
        }
        
        try {
            // 4. setPointX() с нарушением порядка
            System.out.println("\n4. Попытка установить X точки[3] = 1.0 (нарушение порядка):");
            parabola.setPointX(3, 1.0);
            System.out.println("   ОШИБКА: Исключение не было выброшено!");
        } catch (Exception e) {
            System.out.println( e.getClass().getSimpleName() + 
                             " - " + e.getMessage());
        }
        
        try {
            // 5.  deletePoint() когда точек меньше 3
            System.out.println("\n5. Попытка удалить точку при недостаточном количестве:");
            TabulatedFunction smallFunc = new ArrayTabulatedFunction(0.0, 2.0, 2);
            smallFunc.deletePoint(0);
            System.out.println("   ОШИБКА: Исключение не было выброшено!");
        } catch (Exception e) {
            System.out.println(e.getClass().getSimpleName() + 
                             " - " + e.getMessage());
        }
        
        try {
            // 6. конструктор с некорректными границами
            System.out.println("\n6. Попытка создать функцию с leftX >= rightX:");
            new ArrayTabulatedFunction(10.0, 5.0, 10);
            System.out.println("   ОШИБКА: Исключение не было выброшено!");
        } catch (Exception e) {
            System.out.println( e.getClass().getSimpleName() + 
                             " - " + e.getMessage());
        }

        try {
            // 7 конструктор с одной точкой
            System.out.println("\n7. Конструктор с pointsCount < 2:");
            new ArrayTabulatedFunction(0.0, 10.0, 1);
            System.out.println(" ОШИБКА: Исключение не было выброшено!");
            } catch (IllegalArgumentException e) {
                System.out.println( e.getClass().getSimpleName() + " - " + e.getMessage());
            }

        try {
            //8  setPoint() с неверным индексом
            System.out.println("\n8. setPointY() с индексом 100:");
            parabola.setPointY(100, 50.0);
            System.out.println(" ОШИБКА: Исключение не было выброшено!");
            } catch (Exception e) {
                System.out.println( e.getClass().getSimpleName() + " - " + e.getMessage());
            }

        try {
            // 9 getPointX
            System.out.println("\n9. getPointX() с индексом -5:");
            parabola.getPointX(-5);
            System.out.println("  ОШИБКА: Исключение не было выброшено!");
            } catch (Exception e) {
                System.out.println( e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        try {
            // 10 getPointY
            System.out.println("\n10. getPointX() с индексом 57:");
            parabola.getPointY(57);
            System.out.println("  ОШИБКА: Исключение не было выброшено!");
            } catch (Exception e) {
                System.out.println( e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        System.out.println("\n=== Тестирование конструктора с массивом точек ===");
        
        try {
            // 11 Создание функции из массива точек
            System.out.println("\n11. Создание функции из массива точек:");
            FunctionPoint[] pointArray = {
                new FunctionPoint(1.0, 1.0),
                new FunctionPoint(2.0, 4.0),
                new FunctionPoint(3.0, 9.0),
                new FunctionPoint(4.0, 16.0)
            };
            
            if (args.length > 0 && args[0].equalsIgnoreCase("linked")) {
                TabulatedFunction funcFromPoints = new LinkedListTabulatedFunction(pointArray);
                System.out.println("LinkedListTabulatedFunction создан из массива точек");
            } else {
                TabulatedFunction funcFromPoints = new ArrayTabulatedFunction(pointArray);
                System.out.println("ArrayTabulatedFunction создан из массива точек");
            }
            
            System.out.println("Успешно создана функция из " + pointArray.length + " точек");
            
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        
        try {
            // Тест 12: Неупорядоченные точки
            System.out.println("\n12. Неупорядоченные точки:");
            FunctionPoint[] unorderedArray = {
                new FunctionPoint(3.0, 9.0),
                new FunctionPoint(1.0, 1.0), // Нарушение порядка
                new FunctionPoint(4.0, 16.0)
            };
            
            if (args.length > 0 && args[0].equalsIgnoreCase("linked")) {
                new LinkedListTabulatedFunction(unorderedArray);
            } else {
                new ArrayTabulatedFunction(unorderedArray);
            }
            System.out.println("ОШИБКА: Исключение не было выброшено для неупорядоченных точек!");
            
        } catch (IllegalArgumentException e) {
            System.out.println( e.getMessage());
        }
        
        try {
            // Тест 13: Менее 2 точек
            System.out.println("\n13. Менее 2 точек:");
            FunctionPoint[] singlePoint = {
                new FunctionPoint(1.0, 1.0)
            };
            
            if (args.length > 0 && args[0].equalsIgnoreCase("linked")) {
                new LinkedListTabulatedFunction(singlePoint);
            } else {
                new ArrayTabulatedFunction(singlePoint);
            }
            System.out.println("ОШИБКА: Исключение не было выброшено для менее 2 точек!");
            
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n Замена точки с индексом 5:");
        FunctionPoint newPoint = new FunctionPoint(5.0, 30.0);
        try {
            parabola.setPoint(5, newPoint);
        } catch (InappropriateFunctionPointException e) {
            System.out.println("Ошибка: точка " + newPoint + " не может быть добавлена.");
        }
        System.out.println("   После замены: (" + parabola.getPointX(5) + "; " + parabola.getPointY(5) + ")");

        System.out.println("\n setPointX() и setPointY()");
        System.out.println("\n Изменение X точки с индексом 3:");
        System.out.println("   До: (" + parabola.getPointX(3) + "; " + parabola.getPointY(3) + ")");
        try {
            parabola.setPointX(3, 3.5);
            System.out.println("   После: (" + parabola.getPointX(3) + "; " + parabola.getPointY(3) + ")");
        } catch (InappropriateFunctionPointException e) {
            System.out.println("   Ошибка при изменении X: " + e.getMessage());
        }
        System.out.println("\n Изменение Y точки с индексом 3:");
        parabola.setPointY(3, 20.0);
        System.out.println("   После изменения Y: (" + parabola.getPointX(3) + "; " + parabola.getPointY(3) + ")");
        
          System.out.println("\n addPoint()");
        System.out.println("Точки до добавления (первые 5):");
        for (int i = 0; i < Math.min(5, parabola.getPointsCount()); i++) {
            System.out.println("   [" + i + "] = (" + parabola.getPointX(i) + "; " + parabola.getPointY(i) + ")");
        }
        
        System.out.println("\n Добавление новой точки (2.5, 10.0):");
         try {
            parabola.addPoint(new FunctionPoint(2.5, 10.0));
            System.out.println("   Количество точек после добавления: " + parabola.getPointsCount());
            
            System.out.println("\nПоиск добавленной точки:");
            for (int i = 0; i < parabola.getPointsCount(); i++) {
                if (Math.abs(parabola.getPointX(i) - 2.5) < 1e-10) {
                    System.out.println("   Найдена в позиции " + i + ": (" + 
                                     parabola.getPointX(i) + "; " + parabola.getPointY(i) + ")");
                    break;
                }
            }
        } catch (InappropriateFunctionPointException e) {
            System.out.println("   Ошибка добавления точки: " + e.getMessage());
        }
        System.out.println("\n Поиск добавленной точки:");
        for (int i = 0; i < parabola.getPointsCount(); i++) {
            if (Math.abs(parabola.getPointX(i) - 2.5) < 1e-10) {
                System.out.println("   Найдена в позиции " + i + ": (" + 
                                 parabola.getPointX(i) + "; " + parabola.getPointY(i) + ")");
                break;
            }
        }
        
        System.out.println("\n deletePoint()");
        System.out.println("Удаление точки с индексом 2:");
        System.out.println("   Точка[2] до удаления: (" + parabola.getPointX(2) + "; " + parabola.getPointY(2) + ")");
        parabola.deletePoint(2);
        System.out.println("   Количество точек после удаления: " + parabola.getPointsCount());
        System.out.println("   Точка[2] после удаления: (" + parabola.getPointX(2) + "; " + parabola.getPointY(2) + ")");


        System.out.println("\n Проверка порядка точек после всех операций");
        System.out.println("X координаты в порядке возрастания:");
        for (int i = 0; i < parabola.getPointsCount(); i++) {
            System.out.println("   [" + i + "] X = " + parabola.getPointX(i));
        }
        // Вычисляем значение функции в некоторых точках
        System.out.println("\nЗначения функции:");
        System.out.println("f(1.0) = " + parabola.getFunctionValue(1.0));
        System.out.println("f(2.5) = " + parabola.getFunctionValue(2.5));
        System.out.println("f(6.4) = " + parabola.getFunctionValue(6.4));
        System.out.println("f(11.0) = " + parabola.getFunctionValue(11.0)); 
    
    
}
*/

}