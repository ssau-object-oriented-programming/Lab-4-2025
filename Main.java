package functions;

import functions.basic.*;
import functions.meta.*;

import java.io.*;

public class Main {
    public static void main(String[] args) {

        //параметры для тестов
        final double left = 0.0;
        final double right = Math.PI;
        final double step = 0.1;

        // 1) Sin и Cos — аналитические
        System.out.println("\n1) Analytic Sin and Cos on [0, π]");
        Function sin = new Sin();
        Function cos = new Cos();
        for (double x = left; x <= right + 1e-9; x += step) {
            System.out.printf("x=%.2f  sin=%.6f  cos=%.6f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
        }

        // 2) Табулирование Sin и Cos (10 точек) и сравнение
        System.out.println("\n2) Tabulate Sin and Cos (10 points) and compare");
        TabulatedFunction sinTab = null;
        TabulatedFunction cosTab = null;
        try {
            sinTab = TabulatedFunctions.tabulate(sin, left, right, 10); /////////////////////////
            cosTab = TabulatedFunctions.tabulate(cos, left, right, 10);
        } catch (IllegalArgumentException e) {
            System.err.println("Error tabulating: " + e.getMessage());
        }

        if (sinTab != null && cosTab != null) {
            for (double x = left; x <= right + 1e-9; x += step) {
                System.out.printf("x=%.2f  sin=%.6f  sinTab=%.6f  cos=%.6f  cosTab=%.6f%n",
                        x,
                        sin.getFunctionValue(x),
                        sinTab.getFunctionValue(x),
                        cos.getFunctionValue(x),
                        cosTab.getFunctionValue(x));
            }
        } else {
            System.err.println("Tabulated functions not created, skipping comparison.");
        }

        // 3) Создать функцию = сумма квадратов табулированных аналогов и вывести
        System.out.println("\n3) Sum of squares of tabulated sin and cos");
        if (sinTab != null && cosTab != null) {
            Function sinTabSq = Functions.power(sinTab, 2.0);
            Function cosTabSq = Functions.power(cosTab, 2.0);
            Function sumSquares = Functions.sum(sinTabSq, cosTabSq); // should approx 1.0
            for (double x = left; x <= right + 1e-9; x += step) {
                System.out.printf("x=%.2f  sumSquares=%.6f%n", x, sumSquares.getFunctionValue(x));
            }
            System.out.println("Попробуй изменить количество точек в tabulate(..., 10) -> (например 5 или 20) и наблюдай изменения.");
        } else {
            System.err.println("Skipping sum-of-squares because tabulated sin/cos missing.");
        }

        // 4) Табулирование exp на [0,10], запись в текст, чтение и сравнение
        System.out.println("\n4) Tabulate Exp, write/read text, compare");
        Function exp = new Exp();
        TabulatedFunction expTab = null;
        try {
            expTab = TabulatedFunctions.tabulate(exp, 0.0, 10.0, 11);
        } catch (IllegalArgumentException e) {
            System.err.println("Error tabulating exp: " + e.getMessage());
        }

        File expTextFile = new File("exp_text.txt");
        if (expTab != null) {
            try (Writer writer = new FileWriter(expTextFile)) {
                TabulatedFunctions.writeTabulatedFunction(expTab, writer);
                System.out.println("Wrote exp to text file: " + expTextFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("IOException while writing exp text: " + e.getMessage());
            }

            // read back
            TabulatedFunction expFromText = null;
            try (Reader reader = new FileReader(expTextFile)) {
                expFromText = TabulatedFunctions.readTabulatedFunction(reader);
                System.out.println("Read exp from text file.");
            } catch (IOException e) {
                System.err.println("IOException while reading exp text: " + e.getMessage());
            }

            if (expFromText != null) {
                System.out.println("Compare exp original vs read (x = 0..10 step 1):");
                for (int i = 0; i <= 10; i++) {
                    double x = i;
                    System.out.printf("x=%.0f  orig=%.6f  read=%.6f%n",
                            x, expTab.getFunctionValue(x), expFromText.getFunctionValue(x));
                }
            } else {
                System.err.println("expFromText == null (read failed).");
            }
        }

        // 5) Табулирование натурального log на [0.1,10], бинарный write/read и compare
        System.out.println("\n5) Tabulate Log, write/read binary, compare");
        Function log = new Log(Math.E); // natural log
        TabulatedFunction logTab = null;
        try {
            logTab = TabulatedFunctions.tabulate(log, 0.1, 10.0, 11);
        } catch (IllegalArgumentException e) {
            System.err.println("Error tabulating log: " + e.getMessage());
        }

        File logBinFile = new File("log_binary.bin");
        if (logTab != null) {
            try (OutputStream out = new FileOutputStream(logBinFile)) {
                TabulatedFunctions.outputTabulatedFunction(logTab, out);
                System.out.println("Wrote log to binary file: " + logBinFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("IOException while writing log binary: " + e.getMessage());
            }

            TabulatedFunction logFromBin = null;
            try (InputStream in = new FileInputStream(logBinFile)) {
                logFromBin = TabulatedFunctions.inputTabulatedFunction(in);
                System.out.println("Read log from binary file.");
            } catch (IOException e) {
                System.err.println("IOException while reading log binary: " + e.getMessage());
            }

            if (logFromBin != null) {
                System.out.println("Compare log original vs read (x on tabulated nodes):");
                for (int i = 0; i <= 10; i++) {
                    double x = 0.1 + i * (10.0 - 0.1) / 10.0;
                    System.out.printf("x=%.2f  orig=%.6f  read=%.6f%n",
                            x, logTab.getFunctionValue(x), logFromBin.getFunctionValue(x));
                }
            } else {
                System.err.println("logFromBin == null (read failed).");
            }
        }

        // 6) Проверки ArrayTabulatedFunction и LinkedListTabulatedFunction (доступ/исключения)
        System.out.println("\n6) Test ArrayTabulatedFunction and LinkedListTabulatedFunction");
        try {
            double[] vals = new double[] {0, 1, 4, 9, 16};
            ArrayTabulatedFunction arr = new ArrayTabulatedFunction(0.0, 4.0, vals); // left,right,y-values
            LinkedListTabulatedFunction lst = new LinkedListTabulatedFunction(0.0, 4.0, vals);

            System.out.println("Array points:");
            for (int i = 0; i < arr.getPointsCount(); i++) {
                FunctionPoint p = arr.getPoint(i);
                System.out.printf("arr[%d] = (%.2f, %.2f)%n", i, p.getX(), p.getY());
            }

            System.out.println("LinkedList points:");
            for (int i = 0; i < lst.getPointsCount(); i++) {
                FunctionPoint p = lst.getPoint(i);
                System.out.printf("lst[%d] = (%.2f, %.2f)%n", i, p.getX(), p.getY());
            }

            // Test invalid index access
            try {
                arr.getPoint(-1);
                System.err.println("ERROR: arr.getPoint(-1) did not throw!");
            } catch (FunctionPointIndexOutOfBoundsException ex) {
                System.out.println("Caught expected exception for arr.getPoint(-1): " + ex.getMessage());
            }

            try {
                lst.getPoint(lst.getPointsCount());
                System.err.println("ERROR: lst.getPoint(count) did not throw!");
            } catch (FunctionPointIndexOutOfBoundsException ex) {
                System.out.println("Caught expected exception for lst.getPoint(count): " + ex.getMessage());
            }

            // Test setPoint X-order violation
            try {
                arr.setPoint(1, new FunctionPoint(0.0, 100)); // x <= previous
                System.err.println("ERROR: arr.setPoint with bad X did not throw!");
            } catch (InappropriateFunctionPointException ex) {
                System.out.println("Caught expected InappropriateFunctionPointException on setPoint: " + ex.getMessage());
            }

            // Test addPoint duplicate X
            try {
                double existingX = arr.getPoint(2).getX();
                arr.addPoint(new FunctionPoint(existingX, 123));
                System.err.println("ERROR: arr.addPoint duplicate X did not throw!");
            } catch (InappropriateFunctionPointException ex) {
                System.out.println("Caught expected duplicate-X exception on addPoint: " + ex.getMessage());
            }

            // Test deletePoint when leaving < 2 points (should throw)
            try {
                TabulatedFunction small = new ArrayTabulatedFunction(0.0, 1.0, new double[]{0.0, 1.0});
                small.deletePoint(0);
                System.err.println("ERROR: deleting leaving <2 did not throw!");
            } catch (IllegalStateException ex) {
                System.out.println("Caught expected IllegalStateException on deletePoint: " + ex.getMessage());
            }

            // Test successful setPointY and setPointX (valid)
            arr.setPointY(2, 42.0);
            System.out.printf("After setPointY arr[2].y=%.2f%n", arr.getPointY(2));
            // setPointX: must preserve order — set a valid X between neighbors
            double newX = (arr.getPoint(1).getX() + arr.getPoint(3).getX()) / 2.0;
            try {
                arr.setPointX(2, newX);
                System.out.printf("After setPointX arr[2].x=%.2f%n", arr.getPointX(2));
            } catch (InappropriateFunctionPointException ex) {
                System.err.println("Unexpected exception on valid setPointX: " + ex.getMessage());
            }

            // Test addPoint valid insertion
            try {
                arr.addPoint(new FunctionPoint(2.5, 50.0));
                System.out.println("Added point (2.5,50) to array. New count = " + arr.getPointsCount());
            } catch (InappropriateFunctionPointException ex) {
                System.err.println("Unexpected exception on addPoint valid: " + ex.getMessage());
            }

            // Test deletePoint success
            try {
                int before = arr.getPointsCount();
                arr.deletePoint(2);
                System.out.println("Deleted point index 2. New count = " + arr.getPointsCount() + " (was " + before + ")");
            } catch (Exception ex) {
                System.err.println("Unexpected exception on deletePoint: " + ex.getMessage());
            }

        } catch (Exception e) {
            System.err.println("Unexpected error testing tabulated implementations: " + e.getMessage());
            e.printStackTrace();
        }

        // 7) Тест meta-функций: Sum, Mult, Power, Scale, Shift, Composition
        System.out.println("\n7) Test meta-functions (Sum, Mult, Power, Scale, Shift, Composition)");
        try {
            Function f1 = new Sin();
            Function f2 = new Cos();
            Function sum = new Sum(f1, f2);
            Function mult = new Mult(f1, f2);
            Function power = new Power(f1, 2.0);
            Function scale = new Scale(f1, 2.0, 3.0);   // f(2x)*3
            Function shift = new Shift(f1, Math.PI/2, -1.0); // f(x+π/2)-1
            Function comp = new Composition(new Exp(), new Sin()); // exp(sin(x))

            System.out.println("x    sin(x)+cos(x)    sin(x)*cos(x)    sin^2(x)    scaled    shifted    exp(sin(x))");
            for (double x = 0.0; x <= Math.PI; x += Math.PI / 8.0) {
                System.out.printf("%.2f  %.6f  %.6f  %.6f  %.6f  %.6f  %.6f%n",
                        x,
                        sum.getFunctionValue(x),
                        mult.getFunctionValue(x),
                        power.getFunctionValue(x),
                        scale.getFunctionValue(x),
                        shift.getFunctionValue(x),
                        comp.getFunctionValue(x));
            }
        } catch (Exception e) {
            System.err.println("Error testing meta functions: " + e.getMessage());
            e.printStackTrace();
        }

        // 8) Binary operations tests (sum/mult via Functions helpers)
        System.out.println("\n8) Test Functions helpers (sum, mult, power, scale, shift, composition) using tabulated inputs");
        try {
            // tabulate sin on [0,π] with 20 points (higher resolution)
            TabulatedFunction sinTab20 = TabulatedFunctions.tabulate(new Sin(), 0.0, Math.PI, 20);
            TabulatedFunction cosTab20 = TabulatedFunctions.tabulate(new Cos(), 0.0, Math.PI, 20);

            Function sumTabs = Functions.sum(sinTab20, cosTab20);
            Function multTabs = Functions.mult(sinTab20, cosTab20);

            for (double x = 0.0; x <= Math.PI; x += Math.PI / 8.0) {
                System.out.printf("x=%.2f  sumTabs=%.6f  multTabs=%.6f%n",
                        x, sumTabs.getFunctionValue(x), multTabs.getFunctionValue(x));
            }
        } catch (Exception e) {
            System.err.println("Error testing binary operations on tabulated inputs: " + e.getMessage());
            e.printStackTrace();
        }

        // 10) Сериализация / Десериализация: Serializable и Externalizable
        System.out.println("\n10) Serialization tests (Serializable & Externalizable)");
        try {
            // Создаём функцию ln(exp(x)) как композицию log(exp(x))
            Function outerLog = new Log(Math.E);
            Function innerExp = new Exp();
            Function lnOfExp = Functions.composition(outerLog, innerExp); // log(exp(x)) == x

            // Табулируем: по умолчанию TabulatedFunctions.tabulate возвращает ArrayTabulatedFunction
            TabulatedFunction arrayFunc = TabulatedFunctions.tabulate(lnOfExp, 0.0, 10.0, 11);

            // Построим эквивалентную linked-list реализацию из точек arrayFunc
            int cnt = arrayFunc.getPointsCount();
            FunctionPoint[] pts = new FunctionPoint[cnt];
            for (int i = 0; i < cnt; i++) pts[i] = arrayFunc.getPoint(i);
            LinkedListTabulatedFunction linkedFunc = new LinkedListTabulatedFunction(pts);

            // Сериализация ArrayTabulatedFunction (implements Serializable)
            File serFile = new File("serializable.ser");
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile))) {
                oos.writeObject(arrayFunc);
                System.out.println("Wrote ArrayTabulatedFunction to " + serFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("IOException while writing serializable.ser: " + e.getMessage());
            }

            // Десериализация ArrayTabulatedFunction
            TabulatedFunction arrayFromSer = null;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile))) {
                Object obj = ois.readObject();
                if (obj instanceof TabulatedFunction) arrayFromSer = (TabulatedFunction) obj;
                System.out.println("Read ArrayTabulatedFunction from " + serFile.getAbsolutePath());
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error reading serializable.ser: " + e.getMessage());
            }

