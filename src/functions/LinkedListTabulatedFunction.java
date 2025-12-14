package functions;

import java.io.*;

public class LinkedListTabulatedFunction implements TabulatedFunction, Externalizable {
    private static final long serialVersionUID = 5L;

    // Внутренний класс для узла списка
    private static class ListNode {
        FunctionPoint point;
        ListNode prev;
        ListNode next;

        ListNode(FunctionPoint point) {
            this.point = point;
            this.prev = null;
            this.next = null;
        }
    }

    // Поля класса
    private ListNode head;
    private int pointsCount;
    private transient ListNode lastAccessedNode;
    private transient int lastAccessedIndex;

    private static final double EPSILON = 1e-10;

    // Конструктор без параметров (обязателен для Externalizable)
    public LinkedListTabulatedFunction() {
        head = new ListNode(null);
        head.next = head;
        head.prev = head;
        pointsCount = 0;
        lastAccessedNode = null;
        lastAccessedIndex = -1;
    }

    // Остальные конструкторы
    public LinkedListTabulatedFunction(double leftX, double rightX, int pointsCount) {
        this();

        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }

        double step = (rightX - leftX) / (pointsCount - 1);
        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            addNodeToTail(new FunctionPoint(x, 0));
        }
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, double[] values) {
        this(leftX, rightX, values.length);
        ListNode current = head.next;
        for (int i = 0; i < values.length; i++) {
            current.point.setY(values[i]);
            current = current.next;
        }
    }

    public LinkedListTabulatedFunction(FunctionPoint[] points) {
        this();

        if (points.length < 2) {
            throw new IllegalArgumentException("Необходимо минимум 2 точки");
        }

        for (int i = 1; i < points.length; i++) {
            if (points[i].getX() <= points[i - 1].getX()) {
                throw new IllegalArgumentException("Точки не упорядочены по возрастанию X");
            }
        }

        for (FunctionPoint point : points) {
            addNodeToTail(new FunctionPoint(point));
        }
    }

    // Методы Externalizable
    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(pointsCount);

        ListNode current = head.next;
        while (current != head) {
            out.writeDouble(current.point.getX());
            out.writeDouble(current.point.getY());
            current = current.next;
        }
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        int count = in.readInt();

        if (count < 2) {
            throw new IOException("Некорректное количество точек: " + count);
        }

        head = new ListNode(null);
        head.next = head;
        head.prev = head;
        pointsCount = 0;
        lastAccessedNode = null;
        lastAccessedIndex = -1;

        for (int i = 0; i < count; i++) {
            double x = in.readDouble();
            double y = in.readDouble();
            addNodeToTail(new FunctionPoint(x, y));
        }
    }

    // Вспомогательные методы (аналогичны Serializable версии, но с ListNode)
    private ListNode getNodeByIndex(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }

        if (lastAccessedNode != null && lastAccessedIndex != -1) {
            if (index == lastAccessedIndex) {
                return lastAccessedNode;
            } else if (index == lastAccessedIndex + 1 && index < pointsCount) {
                lastAccessedNode = lastAccessedNode.next;
                lastAccessedIndex++;
                return lastAccessedNode;
            } else if (index == lastAccessedIndex - 1 && index >= 0) {
                lastAccessedNode = lastAccessedNode.prev;
                lastAccessedIndex--;
                return lastAccessedNode;
            }
        }

        ListNode current;
        if (index < pointsCount / 2) {
            current = head.next;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
        } else {
            current = head.prev;
            for (int i = pointsCount - 1; i > index; i--) {
                current = current.prev;
            }
        }

        lastAccessedNode = current;
        lastAccessedIndex = index;
        return current;
    }

    private ListNode addNodeToTail(FunctionPoint point) {
        ListNode newNode = new ListNode(point);
        ListNode tail = head.prev;

        newNode.prev = tail;
        newNode.next = head;
        tail.next = newNode;
        head.prev = newNode;

        pointsCount++;
        lastAccessedNode = newNode;
        lastAccessedIndex = pointsCount - 1;

        return newNode;
    }

    private ListNode addNodeByIndex(int index, FunctionPoint point)
            throws InappropriateFunctionPointException {
        if (index < 0 || index > pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }

        if (index > 0) {
            ListNode prevNode = getNodeByIndex(index - 1);
            if (doubleEquals(prevNode.point.getX(), point.getX())) {
                throw new InappropriateFunctionPointException("Точка с таким X уже существует");
            }
        }
        if (index < pointsCount) {
            ListNode nextNode = getNodeByIndex(index);
            if (doubleEquals(nextNode.point.getX(), point.getX())) {
                throw new InappropriateFunctionPointException("Точка с таким X уже существует");
            }
        }

        if (index == pointsCount) {
            return addNodeToTail(point);
        }

        ListNode nextNode = getNodeByIndex(index);
        ListNode prevNode = nextNode.prev;

        ListNode newNode = new ListNode(point);
        newNode.prev = prevNode;
        newNode.next = nextNode;
        prevNode.next = newNode;
        nextNode.prev = newNode;

        pointsCount++;
        lastAccessedNode = newNode;
        lastAccessedIndex = index;

        return newNode;
    }

    private ListNode deleteNodeByIndex(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        if (pointsCount < 3) {
            throw new IllegalStateException("Нельзя удалить точку: должно остаться минимум 2 точки");
        }

        ListNode nodeToDelete = getNodeByIndex(index);
        ListNode prevNode = nodeToDelete.prev;
        ListNode nextNode = nodeToDelete.next;

        prevNode.next = nextNode;
        nextNode.prev = prevNode;

        pointsCount--;

        if (lastAccessedNode == nodeToDelete) {
            lastAccessedNode = null;
            lastAccessedIndex = -1;
        } else if (lastAccessedIndex > index) {
            lastAccessedIndex--;
        }

        return nodeToDelete;
    }

    // Методы интерфейса TabulatedFunction (аналогичны Serializable версии)
    @Override
    public double getLeftDomainBorder() {
        if (pointsCount == 0) {
            return Double.NaN;
        }
        return head.next.point.getX();
    }

    @Override
    public double getRightDomainBorder() {
        if (pointsCount == 0) {
            return Double.NaN;
        }
        return head.prev.point.getX();
    }

    @Override
    public double getFunctionValue(double x) {
        if (pointsCount == 0 || x < getLeftDomainBorder() || x > getRightDomainBorder()) {
            return Double.NaN;
        }

        ListNode current = head.next;
        while (current != head && current.next != head && current.next.point.getX() < x) {
            current = current.next;
        }

        if (doubleEquals(current.point.getX(), x)) {
            return current.point.getY();
        }
        if (current.next != head && doubleEquals(current.next.point.getX(), x)) {
            return current.next.point.getY();
        }

        double x1 = current.point.getX();
        double y1 = current.point.getY();
        double x2 = current.next.point.getX();
        double y2 = current.next.point.getY();

        return y1 + (y2 - y1) * (x - x1) / (x2 - x1);
    }

    @Override
    public int getPointsCount() {
        return pointsCount;
    }

    @Override
    public FunctionPoint getPoint(int index) {
        ListNode node = getNodeByIndex(index);
        return new FunctionPoint(node.point);
    }

    @Override
    public void setPoint(int index, FunctionPoint point) throws InappropriateFunctionPointException {
        ListNode node = getNodeByIndex(index);

        double newX = point.getX();
        if ((index > 0 && newX <= getNodeByIndex(index - 1).point.getX()) ||
                (index < pointsCount - 1 && newX >= getNodeByIndex(index + 1).point.getX())) {
            throw new InappropriateFunctionPointException("Нарушение порядка точек по X");
        }

        node.point = new FunctionPoint(point);
    }

    @Override
    public double getPointX(int index) {
        return getNodeByIndex(index).point.getX();
    }

    @Override
    public void setPointX(int index, double x) throws InappropriateFunctionPointException {
        ListNode node = getNodeByIndex(index);

        if ((index > 0 && x <= getNodeByIndex(index - 1).point.getX()) ||
                (index < pointsCount - 1 && x >= getNodeByIndex(index + 1).point.getX())) {
            throw new InappropriateFunctionPointException("Нарушение порядка точек по X");
        }

        node.point.setX(x);
    }

    @Override
    public double getPointY(int index) {
        return getNodeByIndex(index).point.getY();
    }

    @Override
    public void setPointY(int index, double y) {
        getNodeByIndex(index).point.setY(y);
    }

    @Override
    public void deletePoint(int index) {
        deleteNodeByIndex(index);
    }

    @Override
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        int insertIndex = 0;
        ListNode current = head.next;

        while (current != head && current.point.getX() < point.getX()) {
            current = current.next;
            insertIndex++;
        }

        if (current != head && doubleEquals(current.point.getX(), point.getX())) {
            throw new InappropriateFunctionPointException("Точка с таким X уже существует");
        }

        addNodeByIndex(insertIndex, point);
    }

    private boolean doubleEquals(double a, double b) {
        return Math.abs(a - b) < EPSILON;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("LinkedListTabulatedFunction[points=").append(pointsCount).append("]:\n");

        ListNode current = head.next;
        int i = 0;
        while (current != head && i < 10) {
            sb.append(String.format("  [%d] %s%n", i, current.point));
            current = current.next;
            i++;
        }

        if (pointsCount > 10) {
            sb.append("  ... и еще ").append(pointsCount - 10).append(" точек\n");
        }

        return sb.toString();
    }

    // Метод для получения размера данных (для сравнения)
    public int getDataSizeInBytes() {
        return 4 + pointsCount * 2 * 8;
    }
}
