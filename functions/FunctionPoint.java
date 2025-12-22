package functions;

import java.io.Serializable;

//Представляет один x,y на графике Используется в табулированных функциях для хранения узлов интерполяции.

public class FunctionPoint implements Serializable 
{
    private double x;
    private double y;

    public FunctionPoint(double x, double y) 
    {
        this.x = x;
        this.y = y;
    }

    // Конструктор копирования создаёт новую точку с теми же координатами.

    public FunctionPoint(FunctionPoint point) 
    {
        this.x = point.x;
        this.y = point.y;
    }

    // Конструктор по умолчанию — инициализирует точку (0, 0).
    public FunctionPoint() 
    {
        this(0.0, 0.0);
    }

    public double getX() 
    {
        return x;
    }

    public double getY() 
    {
        return y;
    }

    public void setX(double x) 
    {
        this.x = x;
    }

    public void setY(double y) 
    {
        this.y = y;
    }

    public void setXY(double x, double y) 
    {
        this.x = x;
        this.y = y;
    }

    // Строковый вид x,y
    @Override
    public String toString() 
    {
        return "(" + x + "; " + y + ")";
    }

    // Сравнивает две точки по координатам с учётом машинной точности
    @Override
    public boolean equals(Object obj) 
    {
        if (this == obj) 
        {
            return true;
        }
        if (!(obj instanceof FunctionPoint)) 
        {
            return false;
        }
        FunctionPoint other = (FunctionPoint) obj;
        return Double.compare(this.x, other.x) == 0 && Double.compare(this.y, other.y) == 0;
    }

    // Гарантирует согласованность с equals().
    @Override
    public int hashCode() 
    {
        long xBits = Double.doubleToLongBits(x);
        long yBits = Double.doubleToLongBits(y);

        return (int)(xBits ^ (xBits >>> 32)) ^ (int)(yBits ^ (yBits >>> 32));
    }

    @Override
    public Object clone() 
    {
        return new FunctionPoint(x, y);
    }
}