package functions;

// Интерфейс, описывающий аналитически или таблично заданную функцию одной переменной
public interface Function 
{
    double getLeftDomainBorder();


    double getRightDomainBorder();

    // Вычисляет значение функции в точке x.
    double getFunctionValue(double x);
}