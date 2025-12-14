package functions;

// Интерфейс для табулированных функций, расширяет Function
public interface TabulatedFunction extends Function {
    // Убрали методы getLeftDomainBorder, getRightDomainBorder,
    // getFunctionValue - теперь наследуются от Function

    // Методы для работы с точками табулированной функции
    int getPointsCount();
    FunctionPoint getPoint(int index);
    void setPoint(int index, FunctionPoint point) throws InappropriateFunctionPointException;
    double getPointX(int index);
    void setPointX(int index, double x) throws InappropriateFunctionPointException;
    double getPointY(int index);
    void setPointY(int index, double y);
    void deletePoint(int index);
    void addPoint(FunctionPoint point) throws InappropriateFunctionPointException;
}