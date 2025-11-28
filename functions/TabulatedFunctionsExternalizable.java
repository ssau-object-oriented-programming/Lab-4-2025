package functions;

import java.io.*;

//Класс-фабрика для работы с Externalizable табулированными функциями,

public final class TabulatedFunctionsExternalizable {

    private static final double EPS = 1e-9;

    private TabulatedFunctionsExternalizable() {
        // Приватный конструктор
    }

    //Создает Externalizable табулированный аналог исходной функции (ArrayTabulatedFunctionExternalizable).
    public static ArrayTabulatedFunctionExternalizable tabulate(
            Function function,
            double leftX,
            double rightX,
            int pointsCount) {

        if (pointsCount < 2) {
            throw new IllegalArgumentException("Points count must be >= 2.");
        }
        if (leftX >= rightX - EPS) {
            throw new IllegalArgumentException("Left border must be less than right border");
        }

        double step = (rightX - leftX) / (pointsCount - 1);
        FunctionPoint[] points = new FunctionPoint[pointsCount];

        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            if (i == pointsCount - 1) x = rightX;
            double y = function.getFunctionValue(x);
            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunctionExternalizable(points);
    }

    // Создает Externalizable табулированный аналог исходной функции (LinkedListTabulatedFunctionExternalizable).

    public static LinkedListTabulatedFunctionExternalizable tabulateLinkedList(Function function, double leftX, double rightX, int pointsCount) {

        // Логика табулирования остается той же, только создаем другой объект
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Points count must be >= 2.");
        }
        if (leftX >= rightX - EPS) {
            throw new IllegalArgumentException("Left border must be less than right border");
        }

        double step = (rightX - leftX) / (pointsCount - 1);
        FunctionPoint[] points = new FunctionPoint[pointsCount];

        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            if (i == pointsCount - 1) x = rightX;
            double y = function.getFunctionValue(x);
            points[i] = new FunctionPoint(x, y);
        }
        return new LinkedListTabulatedFunctionExternalizable(points);
    }


    // Стандартные методы I/O


    // Вывод в байтовый поток (DataOutputStream)
    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream outputStream) throws IOException {
        DataOutputStream out = new DataOutputStream(outputStream);
        out.writeInt(function.getPointsCount());
        for (int i = 0; i < function.getPointsCount(); i++) {
            out.writeDouble(function.getPointX(i));
            out.writeDouble(function.getPointY(i));
        }
    }

    // Вывод из байтового потока(DataInputStream)
    public static TabulatedFunction inputTabulatedFunction(InputStream inputStream) throws IOException {
        DataInputStream in = new DataInputStream(inputStream);
        int pointsCount = in.readInt();
        FunctionPoint[] points = new FunctionPoint[pointsCount];
        for (int i = 0; i < pointsCount; i++) {
            double x = in.readDouble();
            double y = in.readDouble();
            points[i] = new FunctionPoint(x, y);
        }
        return new ArrayTabulatedFunctionExternalizable(points);
    }

    // Вывод в символьный поток (PrintWriter)
    public static void writeTabulatedFunction(TabulatedFunction function, Writer writer) {
        PrintWriter out = new PrintWriter(writer);
        out.println(function.getPointsCount());
        for (int i = 0; i < function.getPointsCount(); i++) {
            out.println(function.getPointX(i) + " " + function.getPointY(i));
        }
        out.flush();
    }

    // Ввод из символьного потока (StreamTokenizer)
    public static TabulatedFunction readTabulatedFunction(Reader reader) throws IOException {
        StreamTokenizer tokenizer = new StreamTokenizer(reader);
        tokenizer.parseNumbers();
        tokenizer.nextToken();
        int pointsCount = (int) tokenizer.nval;

        FunctionPoint[] points = new FunctionPoint[pointsCount];
        for (int i = 0; i < pointsCount; i++) {
            tokenizer.nextToken();
            double x = tokenizer.nval;
            tokenizer.nextToken();
            double y = tokenizer.nval;
            points[i] = new FunctionPoint(x, y);
        }
        return new ArrayTabulatedFunctionExternalizable(points);
    }


    // Сериализует объект, реализующий Externalizable, в байтовый поток.
    public static void outputExternalizable(Externalizable function, OutputStream outputStream) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(outputStream)) {
            out.writeObject(function);
        }
    }

    // Десериализует объект, реализующий Externalizable, из байтового потока. Возвращает Externalizable, который затем должен быть приведен к конкретному типу.
    public static Externalizable inputExternalizable(InputStream inputStream)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream in = new ObjectInputStream(inputStream)) {
            Object obj = in.readObject();

            if (obj instanceof Externalizable) { // Проверяем, что это Externalizable
                return (Externalizable) obj;
            } else {
                throw new IOException("Unexpected class read from stream: " + obj.getClass().getName());
            }
        }
    }
}