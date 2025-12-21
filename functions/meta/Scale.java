package functions.meta;

import functions.Function;

public class Scale implements Function {

    private final Function f;
    private final double scaleX; // Коэффициент масштабирования абсцисс (внутри f)
    private final double scaleY; // Коэффициент масштабирования ординат (снаружи f)

    public Scale(Function f, double scaleX, double scaleY) {
        if (Math.abs(scaleX) < 1e-9) {
            throw new IllegalArgumentException("Коэффициент масштабирования по X не может быть равен нулю.");
        }
        this.f = f;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
    }

    @Override
    public double getLeftDomainBorder() {
        // x_new = x_old * scaleX
        double left = f.getLeftDomainBorder() * scaleX;
        double right = f.getRightDomainBorder() * scaleX;
        // Возвращаем минимальное значение, т.к. scaleX может быть отрицательным
        return Math.min(left, right);
    }

    @Override
    public double getRightDomainBorder() {
        double left = f.getLeftDomainBorder() * scaleX;
        double right = f.getRightDomainBorder() * scaleX;
        // Возвращаем максимальное значение, т.к. scaleX может быть отрицательным
        return Math.max(left, right);
    }

    @Override
    public double getFunctionValue(double x) {
        // 1. Вычисляем аргумент для исходной функции: x_arg = x / scaleX
        double x_arg = x / scaleX;

        // 2. Проверяем, что x_arg входит в область определения исходной f
        if (x_arg < f.getLeftDomainBorder() || x_arg > f.getRightDomainBorder()) {
            return Double.NaN;
        }

        // 3. Вычисляем значение: h(x) = scaleY * f(x_arg)
        return scaleY * f.getFunctionValue(x_arg);
    }
}