package functions;

import java.io.*;

public class LinkedListTabulatedFunction implements TabulatedFunction, Serializable {

    private static final long serialVersionUID = 1L;
    private static final double EPSILON = 1e-9;

    private transient FunctionNode head;
    private int pointcount;

    // ===================== Узел списка =====================
    private static class FunctionNode implements Serializable {
        private static final long serialVersionUID = 1L;
        private FunctionPoint point;
        private transient FunctionNode prev;
        private transient FunctionNode next;

        public FunctionNode(FunctionPoint point) {
            this.point = point;
        }
    }

    // ===================== Конструкторы =====================
    public LinkedListTabulatedFunction() {
        head = new FunctionNode(null);
        head.prev = head.next = head;
        pointcount = 0;
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, int pointsCount) {
        this();
        if (leftX >= rightX || pointsCount < 2)
            throw new IllegalArgumentException();

        double step = (rightX - leftX) / (pointsCount - 1);
        for (int i = 0; i < pointsCount; i++) {
            addNodeToTail(new FunctionPoint(leftX + i * step, 0));
        }
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, double[] values) {
        this();
        if (leftX >= rightX || values.length < 2)
            throw new IllegalArgumentException();

        double step = (rightX - leftX) / (values.length - 1);
        for (int i = 0; i < values.length; i++) {
            addNodeToTail(new FunctionPoint(leftX + i * step, values[i]));
        }
    }

    public LinkedListTabulatedFunction(FunctionPoint[] points) {
        this();
        if (points.length < 2)
            throw new IllegalArgumentException();

        for (int i = 0; i < points.length - 1; i++) {
            if (points[i].getX() >= points[i + 1].getX())
                throw new IllegalArgumentException("Точки должны быть упорядочены по X");
        }

        for (FunctionPoint p : points)
            addNodeToTail(new FunctionPoint(p));
    }

    // ===================== Внутренняя логика =====================
    private FunctionNode getNodeByIndex(int index) {
        if (index < 0 || index >= pointcount)
            throw new IndexOutOfBoundsException();

        FunctionNode current;
        if (index < pointcount / 2) {
            current = head.next;
            for (int i = 0; i < index; i++)
                current = current.next;
        } else {
            current = head.prev;
            for (int i = pointcount - 1; i > index; i--)
                current = current.prev;
        }
        return current;
    }

    private void addNodeToTail(FunctionPoint point) {
        FunctionNode newNode = new FunctionNode(point);
        FunctionNode tail = head.prev;

        newNode.prev = tail;
        newNode.next = head;
        tail.next = newNode;
        head.prev = newNode;

        pointcount++;
    }

    private void addNodeByIndex(int index, FunctionPoint point) {
        if (index == pointcount) {
            addNodeToTail(point);
            return;
        }

        FunctionNode current = getNodeByIndex(index);
        FunctionNode prev = current.prev;
        FunctionNode newNode = new FunctionNode(point);

        newNode.prev = prev;
        newNode.next = current;
        prev.next = newNode;
        current.prev = newNode;

        pointcount++;
    }

    private void deleteNodeByIndex(int index) {
        FunctionNode node = getNodeByIndex(index);
        node.prev.next = node.next;
        node.next.prev = node.prev;
        pointcount--;
    }

    // ===================== Интерфейс TabulatedFunction =====================
    @Override
    public double getLeftDomainBorder() {
        return head.next.point.getX();
    }

    @Override
    public double getRightDomainBorder() {
        return head.prev.point.getX();
    }

    @Override
    public double getFunctionValue(double x) {
        FunctionNode current = head.next;
        while (current != head) {
            if (Math.abs(current.point.getX() - x) < EPSILON)
                return current.point.getY();
            current = current.next;
        }

        current = head.next;
        while (current.next != head) {
            double x1 = current.point.getX();
            double x2 = current.next.point.getX();
            if (x >= x1 && x <= x2) {
                return current.point.getY()
                        + (current.next.point.getY() - current.point.getY())
                        * (x - x1) / (x2 - x1);
            }
            current = current.next;
        }

        return Double.NaN;
    }

    @Override
    public int getPointsCount() {
        return pointcount;
    }

    @Override
    public FunctionPoint getPoint(int index) {
        return new FunctionPoint(getNodeByIndex(index).point);
    }

    @Override
    public double getPointX(int index) {
        return getPoint(index).getX();
    }

    @Override
    public double getPointY(int index) {
        return getPoint(index).getY();
    }

    @Override
    public void setPoint(int index, FunctionPoint point)
            throws InappropriateFunctionPointException {

        if (point == null)
            throw new IllegalArgumentException();

        if ((index > 0 && point.getX() <= getPointX(index - 1)) ||
                (index < pointcount - 1 && point.getX() >= getPointX(index + 1)))
            throw new InappropriateFunctionPointException();

        getNodeByIndex(index).point = new FunctionPoint(point);
    }

    @Override
    public void setPointX(int index, double x)
            throws InappropriateFunctionPointException {
        setPoint(index, new FunctionPoint(x, getPointY(index)));
    }

    @Override
    public void setPointY(int index, double y) {
        try {
            setPoint(index, new FunctionPoint(getPointX(index), y));
        } catch (InappropriateFunctionPointException ignored) {}
    }

    @Override
    public void addPoint(FunctionPoint point)
            throws InappropriateFunctionPointException {

        if (point == null)
            throw new IllegalArgumentException();

        FunctionNode current = head.next;
        int index = 0;
        while (current != head && current.point.getX() < point.getX()) {
            current = current.next;
            index++;
        }
        addNodeByIndex(index, new FunctionPoint(point));
    }

    @Override
    public void deletePoint(int index) {
        deleteNodeByIndex(index);
    }

    // ===================== Сериализация =====================
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.writeInt(pointcount);
        FunctionNode current = head.next;
        while (current != head) {
            out.writeObject(current.point);
            current = current.next;
        }
    }

    private void readObject(ObjectInputStream in)
            throws IOException, ClassNotFoundException {

        int count = in.readInt();
        head = new FunctionNode(null);
        head.prev = head.next = head;
        pointcount = 0;

        for (int i = 0; i < count; i++) {
            addNodeToTail((FunctionPoint) in.readObject());
        }
    }
}
