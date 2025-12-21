package functions;

import java.io.*;
import functions.FunctionPoint;

public final class TabulatedFunctions {

    // Запрещаем создание объектов
    private TabulatedFunctions() {
    }

    public static TabulatedFunction tabulate(
            Function function,
            double leftX,
            double rightX,
            int pointsCount
    ) {

        if (pointsCount < 2) {
            throw new IllegalArgumentException(
                    "Количество точек должно быть не меньше 2"
            );
        }

        if (leftX < function.getLeftDomainBorder()
                || rightX > function.getRightDomainBorder()
                || leftX >= rightX) {
            throw new IllegalArgumentException(
                    "Границы табулирования выходят за область определения функции"
            );
        }

        double[] values = new double[pointsCount];
        double step = (rightX - leftX) / (pointsCount - 1);

        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            values[i] = function.getFunctionValue(x);
        }

        return new ArrayTabulatedFunction(leftX, rightX, values);
    }

    // 1. Байтовый вывод
    public static void outputTabulatedFunction(
            TabulatedFunction function,
            OutputStream out
    ) throws IOException {

        DataOutputStream dos = new DataOutputStream(out);

        int count = function.getPointsCount();
        dos.writeInt(count);

        for (int i = 0; i < count; i++) {
            dos.writeDouble(function.getPointX(i));
            dos.writeDouble(function.getPointY(i));
        }

        dos.flush();
    }

    // 2. Байтовый ввод
    public static TabulatedFunction inputTabulatedFunction(
            InputStream in
    ) throws IOException {

        DataInputStream dis = new DataInputStream(in);

        int count = dis.readInt();
        FunctionPoint[] points = new FunctionPoint[count];

        for (int i = 0; i < count; i++) {
            double x = dis.readDouble();
            double y = dis.readDouble();
            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunction(points);
    }

    // 3. Символьный вывод
    public static void writeTabulatedFunction(
            TabulatedFunction function,
            Writer out
    ) throws IOException {

        PrintWriter pw = new PrintWriter(out);

        int count = function.getPointsCount();
        pw.print(count);

        for (int i = 0; i < count; i++) {
            pw.print(" ");
            pw.print(function.getPointX(i));
            pw.print(" ");
            pw.print(function.getPointY(i));
        }

        pw.flush();
    }

    // 4. Символьный ввод
    public static TabulatedFunction readTabulatedFunction(
            Reader in
    ) throws IOException {

        StreamTokenizer st = new StreamTokenizer(in);

        st.nextToken();
        int count = (int) st.nval;

        FunctionPoint[] points = new FunctionPoint[count];

        for (int i = 0; i < count; i++) {
            st.nextToken();
            double x = st.nval;

            st.nextToken();
            double y = st.nval;

            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunction(points);
    }
}
