package functions;

import java.io.Serializable;

public class LinkedListTabulatedFunction implements TabulatedFunction, Serializable 
{
    private static class FunctionNode implements Serializable 
    {
        FunctionPoint data;
        FunctionNode prev, next;

        // Фиктивная голова — ссылается сама на себя
        FunctionNode() 
        {
            data = null;
            prev = next = this;
        }

        FunctionNode(FunctionPoint data) 
        {
            this.data = data;
        }

        void insertBefore(FunctionNode node) 
        {
            node.next = this;
            node.prev = prev;
            prev.next = node;
            prev = node;
        }

        void remove() 
        {
            prev.next = next;
            next.prev = prev;
            prev = next = null;
        }
    }

    private final FunctionNode head = new FunctionNode(); // фиктивная голова
    private int size = 0;
    private FunctionNode lastAccessed = head;     // кэширование последнего доступа
    private int lastAccessedIndex = 0;

    private boolean isValidIndex(int index) 
    {
        return index >= 0 && index < size;
    }

    private boolean isXExists(double x) 
    {
        for (FunctionNode cur = head.next; cur != head; cur = cur.next) 
        {
            if (Double.compare(cur.data.getX(), x) == 0) 
            {
                return true;
            }
        }
        return false;
    }

    // Оптимизированный поиск узла по индексу , если индекс близок к последнему запрошенному — идём от него;
    // Иначе выбираем кратчайший путь: от начала или от конца списка.
    // Гарантирует O(1) при последовательном доступе и O(n/2) в худшем случае.

