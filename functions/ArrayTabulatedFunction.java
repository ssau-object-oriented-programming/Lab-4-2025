package functions;

import java.io.Serializable;

// Табулированная функция, хранящая точки в массиве.
public class ArrayTabulatedFunction implements TabulatedFunction, Serializable 
{
    private FunctionPoint[] points;
    private int size; // количество реально используемых точек

    private boolean isValidIndex(int index) 
    {
        return index >= 0 && index < size;
    }

    private boolean isXExists(double x) 
    {
        for (int i = 0; i < size; i++) 
        {
            if (Double.compare(points[i].getX(), x) == 0) 
            {
                return true;
            }
        }
        return false;
    }

    // Находит позицию для вставки новой точки (с сохранением порядка)
    private int findInsertIndex(double x) 
    {
        for (int i = size - 1; i >= 0; i--) 
        {
            if (Double.compare(points[i].getX(), x) < 0) 
            {
                return i + 1;
            }
        }
        return 0;
    }

    // Увеличивает ёмкость массива при необходимости
    private void ensureCapacity() 
    {
        if (size == points.length) 
        {
            FunctionPoint[] newPoints = new FunctionPoint[size * 2];
            System.arraycopy(points, 0, newPoints, 0, size);
            points = newPoints;
        }
    }

    // Линейная интерполяция между двумя точками
    private double interpolate(double x, FunctionPoint left, FunctionPoint right) 
    {
        return (x - left.getX()) * (right.getY() - left.getY()) / (right.getX() - left.getX()) + left.getY();
    }

    // Равномерное разбиение (leftX, rightX) на pointCount точек, это конструктор
    public ArrayTabulatedFunction(double leftX, double rightX, int pointCount) 
    {
        if (Double.compare(leftX, rightX) >= 0 || pointCount < 2) 
        {
            throw new IllegalArgumentException("Некорректные параметры: leftX >= rightX или pointCount < 2");
        }
        
        size = pointCount;
        points = new FunctionPoint[pointCount]; // можно и с запасом, но для простоты точный размер
        double step = (rightX - leftX) / (pointCount - 1);
        
        for (int i = 0; i < pointCount; i++) 
        {
            points[i] = new FunctionPoint(leftX + step * i, 0.0);
        }
    }

    // Конструктор задаёт y-значения через массив
    public ArrayTabulatedFunction(double leftX, double rightX, double[] values) 
    {
        if (Double.compare(leftX, rightX) >= 0 || values.length < 2) 
        {
            throw new IllegalArgumentException("Некорректные параметры: leftX >= rightX или values.length < 2");
        }
        
        size = values.length;
        points = new FunctionPoint[size];
        double step = (rightX - leftX) / (size - 1);
        
        for (int i = 0; i < size; i++) 
        {
            points[i] = new FunctionPoint(leftX + step * i, values[i]);
        }
    }

    // Новый конструктор из FunctionPoint
    public ArrayTabulatedFunction(FunctionPoint[] values) 
    {
        if (values.length < 2) 
        {
            throw new IllegalArgumentException("Нужно минимум 2 точки");
        }
        
        // Проверка строгого возрастания по x
        for (int i = 1; i < values.length; i++) 
        {
            if (Double.compare(values[i - 1].getX(), values[i].getX()) >= 0) 
            {
                throw new IllegalArgumentException("Точки должны быть упорядочены по возрастанию x (нарушение на индексе " + i + ")");
            }
        }
        
        size = values.length;
        points = new FunctionPoint[size];
        for (int i = 0; i < size; i++) 
        {
            points[i] = new FunctionPoint(values[i]); // глубокое копирование
        }
    }

    //Реализация TabulatedFunction

    @Override
    public double getLeftDomainBorder() 
    {
        return points[0].getX();
    }

    @Override
    public double getRightDomainBorder() 
    {
        return points[size - 1].getX();
    }

    @Override
    public double getFunctionValue(double x) 
    {
        if (size == 0 || Double.compare(x, points[0].getX()) < 0 || Double.compare(x, points[size - 1].getX()) > 0) 
        {
            return Double.NaN;
        }
        if (Double.compare(x, points[size - 1].getX()) == 0) 
        {
            return points[size - 1].getY();
        }
        // Поиск справа быстрее для больших x
        for (int i = size - 1; i > 0; i--) 
        {
            if (Double.compare(x, points[i - 1].getX()) >= 0) 
            {
                return interpolate(x, points[i - 1], points[i]);
            }
        }
        return Double.NaN;
    }

    @Override
    public int getPointsCount() 
    {
        return size;
    }

    @Override
    public FunctionPoint getPoint(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        return new FunctionPoint(points[index]);
    }

    @Override
    public void setPoint(int index, FunctionPoint point) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }

        double x = point.getX();
        double leftBound = (index == 0) ? Double.NEGATIVE_INFINITY : points[index - 1].getX();
        double rightBound = (index == size - 1) ? Double.POSITIVE_INFINITY : points[index + 1].getX();
        
        if (Double.compare(x, leftBound) > 0 && Double.compare(x, rightBound) < 0) 
        {
            points[index] = new FunctionPoint(point);
        } 
        else 
        {
            throw new InappropriateFunctionPointException("x должен быть строго между соседями");
        }
    }

    @Override
    public double getPointX(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        return points[index].getX();
    }

    @Override
    public void setPointX(int index, double x) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        setPoint(index, new FunctionPoint(x, points[index].getY()));
    }

    @Override
    public double getPointY(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        return points[index].getY();
    }

    @Override
    public void setPointY(int index, double y) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        points[index].setY(y);
    }

    @Override
    public void deletePoint(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        if (size < 3) 
        {
            throw new IllegalStateException("Нельзя удалить: останется меньше 3 точек");
        }
        System.arraycopy(points, index + 1, points, index, size - index - 1);
        points[--size] = null;
    }

    @Override
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException 
    {
        double x = point.getX();
        if (isXExists(x)) 
        {
            throw new InappropriateFunctionPointException("Точка с x=" + x + " уже существует");
        }

        ensureCapacity();
        int pos = findInsertIndex(x);
        System.arraycopy(points, pos, points, pos + 1, size - pos);
        points[pos] = new FunctionPoint(point);
        size++;
    }

    @Override
    public Object clone() 
    {
        return new ArrayTabulatedFunction(points);
    }

    @Override
    public String toString() 
    {
        StringBuilder sb = new StringBuilder("{ ");
        for (int i = 0; i < size; i++) 
        {
            sb.append(points[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append(" }");
        return sb.toString();
    }
}