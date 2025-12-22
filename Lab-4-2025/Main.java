import functions.*;
import functions.basic.*;
import java.io.*;

public class Main {
	public static void main(String[] args) {
		Function sin = new Sin();
		Function cos = new Cos();

		double left = 0.0;
		double right = Math.PI;
		double step = 0.1;
		System.out.println("sin и cos на [0, pi]:");
		for (double x = left; x <= right + 1e-9; x += step) {
			System.out.printf("x=%.2f sin=%.6f cos=%.6f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
		}

		TabulatedFunction tsin = TabulatedFunctions.tabulate(sin, left, right, 10);
		TabulatedFunction tcos = TabulatedFunctions.tabulate(cos, left, right, 10);

		System.out.println("\nСравнение оригинала и табулированного (sin):");
		for (double x = left; x <= right + 1e-9; x += step) {
			System.out.printf("x=%.2f sin=%.6f tsin=%.6f%n", x, sin.getFunctionValue(x), tsin.getFunctionValue(x));
		}

		Function sumSquares = Functions.sum(Functions.power(tsin, 2.0), Functions.power(tcos, 2.0));
		System.out.println("\nСумма квадратов табулированных sin и cos:");
		for (double x = left; x <= right + 1e-9; x += step) {
			System.out.printf("x=%.2f value=%.6f%n", x, sumSquares.getFunctionValue(x));
		}

		Function exp = new Exp();
		TabulatedFunction texp = TabulatedFunctions.tabulate(exp, 0.0, 10.0, 11);
		File f1 = new File("exp_text.txt");
		File f2 = new File("exp_bin.dat");
		try (Writer w = new FileWriter(f1)) {
			TabulatedFunctions.writeTabulatedFunction(texp, w);
		} catch (IOException e) {
			System.out.println("Ошибка записи текста: " + e.getMessage());
		}
		try (OutputStream os = new FileOutputStream(f2)) {
			TabulatedFunctions.outputTabulatedFunction(texp, os);
		} catch (IOException e) {
			System.out.println("Ошибка записи бинарного файла: " + e.getMessage());
		}

		try (Reader r = new FileReader(f1)) {
			TabulatedFunction loaded = TabulatedFunctions.readTabulatedFunction(r);
			System.out.println("\nСравнение exp и загруженного из текста:");
			for (int i = 0; i <= 10; i++) {
				double x = i;
				System.out.printf("x=%.0f exp=%.6f loaded=%.6f%n", x, exp.getFunctionValue(x), loaded.getFunctionValue(x));
			}
		} catch (IOException e) {
			System.out.println("Ошибка чтения текста: " + e.getMessage());
		}

		try (InputStream is = new FileInputStream(f2)) {
			TabulatedFunction loadedBin = TabulatedFunctions.inputTabulatedFunction(is);
			System.out.println("\nСравнение exp и загруженного из бинарного файла:");
			for (int i = 0; i <= 10; i++) {
				double x = i;
				System.out.printf("x=%.0f exp=%.6f loaded=%.6f%n", x, exp.getFunctionValue(x), loadedBin.getFunctionValue(x));
			}
		} catch (IOException e) {
			System.out.println("Ошибка чтения бинарного файла: " + e.getMessage());
		}

		File serFile = new File("texp.ser");
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile))) {
			oos.writeObject(texp);
		} catch (IOException e) {
			System.out.println("Ошибка сериализации: " + e.getMessage());
		}
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile))) {
			Object o = ois.readObject();
			if (o instanceof TabulatedFunction) {
				TabulatedFunction deser = (TabulatedFunction) o;
				System.out.println("\nСравнение exp и десериализованного:");
				for (int i = 0; i <= 10; i++) {
					double x = i;
					System.out.printf("x=%.0f exp=%.6f deser=%.6f%n", x, exp.getFunctionValue(x), deser.getFunctionValue(x));
				}
			}
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Ошибка десериализации: " + e.getMessage());
		}
	}
}


