// File: Main.java (вне пакета)
import functions.*;
import functions.basic.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("Задание 8 Проверка работы");

            // Sin и Cos на [0, π]
            Function sin = new Sin();
            Function cos = new Cos();

            double pi = Math.PI;
            System.out.println("Аналитические значения");
           
            for (double x = 0.0; Double.compare(x, pi) <= 0; x += 0.1) {
                System.out.printf("x=%.1f , sin=%.4f, cos=%.4f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
            }

            // Табулированные аналоги
            TabulatedFunction tabSin = TabulatedFunctions.tabulate(sin, 0.0, pi, 10);
            TabulatedFunction tabCos = TabulatedFunctions.tabulate(cos, 0.0, pi, 10);
            System.out.println("\nТабулированные значения (10 точек)");
            
            for (double x = 0.0; Double.compare(x, pi) <= 0; x += 0.1) {
                System.out.printf("x=%.1f , sin_tab=%.4f, cos_tab=%.4f%n",
                    x, tabSin.getFunctionValue(x), tabCos.getFunctionValue(x));
            }

            // Сумма квадратов: sin^2 + cos^2
            Function sin2 = Functions.power(tabSin, 2.0);
            Function cos2 = Functions.power(tabCos, 2.0);
            Function identityCheck = Functions.sum(sin2, cos2);
            System.out.println("\nПроверка sin^2 + cos^2");
            
            for (double x = 0.0; Double.compare(x, pi) <= 0; x += 0.1) {
                System.out.printf("x=%.1f , sum=%.6f%n", x, identityCheck.getFunctionValue(x));
            }

            // Запись экспоненты в текстовый файл
            TabulatedFunction expTab = TabulatedFunctions.tabulate(new Exp(), 0.0, 10.0, 11);
            
            try (FileWriter fw = new FileWriter("exp_text.txt")) {
                TabulatedFunctions.writeTabulatedFunction(expTab, fw);
            }
            
            try (FileReader fr = new FileReader("exp_text.txt")) {
                TabulatedFunction expLoaded = TabulatedFunctions.readTabulatedFunction(fr);
                System.out.println("\nЭкспонента, исходная vs загруженная (текст)");
                
                for (double x = 0.0; Double.compare(x, 10.0) <= 0; x += 1.0) {
                    double y1 = expTab.getFunctionValue(x);
                    double y2 = expLoaded.getFunctionValue(x);
                    System.out.printf("x=%.0f , orig=%.3f, loaded=%.3f, diff=%.2e%n", x, y1, y2, Math.abs(y1 - y2));
                }
            }

            // Натуральный логарифм в бинарный файл
            TabulatedFunction lnTab = TabulatedFunctions.tabulate(new Log(), 0.1, 10.0, 11); // избегаем x=0
            
            try (FileOutputStream fos = new FileOutputStream("ln_binary.dat")) {
                TabulatedFunctions.outputTabulatedFunction(lnTab, fos);
            }
            
            try (FileInputStream fis = new FileInputStream("ln_binary.dat")) {
                TabulatedFunction lnLoaded = TabulatedFunctions.inputTabulatedFunction(fis);
                System.out.println("\nЛогарифм: исходный vs загруженный (бинарный)");
                
                for (double x = 0.1; Double.compare(x, 10.0) <= 0; x += 1.0) {
                    double y1 = lnTab.getFunctionValue(x);
                    double y2 = lnLoaded.getFunctionValue(x);
                    System.out.printf("x=%.1f , orig=%.3f, loaded=%.3f, diff=%.2e%n", x, y1, y2, Math.abs(y1 - y2));
                }
            }

            // === ЗАДАНИЕ 9: Сериализация двумя способами ===
            Function exp = new Exp();
            Function ln = new Log(); // natural log
            Function comp = Functions.composition(ln, exp); // ln(exp(x)) = x
            TabulatedFunction original = TabulatedFunctions.tabulate(comp, 0.0, 10.0, 11);

            System.out.println("\nЗАДАНИЕ 9: Сериализация");
            System.out.println("Исходная функция f(x) = ln(exp(x)) = x");

            // 1. Serializable
            String serFile = "serializable.ser";
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile))) {
                oos.writeObject(original);
            }
            TabulatedFunction restoredSer;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile))) {
                restoredSer = (TabulatedFunction) ois.readObject();
            }
            System.out.println("После Serializable:");
            compareFunctions(original, restoredSer);

            // 2. Externalizable
            // Преобразуем в Externalizable-версию
            FunctionPoint[] pts = new FunctionPoint[original.getPointsCount()];
            for (int i = 0; i < pts.length; i++) {
                pts[i] = original.getPoint(i);
            }
            ArrayTabulatedFunctionExternalizable external = new ArrayTabulatedFunctionExternalizable(pts);

            String extFile = "externalizable.ser";
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(extFile))) {
                oos.writeObject(external);
            }
            ArrayTabulatedFunctionExternalizable restoredExt;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(extFile))) {
                restoredExt = (ArrayTabulatedFunctionExternalizable) ois.readObject();
            }
            System.out.println("После Externalizable:");
            compareFunctions(original, restoredExt);

            // Вывод размеров
            long sizeSer = new File(serFile).length();
            long sizeExt = new File(extFile).length();
            System.out.printf("\nРазмер Serializable: %d байт%n", sizeSer);
            System.out.printf("Размер Externalizable: %d байт%n", sizeExt);
            System.out.printf("Разница: %d байт (%.1f%% меньше)%n", 
                sizeSer - sizeExt, 100.0 * (sizeSer - sizeExt) / sizeSer);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void compareFunctions(TabulatedFunction f1, TabulatedFunction f2) {
        for (double x = 0.0; Double.compare(x, 10.0) <= 0; x += 1.0) {
            double y1 = f1.getFunctionValue(x);
            double y2 = f2.getFunctionValue(x);
            System.out.printf("x=%.0f → orig=%.3f, restored=%.3f%n", x, y1, y2);
        }
    }
}