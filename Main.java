import functions.*;
import functions.basic.*;

import java.io.*;

public class Main {
	public static void main(String[] args) {
		// Задание 8
		System.out.println("Задание 8:");

		// 1. Создание и вывод аналитических функций
		System.out.println("\n1. Аналитические функции Sin и Cos:");
		Function sin = new Sin();
		Function cos = new Cos();

		System.out.println("Sin от 0 до π:");
		printFunction(sin, 0, Math.PI, 0.1);
		System.out.println("Cos от 0 до π:");
		printFunction(cos, 0, Math.PI, 0.1);

		// 2. Табулированные аналоги
		System.out.println("\n2. Табулированные аналоги (10 точек):");
		TabulatedFunction tabSin = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
		TabulatedFunction tabCos = TabulatedFunctions.tabulate(cos, 0, Math.PI, 10);

		System.out.println("Табулированный Sin:");
		printTabulatedFunction(tabSin, 0, Math.PI, 0.1);
		System.out.println("Табулированный Cos:");
		printTabulatedFunction(tabCos, 0, Math.PI, 0.1);

		// 3. Сумма квадратов
		System.out.println("\n3. Сумма квадратов sin**2(x) + cos**2(x):");
		Function sumSquares = Functions.sum(
				Functions.power(tabSin, 2),
				Functions.power(tabCos, 2)
		);
		printFunction(sumSquares, 0, Math.PI, 0.1);

		// 4. Влияние количества точек на точность
		System.out.println("\n4. Точность при разном количестве точек:");
		for (int points : new int[]{5, 10, 20, 50}) {
			TabulatedFunction testSin = TabulatedFunctions.tabulate(sin, 0, Math.PI, points);
			TabulatedFunction testCos = TabulatedFunctions.tabulate(cos, 0, Math.PI, points);
			Function testSum = Functions.sum(
					Functions.power(testSin, 2),
					Functions.power(testCos, 2)
			);
			double error = Math.abs(1.0 - testSum.getFunctionValue(Math.PI/6));
			System.out.printf("   %2d точек: погрешность = %.6f%n", points, error);
		}

		// 5. Работа с файлами, текстовый формат
		System.out.println("\n5. Текстовые файлы - Экспонента:");
		try {
			Function exp = new Exp();
			TabulatedFunction tabExp = TabulatedFunctions.tabulate(exp, 0, 10, 11);

			// Запись
			try (FileWriter writer = new FileWriter("exp.txt")) {
				TabulatedFunctions.writeTabulatedFunction(tabExp, writer);
			}

			// Чтение
			TabulatedFunction readExp;
			try (FileReader reader = new FileReader("exp.txt")) {
				readExp = TabulatedFunctions.readTabulatedFunction(reader);
			}

			System.out.println("   Сравнение исходной и прочитанной:");
			compareFunctions(tabExp, readExp, 0, 10, 1);

		} catch (IOException e) {
			System.out.println("   Ошибка: " + e.getMessage());
		}

		// 6. Работа с файлами, бинарный формат
		System.out.println("\n6. Бинарные файлы - Логарифм:");
		try {
			Function log = new Log(Math.E);
			TabulatedFunction tabLog = TabulatedFunctions.tabulate(log, 0, 10, 11);

			// Запись
			try (FileOutputStream out = new FileOutputStream("log.dat")) {
				TabulatedFunctions.outputTabulatedFunction(tabLog, out);
			}

			// Чтение
			TabulatedFunction readLog;
			try (FileInputStream in = new FileInputStream("log.dat")) {
				readLog = TabulatedFunctions.inputTabulatedFunction(in);
			}

			System.out.println("   Сравнение исходной и прочитанной:");
			compareFunctions(tabLog, readLog, 0, 10, 1);

		} catch (IOException e) {
			System.out.println("   Ошибка: " + e.getMessage());
		}



		// Задание 9
		System.out.println("\nЗадание 9:");

		// 7. Создание функции для сериализации: ln(exp(x)) = x
		System.out.println("\n7. Функция ln(exp(x)) = x:");
		Function composition = Functions.composition(new Log(Math.E), new Exp());
		TabulatedFunction tabulatedComp = TabulatedFunctions.tabulate(composition, 0, 10, 11);
		printTabulatedFunction(tabulatedComp, 0, 10, 1);

		// 8. Serializable
		System.out.println("\n8. Serializable сериализация:");
		try {
			// Создаем функцию для Serializable
			FunctionPoint[] points = new FunctionPoint[tabulatedComp.getPointsCount()];
			for (int i = 0; i < points.length; i++) {
				points[i] = tabulatedComp.getPoint(i);
			}
			TabulatedFunction serializableFunc = new LinkedListTabulatedFunction(points);

			// Сериализация
			try (ObjectOutputStream oos = new ObjectOutputStream(
					new FileOutputStream("serializable.dat"))) {
				oos.writeObject(serializableFunc);
			}

			// Десериализация
			TabulatedFunction deserialized;
			try (ObjectInputStream ois = new ObjectInputStream(
					new FileInputStream("serializable.dat"))) {
				deserialized = (TabulatedFunction) ois.readObject();
			}

			System.out.println("   Сравнение после Serializable:");
			compareFunctions(tabulatedComp, deserialized, 0, 10, 1);

		} catch (IOException | ClassNotFoundException e) {
			System.out.println("   Ошибка: " + e.getMessage());
		}

		// 9. Externalizable
		System.out.println("\n9. Externalizable:");
		try {
			// Используем ArrayTabulatedFunction (он теперь Externalizable)
			FunctionPoint[] points = new FunctionPoint[tabulatedComp.getPointsCount()];
			for (int i = 0; i < points.length; i++) {
				points[i] = tabulatedComp.getPoint(i);
			}
			TabulatedFunction externalizableFunc = new ArrayTabulatedFunction(points);

			// Сериализация
			try (ObjectOutputStream oos = new ObjectOutputStream(
					new FileOutputStream("externalizable.dat"))) {
				oos.writeObject(externalizableFunc);
			}

			// Десериализация
			TabulatedFunction deserializedExt;
			try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("externalizable.dat"))) {
				deserializedExt = (TabulatedFunction) ois.readObject();
			}

