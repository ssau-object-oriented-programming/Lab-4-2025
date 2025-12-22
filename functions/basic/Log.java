package functions.basic;

import functions.Function;

public class Log implements Function 
{
    
    private final double base;
    private static final double EPSILON = 1e-15;
    
    // Конструктор с заданным основанием логарифма.
    
    public Log(double base) throws IllegalArgumentException 
    {
        if (base <= 0 || Math.abs(base - 1) < EPSILON) 
        {
            throw new IllegalArgumentException
            (
                String.format("Основание логарифма должно быть > 0 и ≠ 1. Получено: %.2f", base)
            );
        }
        this.base = base;
    }
    
    public Log() 
    {
        this.base = Math.E;
    }
    
    // Возвращает левую грницу области определения логарифма
    @Override
    public double getLeftDomainBorder() 
    {
        return 0.0;
    }
    
    @Override
    public double getRightDomainBorder() 
    {
        return Double.POSITIVE_INFINITY;
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        if (x <= 0) 
        {
            throw new IllegalArgumentException
            (
                String.format("Аргумент логарифма должен быть > 0. Получено: %.2f", x)
            );
        }
        return Math.log(x) / Math.log(base);
    }
    
    // Возвращает основание логарифма.
    public double getBase() 
    {
        return base;
    }
    
    // Возвращает строковое представление функции
    @Override
    public String toString() 
    {
        if (Math.abs(base - Math.E) < EPSILON) 
        {
            return "ln(x)";
        } 
        else if (Math.abs(base - 10) < EPSILON) 
        {
            return "lg(x)";
        } 
        else 
        {
            return String.format("log[%.2f](x)", base);
        }
    }
    
    // Сравнивает объекты логарифмов на равенство.
    @Override
    public boolean equals(Object obj) 
    {
        if (this == obj) 
        {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) 
        {
        return false;
        }
        Log other = (Log) obj;
        return Math.abs(this.base - other.base) < EPSILON;
    }
    
    //Возвпащает хэш-код объекта
    @Override
    public int hashCode() 
    {
        return Double.hashCode(base);
    }
}