    private FunctionNode getNodeByIndex(int index) 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс " + index + " вне диапазона [0, " + (size - 1) + "]");
        }

        int fromHead = index;
        int fromTail = size - 1 - index;
        int fromLast = Math.abs(index - lastAccessedIndex);

        FunctionNode start;
        int offset;

        if (fromLast <= fromHead && fromLast <= fromTail) 
        {
            start = lastAccessed;
            offset = index - lastAccessedIndex;
        } 
        else if (fromHead <= fromTail) 
        {
            start = head.next;
            offset = index;
        } 
        else 
        {
            start = head.prev;
            offset = index - (size - 1);
        }

        FunctionNode cur = start;
        if (offset > 0) 
        {
            for (int i = 0; i < offset; i++) 
            {
                cur = cur.next;
                if (cur == head) i--; // пропускаем фиктивную голову
            }
        } 
        else if (offset < 0) 
        {
            for (int i = 0; i > offset; i--) 
            {
                cur = cur.prev;
                if (cur == head) i++;
            }
        }

        lastAccessed = cur;
        lastAccessedIndex = index;
        return cur;
    }

    private double interpolate(double x, FunctionPoint left, FunctionPoint right) 
    {
        return (x - left.getX()) * (right.getY() - left.getY()) / (right.getX() - left.getX()) + left.getY();
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, int pointCount) 
    {
        if (Double.compare(leftX, rightX) >= 0 || pointCount < 2) 
        {
            throw new IllegalArgumentException("Некорректные параметры: leftX >= rightX или pointCount < 2");
        }
        
        double step = (rightX - leftX) / (pointCount - 1);
        for (int i = 0; i < pointCount; i++) 
        {
            try 
            {
                addPoint(new FunctionPoint(leftX + step * i, 0.0));
            } 
            catch (InappropriateFunctionPointException e) 
            {
                throw new IllegalStateException("Ошибка при создании функции", e);
            }
        }
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, double[] values) 
    {
        if (Double.compare(leftX, rightX) >= 0 || values.length < 2) 
        {
            throw new IllegalArgumentException("Некорректные параметры: leftX >= rightX или values.length < 2");
        }
        
        double step = (rightX - leftX) / (values.length - 1);
        for (int i = 0; i < values.length; i++) 
        {
            try 
            {
                addPoint(new FunctionPoint(leftX + step * i, values[i]));
            } 
            catch (InappropriateFunctionPointException e) 
            {
                throw new IllegalStateException("Ошибка при создании функции", e);
            }
        }
    }

    //Новвый конструктор из массива FunctionPoint
    public LinkedListTabulatedFunction(FunctionPoint[] values) 
    {
        if (values.length < 2) 
        {
            throw new IllegalArgumentException("Нужно минимум 2 точки");
        }
        
        for (int i = 1; i < values.length; i++) {
            if (Double.compare(values[i - 1].getX(), values[i].getX()) >= 0) 
            {
                throw new IllegalArgumentException("Точки должны быть упорядочены по возрастанию x (нарушение на индексе " + i + ")");
            }
        }
        
        for (FunctionPoint p : values) 
        {
            try 
            {
                addPoint(new FunctionPoint(p));
            } 
            catch (InappropriateFunctionPointException e) 
            {
                throw new IllegalStateException("Ошибка при создании функции", e);
            }
        }
    }

    //Реализация TabulatedFunction

    @Override
    public double getLeftDomainBorder() 
    {
        return head.next.data.getX();
    }

    @Override
    public double getRightDomainBorder() 
    {
        return head.prev.data.getX();
    }

    @Override
    public double getFunctionValue(double x) 
    {
        if (size == 0 || Double.compare(x, head.next.data.getX()) < 0 || Double.compare(x, head.prev.data.getX()) > 0) 
        {
            return Double.NaN;
        }
        if (Double.compare(x, head.prev.data.getX()) == 0) 
        {
            return head.prev.data.getY();
        }
        for (FunctionNode cur = head.prev; cur != head; cur = cur.prev) 
        {
            if (Double.compare(x, cur.prev.data.getX()) >= 0) 
            {
                return interpolate(x, cur.prev.data, cur.data);
            }
        }
        return Double.NaN;
    }

    @Override
    public int getPointsCount() 
    {
        return size;
    }

    @Override
    public FunctionPoint getPoint(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        return new FunctionPoint(getNodeByIndex(index).data);
    }

    @Override
    public void setPoint(int index, FunctionPoint point) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        
        double x = point.getX();
        FunctionNode node = getNodeByIndex(index);
        double leftBound = (index == 0) ? Double.NEGATIVE_INFINITY : node.prev.data.getX();
        double rightBound = (index == size - 1) ? Double.POSITIVE_INFINITY : node.next.data.getX();
        
        if (Double.compare(x, leftBound) > 0 && Double.compare(x, rightBound) < 0) 
        {
            node.data = new FunctionPoint(point);
        } 
        else 
        {
            throw new InappropriateFunctionPointException("x должен быть строго между соседями");
        }
    }

    @Override
    public double getPointX(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        return getNodeByIndex(index).data.getX();
    }

    @Override
    public void setPointX(int index, double x) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        setPoint(index, new FunctionPoint(x, getNodeByIndex(index).data.getY()));
    }

    @Override
    public double getPointY(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        return getNodeByIndex(index).data.getY();
    }

    @Override
    public void setPointY(int index, double y) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        getNodeByIndex(index).data.setY(y);
    }

    @Override
    public void deletePoint(int index) throws FunctionPointIndexOutOfBoundsException 
    {
        if (!isValidIndex(index)) 
        {
            throw new FunctionPointIndexOutOfBoundsException("Индекс вне диапазона: " + index);
        }
        if (size < 3) 
        {
            throw new IllegalStateException("Нельзя удалить: останется меньше 3 точек");
        }
        
        FunctionNode node = getNodeByIndex(index);
        if (node == lastAccessed) 
        {
            lastAccessed = (node.next != head) ? node.next : head.next;
            lastAccessedIndex = (lastAccessed == head.next) ? 0 : index;
        }
        node.remove();
        size--;
    }

    @Override
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException 
    {
        double x = point.getX();
        if (isXExists(x)) 
        {
            throw new InappropriateFunctionPointException("Точка с x=" + x + " уже существует");
        }

        if (size == 0) 
        {
            head.insertBefore(new FunctionNode(point));
        } 
        else if (Double.compare(x, head.prev.data.getX()) > 0) 
        {
            head.insertBefore(new FunctionNode(point));
        } 
        else 
        {
            for (FunctionNode cur = head.next; cur != head; cur = cur.next) 
            {
                if (Double.compare(cur.data.getX(), x) > 0) 
                {
                    cur.insertBefore(new FunctionNode(point));
                    break;
                }
            }
        }
        size++;
        lastAccessed = head; // сброс кэша после модификации
    }

    @Override
    public Object clone() 
    {
        FunctionPoint[] points = new FunctionPoint[size];
        int i = 0;
        for (FunctionNode cur = head.next; cur != head; cur = cur.next) 
        {
            points[i++] = new FunctionPoint(cur.data);
        }

        return new LinkedListTabulatedFunction(points);
    }

    @Override
    public String toString() 
    {
        StringBuilder sb = new StringBuilder("{ ");
        
        for (FunctionNode cur = head.next; cur != head; cur = cur.next) 
        {
            sb.append(cur.data);
            if (cur.next != head) sb.append(", ");
        }
        
        sb.append(" }");
        return sb.toString();
    }
}