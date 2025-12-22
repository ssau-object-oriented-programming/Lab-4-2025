package functions;

import java.io.*;

// Класс для работы с табулированными функциями.Табуляция аналитических функций, сериализация в потоки.
public final class TabulatedFunctions 
{

    private TabulatedFunctions() {} // запрет создания экземпляров

    // Создаёт табулированную версию функции на отрезке (leftX, rightX)
    public static TabulatedFunction tabulate(Function function, double leftX, double rightX, int pointsCount) 
    {
        if (pointsCount < 2) 
        {
            throw new IllegalArgumentException("Количество точек должно быть >= 2");
        }

        if (Double.compare(leftX, function.getLeftDomainBorder()) < 0 || Double.compare(rightX, function.getRightDomainBorder()) > 0) 
        {
            throw new IllegalArgumentException("Границы табуляции [" + leftX + ", " + rightX + "] выходят за область определения функции [" +function.getLeftDomainBorder() + ", " + function.getRightDomainBorder() + "]");
        }

        FunctionPoint[] points = new FunctionPoint[pointsCount];
        double step = (rightX - leftX) / (pointsCount - 1);
        
        for (int i = 0; i < pointsCount; i++) 
        {
            double x = leftX + step * i;
            double y = function.getFunctionValue(x);
            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunction(points); // можно и LinkedList пока Array
    }

    // Записывает табулированную функцию в байтовый поток в бинарном формате
    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) throws IOException 
    {
        try (DataOutputStream dos = new DataOutputStream(out)) 
        {
            dos.writeInt(function.getPointsCount());
            
            for (int i = 0; i < function.getPointsCount(); i++) 
            {
                dos.writeDouble(function.getPointX(i));
                dos.writeDouble(function.getPointY(i));
            }
            
            dos.flush();
        }
        // Поток не закрываем , на случай если он быть частью цепочки
    }

    // Восстанавливает табулированную функцию из бинарного потока
    public static TabulatedFunction inputTabulatedFunction(InputStream in) throws IOException 
    {
        try (DataInputStream dis = new DataInputStream(in)) 
        {
            int n = dis.readInt();
            FunctionPoint[] points = new FunctionPoint[n];
            for (int i = 0; i < n; i++) 
            {
                double x = dis.readDouble();
                double y = dis.readDouble();
                points[i] = new FunctionPoint(x, y);
            }
            
            return new ArrayTabulatedFunction(points);
        }
    }

    // Записывает табулированную функцию в текстовый поток
    public static void writeTabulatedFunction(TabulatedFunction function, Writer out) throws IOException 
    {
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(out))) 
        {
            pw.print(function.getPointsCount());

            for (int i = 0; i < function.getPointsCount(); i++) 
            {
                pw.print(" " + function.getPointX(i) + " " + function.getPointY(i));
            }
            pw.flush();
        }
    }

    // Читает табулированную функцию из текстового потока n x1 y1 x2 y2 ...
    public static TabulatedFunction readTabulatedFunction(Reader in) throws IOException
     {
        StreamTokenizer tokenizer = new StreamTokenizer(in);
        
        tokenizer.parseNumbers();
        tokenizer.nextToken(); // читаем n
        
        int n = (int) tokenizer.nval;
        FunctionPoint[] points = new FunctionPoint[n];
        
        for (int i = 0; i < n; i++) 
        {
            tokenizer.nextToken();
            double x = tokenizer.nval;
            tokenizer.nextToken();
            double y = tokenizer.nval;
            points[i] = new FunctionPoint(x, y);
        }
        
        return new ArrayTabulatedFunction(points);
    }
}