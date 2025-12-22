package functions.basic;

public class Cos extends TrigonometricFunction 
{
    //Конструктор по умолчанию.
    public Cos() 
    {
        // Конструктор пустой, так как не требует дополнительной инициализации
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        return Math.cos(x);
    }
    
    //Возвращает строковое представление функции.
    @Override
    public String toString() 
    {
        return "cos(x)";
    }
}