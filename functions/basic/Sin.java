package functions.basic;

public class Sin extends TrigonometricFunction 
{
    
    public Sin() 
    {
        // Конструктор пустой, так как не требует дополнительной инициализации
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        return Math.sin(x);
    }
    
    // Возвращает строковое представление функции.
    @Override
    public String toString() 
    {
        return "sin(x)";
    }
}