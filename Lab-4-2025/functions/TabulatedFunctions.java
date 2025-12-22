package functions;

import java.io.*;

public final class TabulatedFunctions {
	private TabulatedFunctions() {}

	public static TabulatedFunction tabulate(Function function, double leftX, double rightX, int pointsCount) {
		if (leftX < function.getLeftDomainBorder() || rightX > function.getRightDomainBorder()) {
			throw new IllegalArgumentException("Табулируемый диапазон находится за пределами допустимого диапазона функции");
		}
		if (pointsCount < 2) {
			throw new IllegalArgumentException("pointsCount должно быть >= 2");
		}
		FunctionPoint[] pts = new FunctionPoint[pointsCount];
		double step = (rightX - leftX) / (pointsCount - 1);
		for (int i = 0; i < pointsCount; i++) {
			double x = leftX + i * step;
			pts[i] = new FunctionPoint(x, function.getFunctionValue(x));
		}
		return new ArrayTabulatedFunction(pts);
	}

	public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) throws IOException {
		DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(out));
		int n = function.getPointsCount();
		dos.writeInt(n);
		for (int i = 0; i < n; i++) {
			try {
				dos.writeDouble(function.getPointX(i));
				dos.writeDouble(function.getPointY(i));
			} catch (FunctionPointIndexOutOfBoundsException e) {
				throw new IOException(e);
			}
		}
		dos.flush();
	}

	public static TabulatedFunction inputTabulatedFunction(InputStream in) throws IOException {
		DataInputStream dis = new DataInputStream(new BufferedInputStream(in));
		int n = dis.readInt();
		FunctionPoint[] pts = new FunctionPoint[n];
		for (int i = 0; i < n; i++) {
			double x = dis.readDouble();
			double y = dis.readDouble();
			pts[i] = new FunctionPoint(x, y);
		}
		return new ArrayTabulatedFunction(pts);
	}

	public static void writeTabulatedFunction(TabulatedFunction function, Writer out) throws IOException {
		BufferedWriter bw = new BufferedWriter(out);
		int n = function.getPointsCount();
		bw.write(Integer.toString(n));
		bw.newLine();
		for (int i = 0; i < n; i++) {
			try {
				bw.write(function.getPointX(i) + " " + function.getPointY(i));
				bw.newLine();
			} catch (FunctionPointIndexOutOfBoundsException e) {
				throw new IOException(e);
			}
		}
		bw.flush();
	}

	public static TabulatedFunction readTabulatedFunction(Reader in) throws IOException {
		StreamTokenizer st = new StreamTokenizer(new BufferedReader(in));
		if (st.nextToken() != StreamTokenizer.TT_NUMBER) {
			throw new IOException("Неверный формат: ожидается количество точек");
		}
		int n = (int) st.nval;
		FunctionPoint[] pts = new FunctionPoint[n];
		for (int i = 0; i < n; i++) {
			if (st.nextToken() != StreamTokenizer.TT_NUMBER) throw new IOException("Неверный формат");
			double x = st.nval;
			if (st.nextToken() != StreamTokenizer.TT_NUMBER) throw new IOException("Неверный формат");
			double y = st.nval;
			pts[i] = new FunctionPoint(x, y);
		}
		return new ArrayTabulatedFunction(pts);
	}
}


