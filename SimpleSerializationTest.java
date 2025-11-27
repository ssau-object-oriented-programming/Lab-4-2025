import functions.*;
import functions.basic.Exp;
import functions.basic.Log;
import functions.meta.Composition;
import java.io.*;
public class SimpleSerializationTest {
    public static void main(String[] args) {
        try {
            // 1. Создаем композицию ln(exp(x))
            Exp exp = new Exp();
            Log log = new Log(Math.E);
            Composition lnOfExp = new Composition(log, exp);
            // 2. Табулируем функцию
            TabulatedFunction function = TabulatedFunctions.tabulate(lnOfExp, 0, 10, 11);
            // 3. Выводим исходные значения
            System.out.println("ИСХОДНАЯ ФУНКЦИЯ (ln(exp(x))):");
            for (double x = 0; x <= 10; x += 1) {
                System.out.printf("x=%.1f, y=%.6f%n", x, function.getFunctionValue(x));
            }
            // 4. Сериализуем
            String filename = "function_composition.ser";
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
                oos.writeObject(function);
            }
            System.out.println("\nСериализовано в: " + filename);
            // 5. Десериализуем
            TabulatedFunction restored;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
                restored = (TabulatedFunction) ois.readObject();
            }
            System.out.println("Десериализовано из: " + filename);
            // 6. Сравниваем
            System.out.println("\nСРАВНЕНИЕ:");
            System.out.println("x\tИсходная\tВосстановленная");
            System.out.println("Область определения: " + restored.getLeftDomainBorder() + " " + restored.getRightDomainBorder());
            for (double x = 0; x <= 10; x += 1) {
                double original = function.getFunctionValue(x);
                double after = restored.getFunctionValue(x);
                System.out.printf("%.1f\t%.6f\t%.6f%n", x, original, after);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}