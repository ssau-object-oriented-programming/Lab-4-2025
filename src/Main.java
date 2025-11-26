import functions.*;
import functions.basic.*;

import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Function sin = new Sin();
        Function cos = new Cos();

        System.out.println("Sin и Cos (аналитические)");
        for (double x = 0.0; x <= Math.PI + 1e-9; x += 0.1) {
            System.out.printf("x=%.2f, sin=%.6f, cos=%.6f%n",
                    x, sin.getFunctionValue(x), cos.getFunctionValue(x));
        }

        TabulatedFunction tabSin =
                TabulatedFunctions.tabulate(sin, 0.0, Math.PI, 10);
        TabulatedFunction tabCos =
                TabulatedFunctions.tabulate(cos, 0.0, Math.PI, 10);

        System.out.println("Sin и Cos (табулированные)");
        for (double x = 0.0; x <= Math.PI + 1e-9; x += 0.1) {
            System.out.printf("x=%.2f, tabSin=%.6f, tabCos=%.6f%n",
                    x, tabSin.getFunctionValue(x), tabCos.getFunctionValue(x));
        }

        Function sin2 = Functions.power(tabSin, 2.0);
        Function cos2 = Functions.power(tabCos, 2.0);
        Function sumSquares = Functions.sum(sin2, cos2);

        System.out.println("sin^2(x) + cos^2(x) (табулированные)");
        for (double x = 0.0; x <= Math.PI + 1e-9; x += 0.1) {
            System.out.printf("x=%.2f, value=%.6f%n",
                    x, sumSquares.getFunctionValue(x));
        }

        Function exp = new Exp();
        TabulatedFunction tabExp =
                TabulatedFunctions.tabulate(exp, 0.0, 10.0, 11);

        try (Writer writer = new FileWriter("exp.txt")) {
            TabulatedFunctions.writeTabulatedFunction(tabExp, writer);
        }

        TabulatedFunction tabExpFromFile;
        try (Reader reader = new FileReader("exp.txt")) {
            tabExpFromFile = TabulatedFunctions.readTabulatedFunction(reader);
        }

        System.out.println("Exp: исходная и считанная из текста");
        for (double x = 0.0; x <= 10.0 + 1e-9; x += 1.0) {
            double y1 = tabExp.getFunctionValue(x);
            double y2 = tabExpFromFile.getFunctionValue(x);
            System.out.printf("x=%.1f, orig=%.6f, read=%.6f%n", x, y1, y2);
        }

        Function ln = new Log(Math.E);
        TabulatedFunction tabLn =
                TabulatedFunctions.tabulate(ln, 0.0, 10.0, 11);

        try (OutputStream out = new FileOutputStream("ln.bin")) {
            TabulatedFunctions.outputTabulatedFunction(tabLn, out);
        }

        TabulatedFunction tabLnFromFile;
        try (InputStream in = new FileInputStream("ln.bin")) {
            tabLnFromFile = TabulatedFunctions.inputTabulatedFunction(in);
        }

        System.out.println("Ln: исходная и считанная из бинарного файла");
        for (double x = 0.0; x <= 10.0 + 1e-9; x += 1.0) {
            double y1 = tabLn.getFunctionValue(x);
            double y2 = tabLnFromFile.getFunctionValue(x);
            System.out.printf("x=%.1f, orig=%.6f, read=%.6f%n", x, y1, y2);
        }

        Function lnOfExp = Functions.composition(ln, exp);
        TabulatedFunction tabLnOfExp =
                TabulatedFunctions.tabulate(lnOfExp, 0.0, 10.0, 11);

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream("lnOfExp_serializable.bin"))) {
            oos.writeObject(tabLnOfExp);
        }

        TabulatedFunction tabLnOfExpSerializable;
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream("lnOfExp_serializable.bin"))) {
            tabLnOfExpSerializable = (TabulatedFunction) ois.readObject();
        }

        System.out.println("ln(exp(x)) Serializable");
        for (double x = 0.0; x <= 10.0 + 1e-9; x += 1.0) {
            double y1 = tabLnOfExp.getFunctionValue(x);
            double y2 = tabLnOfExpSerializable.getFunctionValue(x);
            System.out.printf("x=%.1f, orig=%.6f, ser=%.6f%n", x, y1, y2);
        }

        FunctionPoint[] pts = new FunctionPoint[tabLnOfExp.getPointsCount()];
        for (int i = 0; i < pts.length; i++) {
            pts[i] = tabLnOfExp.getPoint(i);
        }
        TabulatedFunction tabLnOfExpList = new LinkedListTabulatedFunction(pts);

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream("lnOfExp_externalizable.bin"))) {
            oos.writeObject(tabLnOfExpList);
        }

        TabulatedFunction tabLnOfExpExternalizable;
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream("lnOfExp_externalizable.bin"))) {
            tabLnOfExpExternalizable = (TabulatedFunction) ois.readObject();
        }

        System.out.println("ln(exp(x)) Externalizable");
        for (double x = 0.0; x <= 10.0 + 1e-9; x += 1.0) {
            double y1 = tabLnOfExp.getFunctionValue(x);
            double y2 = tabLnOfExpExternalizable.getFunctionValue(x);
            System.out.printf("x=%.1f, orig=%.6f, ext=%.6f%n", x, y1, y2);
        }
    }
}
