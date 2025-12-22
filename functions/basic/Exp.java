package functions.basic;

import functions.Function;

public class Exp implements Function 
{
    
    // Конструктор по умолчанию.
    public Exp() 
    {
        // Конструктор пустой, так как не требует дополнительной инициализации
    }
    
    // Возвращает левую границу области определения экспоненты
    @Override
    public double getLeftDomainBorder() 
    {
        return Double.NEGATIVE_INFINITY;
    }
    
    @Override
    public double getRightDomainBorder() 
    {
        return Double.POSITIVE_INFINITY;
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        return Math.exp(x);
    }
    
    //Возвращает строковое представление функции
    @Override
    public String toString() 
    {
        return "exp(x)";
    }
    
    // Сравнивает обекты экспонент на равенство, все объекты Exp равны между собой, так как представляют одну и ту же функцию.

    @Override
    public boolean equals(Object obj) 
    {
        return obj instanceof Exp;
    }
    
    // Возвращает хэш-код объекта.
    @Override
    public int hashCode() 
    {
        return 31;
    }
}