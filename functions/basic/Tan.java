package functions.basic;

public class Tan extends TrigonometricFunction 
{
    
    // Конструктор по умолчанию.
    public Tan() 
    {
        // Конструктор пустой, так как не требует дополнительной инициализации
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        return Math.tan(x);
    }
    
    // Возвращает строковое представление функции.
    @Override
    public String toString() 
    {
        return "tan(x)";
    }
}