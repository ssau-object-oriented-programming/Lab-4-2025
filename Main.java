import functions.*;
import functions.basic.*;
import java.io.*;


public class Main {
    public static void main(String[] args) {

        //Машинный эпсилон
        double DEFAULT_EPSILON = 1e-9;

        //-------------------------------------------------------------------------------------------------------------
        Function sin = new Sin();
        Function cos = new Cos();

        for (double x = 0; x <= Math.PI; x += 0.1) {
            System.out.printf("x=%.1f  sin=%.3f  cos=%.3f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
        }
        System.out.println();

        //-------------------------------------------------------------------------------------------------------------
        TabulatedFunction tSin = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
        TabulatedFunction tCos = TabulatedFunctions.tabulate(cos, 0, Math.PI, 10);

        for (double x = 0; x <= Math.PI; x += 0.1) {
            System.out.printf("x=%.1f  sin=%.3f  cos=%.3f%n", x, tSin.getFunctionValue(x), tCos.getFunctionValue(x));
        }
        System.out.println();

        //-------------------------------------------------------------------------------------------------------------
        Function tSin2 = Functions.power(tSin, 2);
        Function tCos2 = Functions.power(tCos, 2);
        Function sum = Functions.sum(tSin2, tCos2);

        for (double x = 0; x <= Math.PI; x += 0.1) {
            System.out.printf("x=%.1f  value=%.3f%n", x, sum.getFunctionValue(x));
        }
        System.out.println();

        //-------------------------------------------------------------------------------------------------------------
        Function exp = new Exp();
        TabulatedFunction tExp = TabulatedFunctions.tabulate(exp, 0, 10, 11);

        try {
            Writer w = new FileWriter("exp");
            TabulatedFunctions.writeTabulatedFunction(tExp, w);
            w.close();
        } catch (java.io.IOException e) {}
        TabulatedFunction tExpRead = tExp;
        try {
            Reader r = new FileReader("exp");
            tExpRead = TabulatedFunctions.readTabulatedFunction(r);
            r.close();
        } catch (java.io.IOException e) {}

        for (double x = 0; x <= 10; x++) {
            System.out.printf("x=%.1f  orig=%.3f  read=%.3f%n", x, exp.getFunctionValue(x), tExpRead.getFunctionValue(x));
        }
        System.out.println();

        //-------------------------------------------------------------------------------------------------------------
        Function ln = new Log(Math.E);
        TabulatedFunction tLog = TabulatedFunctions.tabulate(ln, 0, 10, 11);

        try {
            OutputStream out = new FileOutputStream("log");
            TabulatedFunctions.outputTabulatedFunction(tLog, out);
            out.close();
        } catch (java.io.IOException e) {}
        TabulatedFunction tLogRead = tLog;
        try {
            InputStream in = new FileInputStream("log");
            tLogRead = TabulatedFunctions.inputTabulatedFunction(in);;
            in.close();
        } catch (java.io.IOException e) {}

        for (double x = 0; x <= 10; x++) {
            System.out.printf("x=%.1f  orig=%.3f  read=%.3f%n", x, ln.getFunctionValue(x), tLogRead.getFunctionValue(x));
        }
        System.out.println();

        //-------------------------------------------------------------------------------------------------------------
        Function composition = Functions.composition(exp, ln);
        TabulatedFunction tf = TabulatedFunctions.tabulate(composition, 0, 10, 11);

        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("externalizable    "));
            out.writeObject(tf);
            out.close();
        } catch (java.io.IOException e) {}
        TabulatedFunction readTf = tf;
        try {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream("externalizable"));
            readTf = (TabulatedFunction) in.readObject();
            in.close();
        } catch (java.io.IOException | ClassNotFoundException e) {}

        for (double x = 0; x <= 10; x++) {
            System.out.printf("x=%.1f  orig=%.3f  read=%.3f%n", x, tf.getFunctionValue(x), readTf.getFunctionValue(x));
        }
    }
}
