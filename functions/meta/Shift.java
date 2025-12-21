package functions.meta;

import functions.Function;

public class Shift implements Function {

    private final Function f;
    private final double shiftX; // Сдвиг абсцисс (внутри f)
    private final double shiftY; // Сдвиг ординат (снаружи f)

    public Shift(Function f, double shiftX, double shiftY) {
        this.f = f;
        this.shiftX = shiftX;
        this.shiftY = shiftY;
    }

    @Override
    public double getLeftDomainBorder() {
        return f.getLeftDomainBorder() + shiftX;
    }

    @Override
    public double getRightDomainBorder() {
        return f.getRightDomainBorder() + shiftX;
    }

    @Override
    public double getFunctionValue(double x) {
        // 1. Вычисляем аргумент для исходной функции: x_arg = x - shiftX
        double x_arg = x - shiftX;

        // 2. Проверяем, что x_arg входит в область определения исходной f
        if (x_arg < f.getLeftDomainBorder() || x_arg > f.getRightDomainBorder()) {
            return Double.NaN;
        }

        // 3. Вычисляем значение: h(x) = f(x_arg) + shiftY
        return f.getFunctionValue(x_arg) + shiftY;
    }
}