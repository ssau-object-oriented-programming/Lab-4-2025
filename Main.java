import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {

        TabulatedFunction f = new ArrayTabulatedFunction(0, 4, new double[]{0, 1, 4, 9, 16});
        //TabulatedFunction f = new LinkedListTabulatedFunction(0, 4, new double[]{0, 1, 4, 9, 16});

        System.out.println("Исходная табулированная функция:");
        for (int i = 0; i < f.getPointsCount(); i++) {
            System.out.println("(" + f.getPoint(i).getX() + ", " + f.getPoint(i).getY() + ")");
        }

        System.out.println("\nПроверка значений функции:");
        double[] testX = {-1, 0, 1.5, 2, 2.5, 3.7, 5};
        for (double x : testX) {
            System.out.println("f(" + x + ") = " + f.getFunctionValue(x));
        }

        System.out.println("\nПроверка методов добавления, изменения и удаления:");
        try {
            f.addPoint(new FunctionPoint(5, 25));

            FunctionPoint p = f.getPoint(1);
            f.setPointY(1, p.getY() + 10);

            f.deletePoint(0);

            System.out.println("Текущее состояние точек:");
            for (int i = 0; i < f.getPointsCount(); i++) {
                System.out.println("(" + f.getPoint(i).getX() + ", " + f.getPoint(i).getY() + ")");
            }

        } catch (Exception e) {
            System.out.println("Исключение: " + e);
        }

        System.out.println("\nПроверка исключений:");
        try { f.getPoint(-1); }
        catch (Exception e) { System.out.println("Ожидаемое: " + e); }

        try { f.addPoint(new FunctionPoint(2, 100)); }
        catch (Exception e) { System.out.println("Ожидаемое: " + e); }

        try {
            while (f.getPointsCount() > 2) f.deletePoint(0);
            f.deletePoint(0);
        } catch (Exception e) {
            System.out.println("Ожидаемое: " + e);
        }

        System.out.println("\nФинальное состояние точек:");
        for (int i = 0; i < f.getPointsCount(); i++) {
            System.out.println("(" + f.getPoint(i).getX() + ", " + f.getPoint(i).getY() + ")");
        }

        System.out.println("\nПроверка Sin и Cos");
        Function sin = new Sin();
        Function cos = new Cos();
        double step = 0.1;

        for (double x = 0; x <= Math.PI; x += step) {
            System.out.printf("x=%.2f sin=%.4f cos=%.4f%n", x,
                    sin.getFunctionValue(x), cos.getFunctionValue(x));
        }

        System.out.println("\nТабулированные Sin и Cos");
        TabulatedFunction sinTab = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
        TabulatedFunction cosTab = TabulatedFunctions.tabulate(cos, 0, Math.PI, 10);

        for (double x = 0; x <= Math.PI; x += step) {
            System.out.printf("x=%.2f sinTab=%.4f cosTab=%.4f%n",
                    x, sinTab.getFunctionValue(x), cosTab.getFunctionValue(x));
        }

        System.out.println("\nСумма квадратов табулированных функций");
        Function sinCosSquareSum = Functions.sum(
                Functions.power(sinTab, 2),
                Functions.power(cosTab, 2)
        );

        for (double x = 0; x <= Math.PI; x += step) {
            System.out.printf("x=%.2f sumSquares=%.4f%n",
                    x, sinCosSquareSum.getFunctionValue(x));
        }

        System.out.println("\nЭкспонента:");
        Function exp = new Exp();
        TabulatedFunction expTab = TabulatedFunctions.tabulate(exp, 0, 10, 11);
        String expFile = "exp.txt";

        try (Writer writer = new FileWriter(expFile)) {
            TabulatedFunctions.writeTabulatedFunction(expTab, writer);
        } catch (IOException e) { e.printStackTrace(); }

        TabulatedFunction expTabFromFile = null;
        try (Reader reader = new FileReader(expFile)) {
            expTabFromFile = TabulatedFunctions.readTabulatedFunction(reader);
        } catch (IOException e) { e.printStackTrace(); }

        System.out.println("x | exp(x) | expTab(x)");
        for (int x = 0; x <= 10; x++) {
            System.out.printf("%d | %.4f | %.4f%n", x,
                    exp.getFunctionValue(x), expTabFromFile.getFunctionValue(x));
        }

        System.out.println("\nЛогарифм:");
        Function log = new Log(Math.E);
        TabulatedFunction logTab = TabulatedFunctions.tabulate(log, 0.1, 10, 11);
        String logFile = "log.dat";

        try (OutputStream out = new FileOutputStream(logFile)) {
            TabulatedFunctions.outputTabulatedFunction(logTab, out);
        } catch (IOException e) { e.printStackTrace(); }

        TabulatedFunction logTabFromFile = null;
        try (InputStream in = new FileInputStream(logFile)) {
            logTabFromFile = TabulatedFunctions.inputTabulatedFunction(in);
        } catch (IOException e) { e.printStackTrace(); }

        System.out.println("x | ln(x) | logTab(x)");
        for (double x = 0.1; x <= 10; x += 1) {
            System.out.printf("%.1f | %.4f | %.4f%n", x,
                    log.getFunctionValue(x), logTabFromFile.getFunctionValue(x));
        }

        System.out.println("\nСериализация табулированной функции");

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("func.bin"))) {
            out.writeObject(f);
            System.out.println("Функция сериализована.");
        } catch (IOException e) { e.printStackTrace(); }

        TabulatedFunction f2 = null;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("func.bin"))) {
            f2 = (TabulatedFunction) in.readObject();
            System.out.println("Функция десериализована.");
        } catch (IOException | ClassNotFoundException e) { e.printStackTrace(); }

        System.out.println("\nПроверка десериализованной функции:");
        for (int x = 0; x <= 10; x++) {
            System.out.println("f2(" + x + ") = " + f2.getFunctionValue(x));
        }

        System.out.println("\nРабота программы завершена.");
    }
}
