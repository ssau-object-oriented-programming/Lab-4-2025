import functions.*;
import functions.basic.*;
import java.io.*;

public class Main {
    public static void main(String[] arg) throws InappropriateFunctionPointException, IOException {
        try {

            //sin, cos от 0 до pi с шагом 0,1
            System.out.println("Проверка Sin и Cos:");
            Sin testSin = new Sin();//синус
            Cos testCos = new Cos();//косинус

            System.out.println("Sin: ");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("Sin(%.2f) = %.4f \n", x, testSin.getFunctionValue(x)); //значение синуса
            }

            System.out.println("\nCos: ");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("Cos(%.2f) = %.4f \n", x, testCos.getFunctionValue(x)); //значение косинуса
            }

            //табулированные аналоги синуса и косинуса
            System.out.println("\nТабулированные аналоги Sin и Cos с 10 точками:");
            TabulatedFunction tabulateSin = TabulatedFunctions.tabulate(testSin, 0, Math.PI, 10);//создаем табулированнсй синус
            TabulatedFunction tabulateCos = TabulatedFunctions.tabulate(testCos, 0, Math.PI, 10);//создаем табулированнный косинус

            System.out.println("\nСравнение Sin и Cos c табулированными значениями:");
            for (double x = 0; x < Math.PI; x += 0.1) {
                double tabSin = tabulateSin.getFunctionValue(x);//табулированное значение синуса
                double origSin = testSin.getFunctionValue(x);//исходное значение синуса
                System.out.printf("x = %.2f: исходный Sin = %.4f, таб Sin %.4f\n", x, origSin, tabSin);
            }
            System.out.println(" ");
            for (double x = 0; x < Math.PI; x += 0.1) {
                double tabCos = tabulateCos.getFunctionValue(x);//табулированное значение косинуса
                double origCos = testCos.getFunctionValue(x);//исходное значение косинуса
                System.out.printf("x = %.2f: исходный Cos = %.4f, таб Cos %.4f\n", x, origCos, tabCos);
            }

            //сумма
            System.out.println("\nCумма табулированных Sin и Cos:");
            System.out.println("sin^2(x) + cos^2(x):");//сумма должна быть приближена к 1
            Function sin2 = Functions.power(tabulateSin, 2);
            Function cos2 = Functions.power(tabulateCos, 2);
            Function squaresSum = Functions.sum(sin2, cos2);
            for (double x = 0; x <= Math.PI; x += 0.1) {
                System.out.printf("x=%.2f: sin^2 + cos^2 = %.4f\n", x, squaresSum.getFunctionValue(x));
            }

            //изменение функции при изменении количества точек
            System.out.println("\nИзменение функции при изменении количества точек:");
            int[] newPointsCount = {15, 30, 45};
            for (int i : newPointsCount) {
                TabulatedFunction newTabSin = TabulatedFunctions.tabulate(testSin, 0, Math.PI, i);//табулированный син с разным кол-вом точек
                TabulatedFunction newTabCos = TabulatedFunctions.tabulate(testCos, 0, Math.PI, i);//табулированный кос с разным кол-вом точек
                Function sum = Functions.sum(Functions.power(newTabSin, 2), Functions.power(newTabCos, 2));

                double maxError = 0; //погрешность
                for (double x = 0; x <= Math.PI; x += 0.1)
                    maxError = Math.max(maxError, Math.abs(sum.getFunctionValue(x) - 1.0));
                System.out.printf("Точек: %d, погрешность: %.8f\n", i, maxError);

            }

            //экспонента и текстовый файл
            System.out.println("\nЭкспонента и работа с файлом:");
            TabulatedFunction expFunc = TabulatedFunctions.tabulate(new Exp(), 0, 10, 11); //табулированная экпонента

            //запись в текстовый файл
            FileWriter writer = new FileWriter("exp file.txt");//файловый писатель
            TabulatedFunctions.writeTabulatedFunction(expFunc, writer);//записываем функцию в файл
            writer.close();

            //чтение из тектового файла
            FileReader reader = new FileReader("exp file.txt");//файловый читатель
            TabulatedFunction newExpFunc = TabulatedFunctions.readTabulatedFunction(reader);//читаем функцию из файла
            reader.close();

            System.out.println("Сравнение значений исходной и считанной экспоненты:");
            for (int i = 0; i < 10; i++) {
                double origY = expFunc.getPointY(i);
                double readY = newExpFunc.getPointY(i);
                System.out.printf("Исходный y = %.2f, прочитанный y = %.2f \n", origY, readY);//сравнение
            }

            //логарифм и файл
            System.out.println("\nЛогарифм и работа с текстовым файлом:");
            TabulatedFunction logFunc = TabulatedFunctions.tabulate(new Log(Math.E), 0.1, 10, 11);//табулированный логарифм

            //запись в текстовый файл
            FileOutputStream out = new FileOutputStream("log file.txt");//выходной поток
            TabulatedFunctions.outputTabulatedFunction(logFunc, out);//записываем функцию в бинарном формате
            out.close();

            FileInputStream in = new FileInputStream("log file.txt");//входной поток
            TabulatedFunction newLogFunc = TabulatedFunctions.inputTabulatedFunction(in);//читаем функцию
            in.close();

            System.out.println("Сравнение исходного логарифма и прочитанного");
            for (int i = 0; i < 10; i++) {
                double origY = logFunc.getPointY(i);
                double readY = newLogFunc.getPointY(i);
                System.out.printf("Исходный y = %.2f, прочитанный y = %.2f \n", origY, readY);
            }


            System.out.println("\n\nСериализация:");

            Function lnExp = Functions.composition(new Exp(), new Log(Math.E));
            TabulatedFunction lnExpFunc = TabulatedFunctions.tabulate(lnExp, 0, 10, 11);//создаем табулированную функцию ln(exp(x))

            FileOutputStream serializable = new FileOutputStream("lnExpFunc.ser");//файл для сериализации
            ObjectOutputStream outS = new ObjectOutputStream(serializable);//объектный поток вывода
            outS.writeObject(lnExpFunc);//сереализуем
            outS.close();
            serializable.close();

            //десереализация
            FileInputStream deserializable = new FileInputStream("lnExpFunc.ser");//файл для десериализации
            ObjectInputStream inD = new ObjectInputStream(deserializable); //объетный поток ввода
            TabulatedFunction deserializebleFunc = (TabulatedFunction) inD.readObject();//десериализуем
            inD.close();
            deserializable.close();

            System.out.println("Сравнение исходной и полученной функции:");
            for (int i = 0; i <= 10; i++) {
                double origY = lnExpFunc.getFunctionValue(i);
                double desY = deserializebleFunc.getFunctionValue(i);
                System.out.printf("Исходный у = %.2f, полученный y = %.2f\n", origY, desY);
            }

        } catch (Exception e) {
            System.out.println("Error" + e.getMessage());
        }

    }
}