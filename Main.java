import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("1. Sin и Cos на отрезке [0, pi] с шагом 0.1:");
            Function sinFunc = new Sin();
            Function cosFunc = new Cos();

            System.out.println("Sin(x):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("sin(%.1f) = %.6f\n", x, sinFunc.getFunctionValue(x));
            }

            System.out.println("\nCos(x):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("cos(%.1f) = %.6f\n", x, cosFunc.getFunctionValue(x));
            }

            // Табулированные аналоги sin и cos
            System.out.println("\n2. Табулированные аналоги Sin и Cos (10 точек):");
            TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sinFunc, 0, Math.PI, 10);
            TabulatedFunction tabulatedCos = TabulatedFunctions.tabulate(cosFunc, 0, Math.PI, 10);

            System.out.println("Сравнение точных и табулированных значений:");
            for (double x = 0; x <= Math.PI + 1e-10; x += 0.1) {
                double exactSin = sinFunc.getFunctionValue(x);
                double tabSin = tabulatedSin.getFunctionValue(x);
                double exactCos = cosFunc.getFunctionValue(x);
                double tabCos = tabulatedCos.getFunctionValue(x);

                double sinError = Math.abs(exactSin - tabSin);
                double cosError = Math.abs(exactCos - tabCos);

                System.out.printf("x=%.1f: sin=%.6f (tab=%.6f, err=%.6f) | cos=%.6f (tab=%.6f, err=%.6f)\n",
                        x, exactSin, tabSin, sinError, exactCos, tabCos, cosError);
            }

            System.out.println("\nТочки табулированного Sin:");
            for (int i = 0; i < tabulatedSin.getPointsCount(); i++) {
                System.out.printf("(%.4f, %.6f) ", tabulatedSin.getPointX(i), tabulatedSin.getPointY(i));
            }
            System.out.println();

            System.out.println("\nТочки табулированного Cos:");
            for (int i = 0; i < tabulatedCos.getPointsCount(); i++) {
                System.out.printf("(%.4f, %.6f) ", tabulatedCos.getPointX(i), tabulatedCos.getPointY(i));
            }
            System.out.println();

            System.out.println("\n3. Сумма квадратов табулированных Sin и Cos:");
            System.out.println("sin^2(x) + cos^2(x):");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                Function sin2 = Functions.power(tabulatedSin, 2);
                Function cos2 = Functions.power(tabulatedCos, 2);
                Function sum = Functions.sum(sin2, cos2);
                System.out.printf("x=%.1f: sin^2 + cos^2 = %.8f\n", x, sum.getFunctionValue(x));
            }

            System.out.println("\nИсследование влияния количества точек на точность:");
            for (int points : new int[]{10, 20, 30}) {
                TabulatedFunction Tabsin = TabulatedFunctions.tabulate(sinFunc, 0, Math.PI, points);
                TabulatedFunction Tabcos = TabulatedFunctions.tabulate(cosFunc, 0, Math.PI, points);

                double maxError = 0;
                for (double x = 0; x <= Math.PI; x += 0.1) {
                    Function exact = Functions.sum(Functions.power(Tabsin, 2), Functions.power(Tabcos, 2));
                    maxError = Math.max(maxError, Math.abs(exact.getFunctionValue(x) - 1.0));
                }
                System.out.printf("Точек: %d, максимальное отклонение от 1: %.8f\n", points, maxError);
            }

            System.out.println("\n4. Экспонента и текстовый файл:");
            Function expFunc = new Exp();
            TabulatedFunction tabulatedExp = TabulatedFunctions.tabulate(expFunc, 0, 10, 11);

            // Запись в текстовый файл
            FileWriter textWriter = new FileWriter("exp_function.txt");
            TabulatedFunctions.writeTabulatedFunction(tabulatedExp, textWriter);
            textWriter.close();

            // Чтение из текстового файла
            FileReader textReader = new FileReader("exp_function.txt");
            TabulatedFunction readExp = TabulatedFunctions.readTabulatedFunction(textReader);
            textReader.close();

            System.out.println("Сравнение исходной и прочитанной экспоненты:");
            for (int i = 0; i < tabulatedExp.getPointsCount(); i++) {
                double x = tabulatedExp.getPointX(i);
                double original = tabulatedExp.getPointY(i);
                double fromFile = readExp.getPointY(i);
                System.out.printf("x=%.1f: исходная=%.6f, из файла=%.6f, совпадают=%b\n",
                        x, original, fromFile, Math.abs(original - fromFile) < 1e-10);
            }

            System.out.println("\n5. Логарифм и текстовый файл:");
            Function logFunc = new Log(Math.E);
            TabulatedFunction tabulatedLog = TabulatedFunctions.tabulate(logFunc, 0.1, 10, 11);

            // Запись в бинарный файл
            FileOutputStream out = new FileOutputStream("log_function.txt");
            TabulatedFunctions.outputTabulatedFunction(tabulatedLog, out);
            out.close();

            // Чтение из бинарного файла
            FileInputStream in = new FileInputStream("log_function.txt");
            TabulatedFunction readLog = TabulatedFunctions.inputTabulatedFunction(in);
            in.close();

            System.out.println("Сравнение исходного и прочитанного логарифма:");
            for (int i = 0; i < tabulatedLog.getPointsCount(); i++) {
                double x = tabulatedLog.getPointX(i);
                double original = tabulatedLog.getPointY(i);
                double fromFile = readLog.getPointY(i);
                System.out.printf("x=%.1f: исходный=%.6f, из файла=%.6f, совпадают=%b\n",
                        x, original, fromFile, Math.abs(original - fromFile) < 1e-10);
            }

            System.out.println("\n6. Сериализация:");

            Function composition = Functions.composition(new Log(Math.E), new Exp());

            System.out.println("\nПроверка композиции ln(exp(x)):");
            for (double x = 0; x <= 2; x += 0.5) {
                System.out.printf("ln(exp(%.1f)) = %.6f\n", x, composition.getFunctionValue(x));
            }

            System.out.println("\n6.1. Сериализация LinkedListTabulatedFunction (Serializable):");
            LinkedListTabulatedFunction linkedListFunction = new LinkedListTabulatedFunction(0, 10, 11);
            for (int i = 0; i < linkedListFunction.getPointsCount(); i++) {
                double x = linkedListFunction.getPointX(i);
                linkedListFunction.setPointY(i, composition.getFunctionValue(x));
            }

            System.out.println("Исходная функция LinkedList ln(exp(x)) = x:");
            for (double x = 0; x <= 10; x += 1) {
                System.out.printf("x=%.1f: %.6f\n", x, linkedListFunction.getFunctionValue(x));
            }

            // Сериализация Serializable
            try (FileOutputStream fos = new FileOutputStream("serializable.ser");
                 ObjectOutputStream oos = new ObjectOutputStream(fos)) {
                oos.writeObject(linkedListFunction); // Автоматически вызовет writeObject
                System.out.println("LinkedListTabulatedFunction сериализована в serializable.ser");
            }

            // Десериализация Serializable
            LinkedListTabulatedFunction deserializedLinkedList;
            try (FileInputStream fis = new FileInputStream("serializable.ser");
                 ObjectInputStream ois = new ObjectInputStream(fis)) {
                deserializedLinkedList = (LinkedListTabulatedFunction) ois.readObject(); // Автоматически вызовет readObject
                System.out.println("Функция десериализована из serializable.ser");
            }

            System.out.println("Сравнение после Serializable:");
            for (double x = 0; x <= 10; x += 1) {
                double original = linkedListFunction.getFunctionValue(x);
                double deserialized = deserializedLinkedList.getFunctionValue(x);
                boolean matches = Math.abs(original - deserialized) < 1e-10;
                System.out.printf("x=%.1f: исходная=%.6f, восстановленная=%.6f, совпадают=%b\n",
                        x, original, deserialized, matches);
            }

            System.out.println("\n6.2. Сериализация ArrayTabulatedFunction (Externalizable):");

            // Создаем ArrayTabulatedFunction для Externalizable
            ArrayTabulatedFunction arrayFunction = new ArrayTabulatedFunction(0, 10, 11);
            for (int i = 0; i < arrayFunction.getPointsCount(); i++) {
                double x = arrayFunction.getPointX(i);
                arrayFunction.setPointY(i, composition.getFunctionValue(x));
            }

            System.out.println("Исходная функция Array ln(exp(x)) = x:");
            for (double x = 0; x <= 10; x += 1) {
                System.out.printf("x=%.1f: %.6f\n", x, arrayFunction.getFunctionValue(x));
            }

            // Сериализация Externalizable
            try (FileOutputStream fos = new FileOutputStream("externalizable.ser");
                 ObjectOutputStream oos = new ObjectOutputStream(fos)) {
                // Метод writeObject автоматически вызовет writeExternal
                oos.writeObject(arrayFunction);
                System.out.println("ArrayTabulatedFunction сериализована в externalizable.ser");
            }

            // Десериализация Externalizable
            ArrayTabulatedFunction deserializedExternalizable;
            try (FileInputStream fis = new FileInputStream("externalizable.ser");
                 ObjectInputStream ois = new ObjectInputStream(fis)) {
                // Метод readObject автоматически вызовет readExternal
                deserializedExternalizable = (ArrayTabulatedFunction) ois.readObject();
                System.out.println("Функция десериализована из externalizable.ser");
            }

            System.out.println("Сравнение после Externalizable:");
            for (double x = 0; x <= 10; x += 1) {
                double original = arrayFunction.getFunctionValue(x);
                double deserialized = deserializedExternalizable.getFunctionValue(x);

                // Особый случай для сравнения значений
                boolean matches;
                if (Double.isNaN(original) && Double.isNaN(deserialized)) {
                    matches = true;
                } else {
                    matches = Math.abs(original - deserialized) < 1e-10;
                }

                System.out.printf("x=%.1f: исходная=%.6f, восстановленная=%.6f, совпадают=%b\n",
                        x, original, deserialized, matches);
            }

            System.out.println("\n7. Анализ размеров файлов:");
            File serializableFile = new File("serializable.ser");
            File externalizableFile = new File("externalizable.ser");

            System.out.println("Размер файла Serializable (LinkedList): " + serializableFile.length() + " байт");
            System.out.println("Размер файла Externalizable (Array): " + externalizableFile.length() + " байт");

            System.out.println("\n8. Дополнительные тесты исключений:");

            try {
                System.out.println("\n8.1. Попытка создания функции с некорректными границами:");
                new ArrayTabulatedFunction(10, 5, 5);
            } catch (IllegalArgumentException e) {
                System.out.println("Поймано исключение: " + e.getMessage());
            }

            try {
                System.out.println("\n8.2. Попытка установки некорректной точки:");
                arrayFunction.setPointX(2, 10); // Нарушит порядок точек
            } catch (InappropriateFunctionPointException e) {
                System.out.println("Поймано исключение: " + e.getMessage());
            }

            try {
                System.out.println("\n8.3. Попытка добавить точку с существующим X:");
                arrayFunction.addPoint(new FunctionPoint(5.0, 100));
            } catch (InappropriateFunctionPointException e) {
                System.out.println("Поймано исключение: " + e.getMessage());
            }

            System.out.println("\n=== Тест завершен успешно ===");

        } catch (Exception e) {
            System.out.println("Произошла ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}