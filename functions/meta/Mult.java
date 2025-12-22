package functions.meta;

import functions.Function;

public class Mult implements Function {
    
    private final Function first;
    private final Function second;
    
    public Mult(Function first, Function second) 
    {
        if (first == null || second == null) 
        {
            throw new IllegalArgumentException("Функции не могут быть null");
        }
        this.first = first;
        this.second = second;
    }
    
    // Возвращает левую границу области определения произведения.
    @Override
    public double getLeftDomainBorder() 
    {
        double left1 = first.getLeftDomainBorder();
        double left2 = second.getLeftDomainBorder();
        
        return Math.max(left1, left2); // Возвращаем более правую из левых границ
    }
    
    
    
    @Override
    public double getRightDomainBorder() 
    {
        double right1 = first.getRightDomainBorder();
        double right2 = second.getRightDomainBorder();
        
        return Math.min(right1, right2);  // Возвращаем более левую из правых границ
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        // Проверяем, что точка попадает в область определения
        if (x < getLeftDomainBorder() || x > getRightDomainBorder()) 
        {
            return Double.NaN;
        }
        return first.getFunctionValue(x) * second.getFunctionValue(x);
    }
    
    @Override
    public String toString() 
    {
        return "(" + first + " * " + second + ")";
    }
    
    public Function getFirstFunction() 
    {
        return first;
    }

    public Function getSecondFunction() 
    {
        return second;
    }
    
    // Сравниваает объекты произведений на равенство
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
        Mult other = (Mult) obj;
        return first.equals(other.first) && second.equals(other.second);
    }
    
    @Override
    public int hashCode() {
        int result = first.hashCode();
        result = 31 * result + second.hashCode();
        return result;
    }
}