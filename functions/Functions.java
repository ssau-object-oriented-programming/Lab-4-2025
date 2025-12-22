package functions;

import functions.meta.*;

//Класс для работы с функциями.
//Содержит методы для создания комбинированных функций.
//Все методы являются статическими класс не используется ядля инстанциирования.

public final class Functions 
{
    
    // Приватный конструктор, чтобы предотвратить создание экземпляров
    private Functions() 
    {
        throw new AssertionError("Класс Functions не может быть инстанциирован");
    }
    
    // Вычисляет определенный интеграл функции на заданном интервале методом трапеций
    public static double integrate(Function f, double left, double right, double step) 
    {
        // Проверка корректности параметров
        if (step <= 0) 
        {
            throw new IllegalArgumentException("Шаг интегрирования должен быть положительным");
        }
        
        // Проверка, что границы интеграла находятся в области определения
        if (left < f.getLeftDomainBorder() || right > f.getRightDomainBorder()) 
        {
            throw new IllegalArgumentException("Границы интегрирования выходят за область определения функции");
        }
        
        // Если левая граница больше правой, меняем местами и меняем знак
        boolean reverse = false;
        if (left > right) 
        {
            double temp = left;
            left = right;
            right = temp;
            reverse = true;
        }
        
        double result = 0.0;
        double x = left;
        
        // Основной цикл интегрирования методом трапеций
        while (x + step <= right) 
        {
            double y1 = f.getFunctionValue(x);
            double y2 = f.getFunctionValue(x + step);
            result += (y1 + y2) * step / 2.0;
            x += step;
        }
        
        // Последний сегмент (если остался)
        if (x < right) 
        {
            double y1 = f.getFunctionValue(x);
            double y2 = f.getFunctionValue(right);
            
            result += (y1 + y2) * (right - x) / 2.0;
        }
        
        return reverse ? -result : result;
    }
    
    // Создает функцию, полученную тем, что мы сдвинули функцию вдоль осей координат
    public static Function shift(Function f, double shiftX, double shiftY) 
    {
        return new Shift(f, shiftX, shiftY);
    }
    
    // Создает функцию, полученную масштабированием исходной функции вдоль осей координат
    public static Function scale(Function f, double scaleX, double scaleY) 
    {
        return new Scale(f, scaleX, scaleY);
    }
    
    public static Function power(Function f, double power) 
    {
        return new Power(f, power);
    }
    
    // Создает функцию, полученную тем, что мы возвели функцию в степень,а показатель степени задается другой функцией.
    public static Function power(Function f, Function power) 
    {
        return new Power(f, power);
    }
    
    public static Function sum(Function f1, Function f2) 
    {
        return new Sum(f1, f2);
    }
    
    public static Function mult(Function f1, Function f2) 
    {
        return new Mult(f1, f2);
    }
    
    public static Function composition(Function f1, Function f2) 
    {
        return new Composition(f1, f2);
    }
}