            // Сравнение исходной и десериализованной (x = 0..10 step 1)
            if (arrayFromSer != null) {
                System.out.println("Compare original ArrayTabulatedFunction vs deserialized (x = 0..10 step 1):");
                for (int i = 0; i <= 10; i++) {
                    double x = i;
                    System.out.printf("x=%.0f  orig=%.6f  deser=%.6f%n",
                            x, arrayFunc.getFunctionValue(x), arrayFromSer.getFunctionValue(x));
                }
            } else {
                System.err.println("arrayFromSer == null (deserialization failed).");
            }

            //Сериализация LinkedListTabulatedFunction (implements Externalizable)
            File extFile = new File("externalizable.ser");
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(extFile))) {
                oos.writeObject(linkedFunc); // Externalizable.writeExternal будет вызван
                System.out.println("Wrote LinkedListTabulatedFunction to " + extFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("IOException while writing externalizable.ser: " + e.getMessage());
            }

            // Десериализация LinkedListTabulatedFunction
            TabulatedFunction linkedFromExt = null;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(extFile))) {
                Object obj = ois.readObject();
                if (obj instanceof TabulatedFunction) linkedFromExt = (TabulatedFunction) obj;
                System.out.println("Read LinkedListTabulatedFunction from " + extFile.getAbsolutePath());
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error reading externalizable.ser: " + e.getMessage());
            }

            // Сравнение исходной linkedFunc и десериализованной (x = 0..10 step 1)
            if (linkedFromExt != null) {
                System.out.println("Compare original LinkedListTabulatedFunction vs deserialized (x = 0..10 step 1):");
                for (int i = 0; i <= 10; i++) {
                    double x = i;
                    System.out.printf("x=%.0f  orig=%.6f  deser=%.6f%n",
                            x, linkedFunc.getFunctionValue(x), linkedFromExt.getFunctionValue(x));
                }
            } else {
                System.err.println("linkedFromExt == null (deserialization failed).");
            }

        } catch (Exception e) {
            System.err.println("Unexpected error during serialization tests: " + e.getMessage());
            e.printStackTrace();
        }

    }
}