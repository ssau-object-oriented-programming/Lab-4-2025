package functions.basic;

import functions.Function;

public class Log implements Function {

    private double base;

    private static final double EPS = 1e-9;

    public Log(double base) {
        if (base <= EPS || Math.abs(base - 1) < EPS) {
            throw new IllegalArgumentException("Основание логарифма должно быть больше 0 и не равно 1.");
        }
        this.base = base;
    }

    /**
     * Область определения логарифма: (0, +Infinity).
     */
    @Override
    public double getLeftDomainBorder() {
        return 0; // Строго > 0, но граница - это 0
    }

    @Override
    public double getRightDomainBorder() {
        return Double.POSITIVE_INFINITY;
    }

    /**
     * Вычисляет значение логарифма log_base(x) используя формулу
     * log_base(x) = ln(x) / ln(base).
     */
    @Override
    public double getFunctionValue(double x) {
        // Логарифм определен только для x > 0
        if (x <= 0) {
            return Double.NaN;
        }
        return Math.log(x) / Math.log(this.base);
    }
}