package functions.meta;

import functions.Function;

public class Composition implements Function {

    private final Function f1; // Внешняя функция (принимает результат f2)
    private final Function f2; // Внутренняя функция (принимает x)

    public Composition(Function f1, Function f2) {
        this.f1 = f1;
        this.f2 = f2;
    }

    @Override
    public double getLeftDomainBorder() {
        // Область определения h(x) определяется областью внутренней функции f2.
        return f2.getLeftDomainBorder();
    }

    @Override
    public double getRightDomainBorder() {
        return f2.getRightDomainBorder();
    }

    @Override
    public double getFunctionValue(double x) {
        // 1. Проверяем, что x входит в область определения f2.
        if (x < f2.getLeftDomainBorder() || x > f2.getRightDomainBorder()) {
            return Double.NaN;
        }

        // 2. Вычисляем промежуточное значение: y = f2(x)
        double y = f2.getFunctionValue(x);

        // 3. Проверяем, что y (значение f2) входит в область определения f1.
        if (y < f1.getLeftDomainBorder() || y > f1.getRightDomainBorder()) {
            return Double.NaN;
        }

        // 4. h(x) = f1(y)
        return f1.getFunctionValue(y);
    }
}