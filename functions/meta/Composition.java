package functions.meta;

import functions.Function;

// Клас, представляющий композицию двух функции
public class Composition implements Function 
{
    
    private final Function external;
    private final Function internal;
    
    public Composition(Function external, Function internal) 
    {
        if (external == null || internal == null) 
        {
            throw new IllegalArgumentException("Функции не могут быть null");
        }
        this.external = external;
        this.internal = internal;
    }
    
    // Возвращает левую границу области определения композиции.
    @Override
    public double getLeftDomainBorder() {
        return internal.getLeftDomainBorder();
    }
    
    @Override
    public double getRightDomainBorder() {
        return internal.getRightDomainBorder();
    }
    
    @Override
    public double getFunctionValue(double x) 
    {
        double innerValue = internal.getFunctionValue(x);
        return external.getFunctionValue(innerValue); // Применяем внешнюю функцию к результату
    }
    
    // Возвращает строковое представление композици
    @Override
    public String toString() 
    {
        return external + " ∘ " + internal;
    }
    
    public Function getExternalFunction() 
    {
        return external;
    }
    
    public Function getInternalFunction() 
    {
        return internal;
    }
    
    // Сравнивает объекты композиций на равенство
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
        
        Composition other = (Composition) obj;
        return external.equals(other.external) && internal.equals(other.internal);
    }
    
    // Возвращает хэш-код объекта
    @Override
    public int hashCode() 
    {
        int result = external.hashCode();
        result = 31 * result + internal.hashCode();
        return result;
    }
}