package functions.meta;

import functions.Function;

//Класс, представляющий масштабирование функции вдоль осей координат.

public class Scale implements Function {
    
    private final Function function;
    private final double scaleX;
    private final double scaleY;
    
    // Конструктор масштабированной функции
     
    public Scale(Function function, double scaleX, double scaleY) 
    {
        if (function == null) 
        {
            throw new IllegalArgumentException("Функция не может быть null");
        }
        if (Math.abs(scaleX) < 1e-15) 
        {
            throw new IllegalArgumentException("Коэффициент масштабирования по X не может быть нулевым");
        }

        this.function = function;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
    }
    
    // Возвращает левую границу области определения мастабированной функции
    @Override
    public double getLeftDomainBorder() 
    {
        double left = function.getLeftDomainBorder();
        if (scaleX > 0) 
        {
            return left * scaleX;
        } 
        else 
        {
            return function.getRightDomainBorder() * scaleX; // При отрицательном масштабе границы меняются местами
        }
    }
    
    @Override
    public double getRightDomainBorder() 
    {
        double right = function.getRightDomainBorder();
        if (scaleX > 0) 
        {
            return right * scaleX;
        } 
        else 
        {
            return function.getLeftDomainBorder() * scaleX;
        }
    }
    
    @Override
    public double getFunctionValue(double x)
    {
        double scaledX = x / scaleX; // Масштабируем аргумент
        
        double originalValue = function.getFunctionValue(scaledX); // Вычисляем исходную функцию в масштабированной точке
        
        return scaleY * originalValue; // Масштабируем результат
    }
    
    // Возвращает строковое представление масштабированной функции.
    @Override
    public String toString() 
    {
        return String.format("scale(%.2f, %.2f)[%s]", scaleX, scaleY, function);
    }

    public Function getOriginalFunction() 
    {
        return function;
    }
    
    public double getScaleX() 
    {
        return scaleX;
    }
    
    public double getScaleY() 
    {
        return scaleY;
    }
    
    // Сравнивает объекты масштабированных функций на равенство.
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
        Scale other = (Scale) obj;
        return function.equals(other.function) && Math.abs(scaleX - other.scaleX) < 1e-10 && Math.abs(scaleY - other.scaleY) < 1e-10;
    }
    
    // Возращает хэш-код объекта
    @Override
    public int hashCode() 
    {
        int result = function.hashCode();
        result = 31 * result + Double.hashCode(scaleX);
        result = 31 * result + Double.hashCode(scaleY);
        return result;
    }
}