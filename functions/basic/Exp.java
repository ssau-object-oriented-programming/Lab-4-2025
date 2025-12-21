package functions.basic;

// Мы импортируем интерфейс Function из родительского пакета functions
import functions.Function;

public class Exp implements Function {

    /**
     * Область определения экспоненты: (-Infinity, +Infinity).
     */
    @Override
    public double getLeftDomainBorder() {
        return Double.NEGATIVE_INFINITY;
    }

    @Override
    public double getRightDomainBorder() {
        return Double.POSITIVE_INFINITY;
    }

    /**
     * Вычисляет значение функции (экспоненты) e^x.
     */
    @Override
    public double getFunctionValue(double x) {
        return Math.exp(x);
    }
}