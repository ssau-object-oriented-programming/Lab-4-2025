package functions.basic;

import functions.Function;

public abstract class TrigonometricFunction implements Function 
{
    
    // Возвращает левую границу области определения тригонометрической функции.
    @Override
    public double getLeftDomainBorder() {
        return Double.NEGATIVE_INFINITY;
    }
    
    @Override
    public double getRightDomainBorder() {
        return Double.POSITIVE_INFINITY;
    }
    
    // Абстрактный метод для получения значения функции.
    @Override
    public abstract double getFunctionValue(double x);
}