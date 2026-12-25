package third_lab;

public class Circle {
	private double x;
    private double y;
    private double radius;

    public Circle(double x, double y, double radius) {
        assert radius > 0 : "Радиус должен быть положительным числом";
        
        if (radius <= 0) {
            throw new IllegalArgumentException("Радиус должен быть положительным числом. Передано значение: " + radius);
        }
        
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public double calculateArea() {
        return Math.PI * radius * radius;
    }

    public double calculatePerimeter() {
        return 2 * Math.PI * radius;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }

    @Override
    public String toString() {
        return String.format("Окружность(Центр: (%.2f, %.2f), Радиус: %.2f)", x, y, radius);
    }
}
