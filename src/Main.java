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

        // ЗАДАНИЕ 9. СЕРИАЛИЗАЦИЯ

        try {
            // Композиция ln(e^x)
            Function composition = Functions.composition(new Log(Math.E), new Exp());

            TabulatedFunction tabulated =
                    TabulatedFunctions.tabulate(composition, 0, 10, 11);

            // Serializable (ArrayTabulatedFunction)
            ObjectOutputStream oosSerializable =
                    new ObjectOutputStream(new FileOutputStream("serializable.bin"));
            oosSerializable.writeObject(tabulated);
            oosSerializable.close();

            ObjectInputStream oisSerializable =
                    new ObjectInputStream(new FileInputStream("serializable.bin"));
            TabulatedFunction restoredSerializable =
                    (TabulatedFunction) oisSerializable.readObject();
            oisSerializable.close();

            System.out.println("\n\nSerializable:");
            for (double x = 0; x <= 10; x += 1) {
                System.out.printf("x=%.0f | original=%.6f | restored=%.6f%n", x, tabulated.getFunctionValue(x), restoredSerializable.getFunctionValue(x));
            }

            System.out.println();

            // Externalizable (LinkedListTabulatedFunction)

            FunctionPoint[] points = new FunctionPoint[tabulated.getPointsCount()];
            for (int i = 0; i < tabulated.getPointsCount(); i++) {
                points[i] = tabulated.getPoint(i);
            }

            TabulatedFunction listTabulated =
                    new LinkedListTabulatedFunction(points);

            ObjectOutputStream oosExternalizable =
                    new ObjectOutputStream(new FileOutputStream("externalizable.bin"));
            oosExternalizable.writeObject(listTabulated);
            oosExternalizable.close();

            ObjectInputStream oisExternalizable =
                    new ObjectInputStream(new FileInputStream("externalizable.bin"));
            TabulatedFunction restoredExternalizable =
                    (TabulatedFunction) oisExternalizable.readObject();
            oisExternalizable.close();

            System.out.println("Externalizable:");
            for (double x = 0; x <= 10; x += 1) {
                System.out.printf(
                        "x=%.0f | original=%.6f | restored=%.6f%n", x, tabulated.getFunctionValue(x), restoredExternalizable.getFunctionValue(x));
            }


        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

    }
}
