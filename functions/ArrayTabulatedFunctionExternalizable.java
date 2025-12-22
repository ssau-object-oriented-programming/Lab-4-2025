package functions;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

public class ArrayTabulatedFunctionExternalizable implements TabulatedFunction, Externalizable {

    private FunctionPoint[] _points;
    private int _pointsCount;

    // Обязательный конструктор без параметров для Externalizable
    public ArrayTabulatedFunctionExternalizable() {
        this._points = new FunctionPoint[10];
        this._pointsCount = 0;
    }

    // Конструктор из массива точек — для удобства создания
    public ArrayTabulatedFunctionExternalizable(FunctionPoint[] points) {
        if (points == null || points.length < 2) {
            throw new IllegalArgumentException("Некорректный массив точек");
        }
        // Проверка упорядоченности по x
        for (int i = 1; i < points.length; i++) {
            if (Double.compare(points[i - 1].getX(), points[i].getX()) >= 0) {
                throw new IllegalArgumentException("Точки не упорядочены по возрастанию X");
            }
        }
        this._pointsCount = points.length;
        this._points = new FunctionPoint[points.length];
        for (int i = 0; i < points.length; i++) {
            this._points[i] = new FunctionPoint(points[i]);
        }
    }

    // --- Методы Externalizable ---
    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(_pointsCount);
        for (int i = 0; i < _pointsCount; i++) {
            out.writeDouble(_points[i].getX());
            out.writeDouble(_points[i].getY());
        }
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        _pointsCount = in.readInt();
        _points = new FunctionPoint[_pointsCount];
        for (int i = 0; i < _pointsCount; i++) {
            double x = in.readDouble();
            double y = in.readDouble();
            _points[i] = new FunctionPoint(x, y);
        }
    }

    // --- Реализация TabulatedFunction ---
    @Override
    public double getLeftDomainBorder() {
        return _points[0].getX();
    }

    @Override
    public double getRightDomainBorder() {
        return _points[_pointsCount - 1].getX();
    }

    @Override
    public double getFunctionValue(double x) {
        if (x < _points[0].getX() || x > _points[_pointsCount - 1].getX()) {
            return Double.NaN;
        }
        if (Double.compare(x, _points[_pointsCount - 1].getX()) == 0) {
            return _points[_pointsCount - 1].getY();
        }
        for (int i = _pointsCount - 1; i > 0; i--) {
            if (x >= _points[i - 1].getX()) {
                FunctionPoint left = _points[i - 1];
                FunctionPoint right = _points[i];
                return left.getY() + (right.getY() - left.getY()) * (x - left.getX()) / (right.getX() - left.getX());
            }
        }
        return Double.NaN;
    }

    @Override
    public int getPointsCount() {
        return _pointsCount;
    }

    @Override
    public FunctionPoint getPoint(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= _pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException();
        }
        return new FunctionPoint(_points[index]);
    }

    @Override
    public void setPoint(int index, FunctionPoint point)
            throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException {
        if (index < 0 || index >= _pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException();
        }
        double leftBound = (index == 0) ? Double.NEGATIVE_INFINITY : _points[index - 1].getX();
        double rightBound = (index == _pointsCount - 1) ? Double.POSITIVE_INFINITY : _points[index + 1].getX();
        if (point.getX() <= leftBound || point.getX() >= rightBound) {
            throw new InappropriateFunctionPointException();
        }
        _points[index] = new FunctionPoint(point);
    }

    @Override
    public double getPointX(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= _pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException();
        }
        return _points[index].getX();
    }

    @Override
    public void setPointX(int index, double x)
            throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException {
        setPoint(index, new FunctionPoint(x, _points[index].getY()));
    }

    @Override
    public double getPointY(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= _pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException();
        }
        return _points[index].getY();
    }

    @Override
    public void setPointY(int index, double y) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= _pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException();
        }
        _points[index].setY(y);
    }

    @Override
    public void deletePoint(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= _pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException();
        }
        if (_pointsCount < 3) {
            throw new IllegalStateException("Невозможно удалить: останется меньше 3 точек");
        }
        System.arraycopy(_points, index + 1, _points, index, _pointsCount - index - 1);
        _pointsCount--;
    }

    @Override
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        // Проверка на дубликат X
        for (int i = 0; i < _pointsCount; i++) {
            if (Double.compare(_points[i].getX(), point.getX()) == 0) {
                throw new InappropriateFunctionPointException("Точка с таким X уже существует");
            }
        }

        // Найти позицию для вставки
        int pos = 0;
        while (pos < _pointsCount && _points[pos].getX() < point.getX()) {
            pos++;
        }

        // Увеличить массив при необходимости
        if (_pointsCount == _points.length) {
            FunctionPoint[] newPoints = new FunctionPoint[_points.length * 2];
            System.arraycopy(_points, 0, newPoints, 0, _pointsCount);
            _points = newPoints;
        }

        // Сдвинуть и вставить
        System.arraycopy(_points, pos, _points, pos + 1, _pointsCount - pos);
        _points[pos] = new FunctionPoint(point);
        _pointsCount++;
    }

    @Override
    public Object clone() {
        return new ArrayTabulatedFunctionExternalizable(_points);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{ ");
        for (int i = 0; i < _pointsCount; i++) {
            sb.append(_points[i]);
            if (i < _pointsCount - 1) sb.append(", ");
        }
        sb.append(" }");
        return sb.toString();
    }
}