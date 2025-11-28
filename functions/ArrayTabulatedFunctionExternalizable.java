package functions;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

public class ArrayTabulatedFunctionExternalizable implements TabulatedFunction, Externalizable {

    private static final double EPS = 1e-9;

    private FunctionPoint[] points;
    private int pointsCount;

    public ArrayTabulatedFunctionExternalizable(FunctionPoint[] points) {
        if (points.length < 2) {
            throw new IllegalArgumentException("Array must contain at least 2 points.");
        }

        this.pointsCount = points.length;
        this.points = new FunctionPoint[pointsCount];

        // Копируем точки, чтобы обеспечить инкапсуляцию
        for (int i = 0; i < pointsCount; i++) {
            // Предполагается, что FunctionPoint имеет конструктор копирования
            this.points[i] = new FunctionPoint(points[i]);
        }
    }

    public ArrayTabulatedFunctionExternalizable() {
    }

    //Сереализация
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(pointsCount);

        for (int i = 0; i < pointsCount; i++) {
            out.writeDouble(points[i].getX());
            out.writeDouble(points[i].getY());
        }
    }

    public void readExternal(ObjectInput in) throws IOException {
        pointsCount = in.readInt();
        points = new FunctionPoint[pointsCount];

        for (int i = 0; i < pointsCount; i++) {
            double x = in.readDouble();
            double y = in.readDouble();
            points[i] = new FunctionPoint(x, y);
        }
    }


    //Возвращает значение левой границы области определения функции.
    public double getLeftDomainBorder() {
        return points[0].getX();
    }

    //Возвращает значение правой границы области определения функции.
    public double getRightDomainBorder() {
        return points[pointsCount - 1].getX();
    }

    //Возвращает значение функции в точке x.
    public double getFunctionValue(double x) {
        if (x < getLeftDomainBorder() || x > getRightDomainBorder()) {
            return Double.NaN;
        }

        // Проверка крайних точек
        if (Math.abs(x - points[0].getX()) < EPS)
            return points[0].getY();

        if (Math.abs(x - points[pointsCount - 1].getX()) < EPS)
            return points[pointsCount - 1].getY();

        for (int i = 0; i < pointsCount - 1; i++) {
            double x1 = points[i].getX();
            double x2 = points[i+1].getX();

            if (Math.abs(x - x2) < EPS) return points[i+1].getY();

            if (x > x1 && x < x2) {
                double y1 = points[i].getY();
                double y2 = points[i+1].getY();
                return y1 + (y2 - y1) * ( (x - x1) / (x2 - x1) );
            }
        }

        return Double.NaN;
    }


    //Возвращает количество точек табулированной функции.
    public int getPointsCount() {
        return pointsCount;
    }


    //Возвращает копию точки с указанным индексом. Используется конструктор копирования для сохранения принципа инкапсуляции
    public FunctionPoint getPoint(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of bounds: " + index);
        }
        return new FunctionPoint(points[index]);
    }

    //Заменяет точку по индексу на переданную.
    public void setPoint(int index, FunctionPoint point) throws InappropriateFunctionPointException{
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of range: " + index);
        }

        double newX = point.getX();

        // Для индексa = 0 или index = pointsCount-1 соответствующая проверка просто пропускается
        if ((index > 0 && newX <= points[index - 1].getX() + EPS) ||
                (index < pointsCount - 1 && newX >= points[index + 1].getX() - EPS)) {
            throw new InappropriateFunctionPointException("New X breaks order of points");
        }

        points[index] = new FunctionPoint(point);
    }

    //Возвращает X точки с указанным индексом.
    public double getPointX(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of bounds: " + index);
        }
        return points[index].getX();
    }


    //Изменяет абсциссу точки с указанным индексом.
    public void setPointX(int index, double x)throws InappropriateFunctionPointException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of range: " + index);
        }

        // Для индексa = 0 или index = pointsCount-1 соответствующая проверка просто пропускается
        if ((index > 0 && x <= points[index - 1].getX() + EPS) ||
                (index < pointsCount - 1 && x >= points[index + 1].getX() - EPS)) {
            throw new InappropriateFunctionPointException("New X breaks order of points");
        }

        points[index].setX(x);
    }

    //Возвращает ординату точки с указанным индексом.
    public double getPointY(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of bounds: " + index);
        }
        return points[index].getY();
    }

    //Устанавливает новое значение ординаты точки с указанным индексом.
    public void setPointY(int index, double y) {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of bounds: " + index);
        }
        points[index].setY(y);
    }

    //Удаляет точку табулированной функции по индексу.
    public void deletePoint(int index) {
        if (pointsCount < 3) {
            throw new IllegalStateException("Cannot delete: function must have at least 3 points");
        }
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException("Index out of bounds: " + index);
        }

        // Сдвигаем все элементы после удаляемого на одну позицию влево
        System.arraycopy(points, index + 1, points, index, pointsCount - index - 1);

        pointsCount--;
    }

    //Добавляет новую точку в таблицу, сохраняя при этом порядок по X.
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        double newX = point.getX();

        // Проверяем, нет ли уже такой точки
        for (int i = 0; i < pointsCount; i++) {
            if (Math.abs(points[i].getX() - newX) < EPS) {
                throw new InappropriateFunctionPointException("Point with same X already exists");
            }
        }

        // Если массив заполнен, создаём новый массив большего размера
        if (pointsCount == points.length) {
            FunctionPoint[] newPoints = new FunctionPoint[points.length * 2];
            System.arraycopy(points, 0, newPoints, 0, pointsCount);
            points = newPoints;
        }

        // Найдём, куда вставить новую точку, чтобы сохранить порядок по X
        int insertIndex = 0;
        while (insertIndex < pointsCount && points[insertIndex].getX() < newX) {
            insertIndex++;
        }

        // Сдвигаем элементы вправо, освобождая место
        System.arraycopy(points, insertIndex, points, insertIndex + 1, pointsCount - insertIndex);

        // Вставляем копию точки
        points[insertIndex] = new FunctionPoint(point);
        pointsCount++;
    }

}