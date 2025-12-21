package functions;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

public class ArrayTabulatedFunction implements TabulatedFunction, Externalizable {
    private FunctionPoint[] points;
    private int size;
    private static final double EPSILON = 1e-9;

    public ArrayTabulatedFunction() {} // Для Externalizable

    public ArrayTabulatedFunction(double leftX, double rightX, int pointsCount) {
        if (leftX >= rightX) throw new IllegalArgumentException();
        if (pointsCount < 2) throw new IllegalArgumentException();
        size = pointsCount;
        points = new FunctionPoint[size];
        double step = (rightX - leftX) / (pointsCount - 1);
        for (int i = 0; i < size; i++) points[i] = new FunctionPoint(leftX + i * step, 0);
    }

    public ArrayTabulatedFunction(double leftX, double rightX, double[] values) {
        if (leftX >= rightX) throw new IllegalArgumentException();
        if (values.length < 2) throw new IllegalArgumentException();
        size = values.length;
        points = new FunctionPoint[size];
        double step = (rightX - leftX) / (size - 1);
        for (int i = 0; i < size; i++) points[i] = new FunctionPoint(leftX + i * step, values[i]);
    }

    public ArrayTabulatedFunction(FunctionPoint[] sourcePoints) {
        if (sourcePoints.length < 2) throw new IllegalArgumentException("Мало точек");
        for (int i = 0; i < sourcePoints.length - 1; i++)
            if (sourcePoints[i].getX() >= sourcePoints[i + 1].getX())
                throw new IllegalArgumentException("Точки должны быть упорядочены по X");
        size = sourcePoints.length;
        points = new FunctionPoint[size];
        for (int i = 0; i < size; i++) points[i] = new FunctionPoint(sourcePoints[i]);
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(size);
        for (FunctionPoint p : points) { out.writeDouble(p.getX()); out.writeDouble(p.getY()); }
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        size = in.readInt();
        points = new FunctionPoint[size];
        for (int i = 0; i < size; i++) points[i] = new FunctionPoint(in.readDouble(), in.readDouble());
    }

    private void checkIndex(int index) { if (index < 0 || index >= size) throw new IndexOutOfBoundsException(); }

    @Override public int getPointsCount() { return size; }
    @Override public FunctionPoint getPoint(int index) { checkIndex(index); return points[index]; }
    @Override public void setPoint(int index, FunctionPoint point) throws InappropriateFunctionPointException {
        checkIndex(index);
        if ((index > 0 && point.getX() <= points[index-1].getX()) ||
                (index < size-1 && point.getX() >= points[index+1].getX()))
            throw new InappropriateFunctionPointException("Нарушение порядка X");
        points[index] = point;
    }
    @Override public double getPointX(int index) { return getPoint(index).getX(); }
    @Override public void setPointX(int index, double x) throws InappropriateFunctionPointException {
        setPoint(index, new FunctionPoint(x, getPointY(index)));
    }
    @Override public double getPointY(int index) { return getPoint(index).getY(); }
    @Override public void setPointY(int index, double y) { points[index].setY(y); }
    @Override public void deletePoint(int index) { for (int i = index; i < size - 1; i++) points[i] = points[i + 1]; size--; }
    @Override public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        if (point.getX() <= points[size-1].getX()) throw new InappropriateFunctionPointException("X должен быть больше последнего");
        FunctionPoint[] newPoints = new FunctionPoint[size + 1];
        System.arraycopy(points, 0, newPoints, 0, size);
        newPoints[size++] = point;
        points = newPoints;
    }
    @Override public double getLeftDomainBorder() { return points[0].getX(); }
    @Override public double getRightDomainBorder() { return points[size - 1].getX(); }

    @Override
    public double getFunctionValue(double x) {
        if (x < getLeftDomainBorder() || x > getRightDomainBorder()) return Double.NaN;
        for (int i = 0; i < size - 1; i++) {
            double x1 = points[i].getX(), x2 = points[i+1].getX();
            if (x >= x1 && x <= x2)
                return points[i].getY() + (points[i+1].getY() - points[i].getY()) * (x - x1) / (x2 - x1);
        }
        return Double.NaN;
    }
}
