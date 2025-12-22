package functions.meta;

import functions.Function;


public class Power implements Function {
    
    private final Function base;
    private final Function exponent; // Функция-показатель степени
    
    // Конструктор степени функции с функцией в качестве показателя.
    public Power(Function base, Function exponent) 
    {
        if (base == null || exponent == null) 
        {
            throw new IllegalArgumentException("Функции не могут быть null");
        }
        this.base = base;
        this.exponent = exponent;
    }
    
    //Конструктор степении функции с const показателем
    public Power(Function base, double exponentValue) 
    {
        this(base, new Function() 
        {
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
                return exponentValue;
            }
            
            @Override
            public String toString() 
            {
                return Double.toString(exponentValue);
            }
        });
    }
    
    //Возвращает левую границу области определения степени
    @Override
    public double getLeftDomainBorder() 
    {
        return base.getLeftDomainBorder();
    }
    
    @Override
    public double getRightDomainBorder() 
    {
        return base.getRightDomainBorder();
    }
    
    //f(x)^g(x) = exp(g(x) * ln(f(x))
    @Override
    public double getFunctionValue(double x) 
    {
        double baseValue = base.getFunctionValue(x);
        double exponentValue = exponent.getFunctionValue(x);
        
        // Специальные случаи
        if (Double.isNaN(baseValue) || Double.isNaN(exponentValue)) 
        {
            return Double.NaN;
        }
        
        if (Double.isInfinite(baseValue) || Double.isInfinite(exponentValue)) 
        {
            return handleInfiniteCases(baseValue, exponentValue);
        }
        
        // Основной случай
        try 
        {
            return Math.pow(baseValue, exponentValue);
        } 
        catch (ArithmeticException e) 
        {
            return Double.NaN;
        }
    }
    
    // Обрабатывает случаи с бесконечными значениями
    private double handleInfiniteCases(double baseValue, double exponentValue) 
    {
        // Если основание бесконечность
        if (Double.isInfinite(baseValue)) 
        {
            if (baseValue > 0) 
            { 
                if (exponentValue > 0) 
                {
                    return Double.POSITIVE_INFINITY;
                }
                if (exponentValue < 0) 
                {
                    return 0.0;
                }
                return 1.0; // Бесконечноть в нулевой степени это 1.
            } 
            else 
            { 
                return Double.NaN; // Для отрицательной бесконечности результат сложнее
            }
        }
        
        // Если показатель бесконечность
        if (Double.isInfinite(exponentValue)) 
        {
            if (Math.abs(baseValue) > 1) 
            {
                return exponentValue > 0 ? Double.POSITIVE_INFINITY : 0.0;
            } 
            else if (Math.abs(baseValue) < 1) 
            {
                return exponentValue > 0 ? 0.0 : Double.POSITIVE_INFINITY;
            } 
            else 
            {
                return 1.0; // 1 cтепень бесконечность = 1 
            }
        }
        
        return Double.NaN;
    }
    
    // Возвращает строковое представление степени
    @Override
    public String toString() 
    {
        // Для константных показателей используем более компактную запись
        if (isConstantExponent()) 
        {
            return base + "^" + getConstantExponentValue();
        }
        return base + "^(" + exponent + ")";
    }
    
    // Проверяет, является ли показатель степени константой
    private boolean isConstantExponent() 
    {
        return Double.isInfinite(exponent.getLeftDomainBorder()) && Double.isInfinite(exponent.getRightDomainBorder()); // Проврека Левая и правая границы бесконечны
    }
    
    //Возвращает значение константного показателя, если это возможно
    private double getConstantExponentValue() 
    {
        if (isConstantExponent()) 
        {
            return exponent.getFunctionValue(0); // Берем значение в произвольной точке (например, 0)
        }
        return Double.NaN;
    }
    
    public Function getBaseFunction() 
    {
        return base;
    }
    
    // Возвращает функцию-показатель степени
    public Function getExponentFunction() 
    {
        return exponent;
    }
    
    // Сравнивает объекты степеней на =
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
        
        Power other = (Power) obj;
        return base.equals(other.base) && exponent.equals(other.exponent);
    }
    
    // Возвращает хэш-код объекта
    @Override
    public int hashCode() 
    {
        int result = base.hashCode();
        result = 31 * result + exponent.hashCode();
        return result;
    }
}