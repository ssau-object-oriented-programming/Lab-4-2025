package main;

import functions.*;
import functions.basic.*;
import functions.meta.*;

import java.io.*;
import java.lang.Math;

public class Main {

    public static void main(String[] args) {

        try {
            System.out.println("=== Лабораторная работа №4 ===\n");

            // ==================================================
            // 1. Аналитические sin и cos от 0 до PI с шагом 0.1
            // ==================================================
            System.out.println("1. Аналитические sin(x) и cos(x):");
            Function sin = new Sin();
            Function cos = new Cos();

            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("x=%.2f  sin=%.8f  cos=%.8f%n",
                        x, sin.getFunctionValue(x), cos.getFunctionValue(x));
            }

            // ==================================================
            // 2. Табулированные sin и cos
            // ==================================================
            System.out.println("\n2. Табулированные sin(x) и cos(x):");

            TabulatedFunction sinTab =
                    TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
            TabulatedFunction cosTab =
                    TabulatedFunctions.tabulate(cos, 0, Math.PI, 10);

            System.out.println("Sin:");
            printTabulatedFunction(sinTab);
            System.out.println("Cos:");
            printTabulatedFunction(cosTab);

            // ==================================================
            // 3. Сумма квадратов sin^2 + cos^2
            // ==================================================
            System.out.println("\n3. Сумма квадратов sin^2 + cos^2:");

            Function sin2 = Functions.power(sinTab, 2);
            Function cos2 = Functions.power(cosTab, 2);
            Function sumSquares = Functions.sum(sin2, cos2);

            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("x=%.2f  sin^2+cos^2=%.8f%n",
                        x, sumSquares.getFunctionValue(x));
            }

            // ==================================================
            // 4. Экспонента + текстовый формат (Writer / Reader)
            // ==================================================
            System.out.println("\n4. Экспонента + текстовый формат:");

            TabulatedFunction expTab =
                    TabulatedFunctions.tabulate(new Exp(), 0, 10, 11);

            try (Writer writer = new FileWriter("exp.txt")) {
                TabulatedFunctions.writeTabulatedFunction(expTab, writer);
            }

            TabulatedFunction expFromFile;
            try (Reader reader = new FileReader("exp.txt")) {
                expFromFile = TabulatedFunctions.readTabulatedFunction(reader);
            }

            for (double x = 0; x <= 10; x += 1) {
                System.out.printf("x=%.0f  exp=%.6f  read=%.6f%n",
                        x,
                        expTab.getFunctionValue(x),
                        expFromFile.getFunctionValue(x));
            }

            // ==================================================
            // 5. Логарифм + бинарный формат (Stream)
            // ==================================================
            System.out.println("\n5. Логарифм + бинарный формат:");

            TabulatedFunction logTab =
                    TabulatedFunctions.tabulate(new Log(Math.E), 1, 10, 10);

            try (OutputStream os = new FileOutputStream("log.bin")) {
                TabulatedFunctions.outputTabulatedFunction(logTab, os);
            }

            TabulatedFunction logFromFile;
            try (InputStream is = new FileInputStream("log.bin")) {
                logFromFile = TabulatedFunctions.inputTabulatedFunction(is);
            }

            for (double x = 1; x <= 10; x += 1) {
                System.out.printf("x=%.0f  log=%.6f  read=%.6f%n",
                        x,
                        logTab.getFunctionValue(x),
                        logFromFile.getFunctionValue(x));
            }

            // ==================================================
            // 6. Сериализация Array и LinkedList функций
            // ==================================================
            System.out.println("\n6. Сериализация табулированных функций:");

            TabulatedFunction arrayFunc =
                    new ArrayTabulatedFunction(0, Math.PI, 10);
            TabulatedFunction listFunc =
                    new LinkedListTabulatedFunction(0, Math.PI, 10);

            for (int i = 0; i < arrayFunc.getPointsCount(); i++) {
                double x = arrayFunc.getPointX(i);
                arrayFunc.setPointY(i, sumSquares.getFunctionValue(x));
                listFunc.setPointY(i, sumSquares.getFunctionValue(x));
            }

            try (ObjectOutputStream oos =
                         new ObjectOutputStream(new FileOutputStream("array.ser"))) {
                oos.writeObject(arrayFunc);
            }

            try (ObjectOutputStream oos =
                         new ObjectOutputStream(new FileOutputStream("list.ser"))) {
                oos.writeObject(listFunc);
            }

            TabulatedFunction arrayRestored;
            TabulatedFunction listRestored;

            try (ObjectInputStream ois =
                         new ObjectInputStream(new FileInputStream("array.ser"))) {
                arrayRestored = (TabulatedFunction) ois.readObject();
            }

            try (ObjectInputStream ois =
                         new ObjectInputStream(new FileInputStream("list.ser"))) {
                listRestored = (TabulatedFunction) ois.readObject();
            }

            System.out.println("Проверка сериализации:");
            for (int i = 0; i < arrayFunc.getPointsCount(); i++) {
                System.out.printf(
                        "x=%.4f  array=%.8f  restored=%.8f  list=%.8f%n",
                        arrayFunc.getPointX(i),
                        arrayFunc.getPointY(i),
                        arrayRestored.getPointY(i),
                        listRestored.getPointY(i)
                );
            }

            System.out.println("\n=== Программа завершена успешно ===");

        } catch (Exception e) {
            System.out.println("Ошибка при выполнении программы:");
            e.printStackTrace();
        }
    }

    private static void printTabulatedFunction(TabulatedFunction f) {
        for (int i = 0; i < f.getPointsCount(); i++) {
            System.out.printf("Точка %d: x=%.4f, y=%.8f%n",
                    i, f.getPointX(i), f.getPointY(i));
        }
    }
}
