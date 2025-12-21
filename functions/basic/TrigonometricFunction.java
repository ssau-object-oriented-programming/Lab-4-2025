package functions.basic;

import functions.Function;

public abstract class TrigonometricFunction implements Function {

    // Область определения для большинства тригонометрических функций: (-Infinity, +Infinity)
    @Override
    public double getLeftDomainBorder() {
        return Double.NEGATIVE_INFINITY;
    }

    @Override
    public double getRightDomainBorder() {
        return Double.POSITIVE_INFINITY;
    }
}