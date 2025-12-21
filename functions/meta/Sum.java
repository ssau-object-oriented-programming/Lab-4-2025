package functions.meta;

// Импортируем интерфейс из родительского пакета functions
import functions.Function;

public class Sum implements Function {

    private final Function f1;
    private final Function f2;

    public Sum(Function f1, Function f2) {
        this.f1 = f1;
        this.f2 = f2;
    }

    @Override
    public double getLeftDomainBorder() {
        // Область определения — это пересечение областей f1 и f2.
        // Левая граница — это максимум из левых границ f1 и f2.
        return Math.max(f1.getLeftDomainBorder(), f2.getLeftDomainBorder());
    }

    @Override
    public double getRightDomainBorder() {
        // Правая граница — это минимум из правых границ f1 и f2.
        return Math.min(f1.getRightDomainBorder(), f2.getRightDomainBorder());
    }

    @Override
    public double getFunctionValue(double x) {
        // Проверяем, что x входит в общую область определения
        if (x < getLeftDomainBorder() || x > getRightDomainBorder()) {
            return Double.NaN;
        }

        return f1.getFunctionValue(x) + f2.getFunctionValue(x);
    }
}