			System.out.println("   Сравнение после Externalizable:");
			compareFunctions(tabulatedComp, deserializedExt, 0, 10, 1);

		} catch (IOException | ClassNotFoundException e) {
			System.out.println("   Ошибка: " + e.getMessage());
		}

		// 10. Анализ результатов
		System.out.println("\n10. АНАЛИЗ РЕЗУЛЬТАТОВ:");

		File textFile = new File("exp.txt");
		File binaryFile = new File("log.dat");
		File serializableFile = new File("serializable.dat");
		File externalizableFile = new File("externalizable.dat");

		System.out.println("   Размеры файлов:");
		System.out.printf("   - Текстовый (exp.txt): %6d байт%n", textFile.length());
		System.out.printf("   - Бинарный (log.dat): %7d байт%n", binaryFile.length());
		System.out.printf("   - Serializable: %12d байт%n", serializableFile.length());
		System.out.printf("   - Externalizable: %11d байт%n", externalizableFile.length());
	}

	// Вспомогательные методы
	private static void printFunction(Function function, double start, double end, double step) {
		for (double x = start; x <= end; x += step) {
			System.out.printf("   f(%.1f) = %8.4f%n", x, function.getFunctionValue(x));
		}
	}

	private static void printTabulatedFunction(TabulatedFunction function, double start, double end, double step) {
		for (double x = start; x <= end; x += step) {
			System.out.printf("   f(%.1f) = %8.4f%n", x, function.getFunctionValue(x));
		}
	}

	private static void compareFunctions(TabulatedFunction orig, TabulatedFunction restored, double start, double end, double step) {
		boolean allMatch = true;
		for (double x = start; x <= end; x += step) {
			double origVal = orig.getFunctionValue(x);
			double restVal = restored.getFunctionValue(x);
			double diff = Math.abs(origVal - restVal);
			if (diff > 1e-10) {
				allMatch = false;
			}
			System.out.printf("   x=%.1f: исходная=%.4f, восстановленная=%.4f, разница=%.6f%n", x, origVal, restVal, diff);
		}
		System.out.println("   " + (allMatch ? "Все значения совпадают" : "Есть расхождения"));
	}
}