import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        double step = 0.1;
        double pi = Math.PI;

        // --- 1. Создание Sin и Cos и вывод на отрезке [0, π] ---
        Function sin = new Sin();
        Function cos = new Cos();

        System.out.println("Sin и Cos:");
        for (double x = 0; x <= pi; x += step) {
            System.out.printf("x=%.2f sin=%.4f cos=%.4f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
        }

        // --- 2. Табулированные аналоги с 10 точками ---
        TabulatedFunction sinTab = TabulatedFunctions.tabulate(sin, 0, pi, 100);
        TabulatedFunction cosTab = TabulatedFunctions.tabulate(cos, 0, pi, 100);

        System.out.println("\nТабулированные Sin и Cos:");
        for (double x = 0; x <= pi; x += step) {
            System.out.printf("x=%.2f sinTab=%.4f cosTab=%.4f%n",
                    x, sinTab.getFunctionValue(x), cosTab.getFunctionValue(x));
        }

        // --- 3. Сумма квадратов табулированных функций ---
        Function sinSq = new Power(sinTab, 2);
        Function cosSq = new Power(cosTab, 2);
        Function sumSq = new Sum(sinSq, cosSq);

        System.out.println("\nСумма квадратов табулированных Sin и Cos:");
        for (double x = 0; x <= pi; x += step) {
            System.out.printf("x=%.2f sumSq=%.4f%n", x, sumSq.getFunctionValue(x));
        }

        // --- 4. Табулирование экспоненты, запись и чтение из текстового файла ---
        Function exp = new Exp();
        TabulatedFunction expTab = TabulatedFunctions.tabulate(exp, 0, 10, 11);

        // Запись в текстовый файл
        try (FileWriter writer = new FileWriter("exp.txt")) {
            TabulatedFunctions.writeTabulatedFunction(expTab, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Чтение из текстового файла и вывод значений
        try (FileReader reader = new FileReader("exp.txt")) {
            TabulatedFunction expFromFile = TabulatedFunctions.readTabulatedFunction(reader);
            System.out.println("\nExp из файла (text):");
            for (int i = 0; i <= 10; i++) {
                System.out.printf("x=%d exp=%.4f expFile=%.4f%n",
                        i, exp.getFunctionValue(i), expFromFile.getFunctionValue(i));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // --- 5. Табулирование натурального логарифма, запись и чтение из бинарного файла ---
        Function ln = new Log(Math.E); // натуральный логарифм
        TabulatedFunction lnTab = TabulatedFunctions.tabulate(ln, 0, 10, 11); // 11 точек на [0,10]

        // Запись в бинарный файл
        try (FileOutputStream out = new FileOutputStream("ln_binary.bin")) {
            TabulatedFunctions.outputTabulatedFunction(lnTab, out);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Чтение из бинарного файла и вывод значений
        try (FileInputStream in = new FileInputStream("ln_binary.bin")) {
            TabulatedFunction lnFromFile = TabulatedFunctions.inputTabulatedFunction(in);
            System.out.println("\nLn из файла (binary):");
            for (int i = 0; i <= 10; i++) { // шаг 1
                double x = i; // строго точки табуляции
                System.out.printf("x=%.1f ln=%.4f lnFile=%.4f%n",
                        x, ln.getFunctionValue(x), lnFromFile.getFunctionValue(x));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Переходим к Заданию 9 (Сериализация)

        System.out.println("\n--- Задание 9: Сериализация объектов ---");

        try {
            // Сериализация с использованием Serializable
            TabulatedFunction lnTabSerializable = TabulatedFunctions.tabulate(ln, 0, 10, 11);
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("lnSerializable.ser"))) {
                out.writeObject(lnTabSerializable);
            }

            // Десериализация с использованием Serializable
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("lnSerializable.ser"))) {
                TabulatedFunction lnDeserialized = (TabulatedFunction) in.readObject();
                System.out.println("\nLn из файла (Serializable):");
                for (int i = 0; i <= 10; i++) {
                    double x = i;
                    System.out.printf("x=%.1f ln=%.4f lnDeserialized=%.4f%n", x, ln.getFunctionValue(x), lnDeserialized.getFunctionValue(x));
                }
            }

            // Сериализация с использованием Externalizable
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("lnExternalizable.ser"))) {
                out.writeObject(lnTabSerializable);
            }

            // Десериализация с использованием Externalizable
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("lnExternalizable.ser"))) {
                TabulatedFunction lnDeserialized = (TabulatedFunction) in.readObject();
                System.out.println("\nLn из файла (Externalizable):");
                for (int i = 0; i <= 10; i++) {
                    double x = i;
                    System.out.printf("x=%.1f ln=%.4f lnDeserialized=%.4f%n", x, ln.getFunctionValue(x), lnDeserialized.getFunctionValue(x));
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
