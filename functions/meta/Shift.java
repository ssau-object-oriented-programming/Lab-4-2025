package functions.meta;

import functions.Function;

// Класс, представляющий сдвиг функции вдоль осей координат.
public class Shift implements Function {
    
    private final Function function;
    private final double shiftX;
    private final double shiftY; 
    
    // Конструктор сдвинутой функции
    public Shift(Function function, double shiftX, double shiftY) 
    {
        if (function == null) 
        {
            throw new IllegalArgumentException("Функция не может быть null");
        }
        this.function = function;
        this.shiftX = shiftX;
        this.shiftY = shiftY;
    }
    
    // Возвращает левую границу области определения сдвинутой функции.
    @Override
    public double getLeftDomainBorder() 
    {
        return function.getLeftDomainBorder() + shiftX;
    }
    
    @Override
    public double getRightDomainBorder() 
    {
        return function.getRightDomainBorder() + shiftX;
    }
    
    @Override
    public double getFunctionValue(double x) {
        double shiftedX = x - shiftX; // Сдвигаем аргумент
        
        double originalValue = function.getFunctionValue(shiftedX); // Вычисляем исходную функцию в сдвинутой точке

        return originalValue + shiftY;  // Сдвигаем результат
    }
    
    //Возвращает строковое представление сдвинутой функции.
    @Override
    public String toString() {
        return String.format("shift(%.2f, %.2f)[%s]", shiftX, shiftY, function);
    }
    
    public Function getOriginalFunction() {
        return function;
    }
    
    public double getShiftX() {
        return shiftX;
    }

    public double getShiftY() {
        return shiftY;
    }
    
    // Сравнивает объекты сдвинутых функций на равенство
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

        Shift other = (Shift) obj;
        return function.equals(other.function) && Math.abs(shiftX - other.shiftX) < 1e-10 && Math.abs(shiftY - other.shiftY) < 1e-10;
    }
    
    @Override
    public int hashCode() 
    {
        int result = function.hashCode();
        result = 31 * result + Double.hashCode(shiftX);
        result = 31 * result + Double.hashCode(shiftY);
        return result;
    }
}