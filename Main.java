import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. sin и cos на отрезке от 0 до pi с шагом 0,1
            System.out.println("1. Sin и Cos на отрезке [0, pi] с шагом 0.1:");
            Function sinFunc = new Sin(); // создаем объект синуса
            Function cosFunc = new Cos(); // создаем объект косинуса

            System.out.println("Sin(x):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("sin(%.1f) = %.6f\n", x, sinFunc.getFunctionValue(x)); // выводим значения синуса
            }

            System.out.println("\nCos(x):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("cos(%.1f) = %.6f\n", x, cosFunc.getFunctionValue(x)); // выводим значения косинуса
            }

            // 2. табулированные аналоги sin и cos с 10 точками
            System.out.println("\n2. Табулированные аналоги Sin и Cos (10 точек):");
            TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sinFunc, 0, Math.PI, 10); // создаем табулированный синус
            TabulatedFunction tabulatedCos = TabulatedFunctions.tabulate(cosFunc, 0, Math.PI, 10); // создаем табулированный косинус

            System.out.println("Сравнение точных и табулированных значений:");
            for (double x = 0; x <= Math.PI + 1e-10; x += 0.1) {
                double exactSin = sinFunc.getFunctionValue(x); // получаем точное значение синуса
                double tabSin = tabulatedSin.getFunctionValue(x); // получаем табулированное значение синуса
                double exactCos = cosFunc.getFunctionValue(x); // получаем точное значение косинуса
                double tabCos = tabulatedCos.getFunctionValue(x); // получаем табулированное значение косинуса

                double sinError = Math.abs(exactSin - tabSin); // вычисляем ошибку для синуса
                double cosError = Math.abs(exactCos - tabCos); // вычисляем ошибку для косинуса

                System.out.printf("x=%.1f: sin=%.6f (tab=%.6f, err=%.6f) | cos=%.6f (tab=%.6f, err=%.6f)\n",
                        x, exactSin, tabSin, sinError, exactCos, tabCos, cosError); // выводим сравнение
            }

            System.out.println("\nТочки табулированного Sin:");
            for (int i = 0; i < tabulatedSin.getPointsCount(); i++) {
                System.out.printf("(%.4f, %.6f) ", tabulatedSin.getPointX(i), tabulatedSin.getPointY(i)); // выводим точки табулированного синуса
            }
            System.out.println();

            System.out.println("\nТочки табулированного Cos:");
            for (int i = 0; i < tabulatedCos.getPointsCount(); i++) {
                System.out.printf("(%.4f, %.6f) ", tabulatedCos.getPointX(i), tabulatedCos.getPointY(i)); // выводим точки табулированного косинуса
            }
            System.out.println();

            // 3. сумма квадратов табулированных синуса и косинуса
            System.out.println("\n3. Сумма квадратов табулированных Sin и Cos:");
            System.out.println("sin^2(x) + cos^2(x) (должно быть близко к 1):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                Function sin2 = Functions.power(tabulatedSin, 2); // создаем функцию квадрата синуса
                Function cos2 = Functions.power(tabulatedCos, 2); // создаем функцию квадрата косинуса
                Function sum = Functions.sum(sin2, cos2); // создаем функцию суммы квадратов
                System.out.printf("x=%.1f: sin^2 + cos^2 = %.8f\n", x, sum.getFunctionValue(x)); // выводим значение суммы квадратов
            }

            // исследование влияния количества точек
            System.out.println("\nИсследование влияния количества точек на точность:");
            for (int points : new int[]{10, 20, 30}) {
                TabulatedFunction Tabsin = TabulatedFunctions.tabulate(sinFunc, 0, Math.PI, points); // создаем табулированный синус с разным количеством точек
                TabulatedFunction Tabcos = TabulatedFunctions.tabulate(cosFunc, 0, Math.PI, points); // создаем табулированный косинус с разным количеством точек

                double maxError = 0; // инициализируем максимальную ошибку
                for (double x = 0; x <= Math.PI; x += 0.1) {
                    Function exact = Functions.sum(Functions.power(Tabsin, 2), Functions.power(Tabcos, 2)); // создаем функцию суммы квадратов
                    maxError = Math.max(maxError, Math.abs(exact.getFunctionValue(x) - 1.0)); // обновляем максимальную ошибку
                }
                System.out.printf("Точек: %d, максимальное отклонение от 1: %.8f\n", points, maxError); // выводим результат исследования
            }

            // 4. экспонента и текстовый файл
            System.out.println("\n4. Экспонента и текстовый файл:");
            Function expFunc = new Exp(); // создаем объект экспоненты
            TabulatedFunction tabulatedExp = TabulatedFunctions.tabulate(expFunc, 0, 10, 11); // создаем табулированную экспоненту

            // запись в текстовый файл
            FileWriter textWriter = new FileWriter("exp_function.txt"); // создаем файловый писатель
            TabulatedFunctions.writeTabulatedFunction(tabulatedExp, textWriter); // записываем функцию в файл
            textWriter.close(); // закрываем писатель

            // чтение из текстового файла
            FileReader textReader = new FileReader("exp_function.txt"); // создаем файловый читатель
            TabulatedFunction readExp = TabulatedFunctions.readTabulatedFunction(textReader); // читаем функцию из файла
            textReader.close(); // закрываем читатель

            System.out.println("Сравнение исходной и прочитанной экспоненты:");
            for (int i = 0; i < tabulatedExp.getPointsCount(); i++) {
                double x = tabulatedExp.getPointX(i); // получаем x координату исходной функции
                double original = tabulatedExp.getPointY(i); // получаем y координату исходной функции
                double fromFile = readExp.getPointY(i); // получаем y координату из файла
                System.out.printf("x=%.1f: исходная=%.6f, из файла=%.6f, совпадают=%b\n", x, original, fromFile, Math.abs(original - fromFile) < 1e-10); // выводим сравнение
            }

            // 5. логарифм и текстовый файл
            System.out.println("\n5. Логарифм и текстовый файл:");
            Function logFunc = new Log(Math.E); // создаем натуральный логарифм
            TabulatedFunction tabulatedLog = TabulatedFunctions.tabulate(logFunc, 0.1, 10, 11); // создаем табулированный логарифм от 0.1 т.к. ln(0) не определен

            // запись в текстовый файл (имя файла отличается от предыдущего)
            FileOutputStream out = new FileOutputStream("log_function.txt"); // создаем выходной поток
            TabulatedFunctions.outputTabulatedFunction(tabulatedLog, out); // записываем функцию в бинарном формате
            out.close(); // закрываем поток

            // чтение из текстового файла
            FileInputStream in = new FileInputStream("log_function.txt"); // создаем входной поток
            TabulatedFunction readLog = TabulatedFunctions.inputTabulatedFunction(in); // читаем функцию из бинарного файла
            in.close(); // закрываем поток

            System.out.println("Сравнение исходного и прочитанного логарифма:");
            for (int i = 0; i < tabulatedLog.getPointsCount(); i++) {
                double x = tabulatedLog.getPointX(i); // получаем x координату исходной функции
                double original = tabulatedLog.getPointY(i); // получаем y координату исходной функции
                double fromFile = readLog.getPointY(i); // получаем y координату из файла
                System.out.printf("x=%.1f: исходный=%.6f, из файла=%.6f, совпадают=%b\n", x, original, fromFile, Math.abs(original - fromFile) < 1e-10); // выводим сравнение
            }

            System.out.println("\nСериализация:");

            TabulatedFunction LnExp = TabulatedFunctions.tabulate(Functions.composition(new Log(Math.E), new Exp()), 0, 10, 11); // создаем табулированную функцию ln(exp(x))
            FileOutputStream serialize = new FileOutputStream("serial.ser"); // создаем файл для сериализации
            ObjectOutputStream Out = new ObjectOutputStream(serialize); // создаем объектный поток вывода
            Out.writeObject(LnExp); // сериализуем объект
            Out.close(); // закрываем поток
            serialize.close(); // закрываем файл
            System.out.println("Табулированная функция сериализована в файл"); // выводим сообщение

            // десериализуем из файла
            FileInputStream deserialize = new FileInputStream("serial.ser"); // открываем файл для десериализации
            ObjectInputStream In = new ObjectInputStream(deserialize); // создаем объектный поток ввода
            TabulatedFunction deserializedFunction = (TabulatedFunction) In.readObject(); // десериализуем объект
            In.close(); // закрываем поток
            deserialize.close(); // закрываем файл
            System.out.println("Функция десериализована из файла"); // выводим сообщение

            //значения исходной и десериализованной функции
            System.out.println("\nСравнение исходной и десериализованной функции:");
            for (double x = 0; x <= 10; x += 1) {
                double og = LnExp.getFunctionValue(x); // получаем значение исходной функции
                double deserialized = deserializedFunction.getFunctionValue(x); // получаем значение десериализованной функции
                boolean matches = Math.abs(og - deserialized) < 1e-10; // проверяем совпадение значений

                System.out.printf("%.1f\t\t%.6f\t%.6f\t\t%b\n", x, og, deserialized, matches); // выводим сравнение
            }

        } catch (Exception e) {
            System.out.println("Произошла ошибка: " + e.getMessage()); // выводим сообщение об ошибке
            e.printStackTrace(); // выводим стек вызовов
        }
    }
}