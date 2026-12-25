package third_lab;
import java.util.ArrayList;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Тестирование конструкторов и методов ===");
        
        try {
            Circle c1 = new Circle(0, 0, 5);
            System.out.println(c1);
            System.out.printf("Площадь: %.2f\n", c1.calculateArea());
            System.out.printf("Периметр: %.2f\n\n", c1.calculatePerimeter());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка при создании окружности: " + e.getMessage() + "\n");
        }

        try {
            Circle invalidCircle = new Circle(1, 1, -2);
        } catch (IllegalArgumentException e) {
            System.out.println("Успешно перехвачена ошибка: " + e.getMessage() + "\n");
        }

        System.out.println("=== Массив случайных окружностей ===");
        ArrayList<Circle> circles = new ArrayList<>();
        Random rand = new Random();
        
        for (int i = 0; i < 10; i++) {
            double x = rand.nextDouble() * 100;
            double y = rand.nextDouble() * 100;
            double radius = 1 + rand.nextDouble() * 10;
            circles.add(new Circle(x, y, radius));
        }
        
        for (Circle c : circles) {
            System.out.println(c);
        }
        System.out.println();

        System.out.println("=== Окружности с центрами на одной прямой (вертикаль x=50) ===");
        double commonX = 50.0;
        double tolerance = 5.0;
        
        for (Circle c : circles) {
            if (Math.abs(c.getX() - commonX) < tolerance) {
                System.out.println(c);
            }
        }
        System.out.println();

        if (!circles.isEmpty()) {
            Circle minAreaCircle = circles.get(0);
            Circle maxAreaCircle = circles.get(0);
            Circle minPerimeterCircle = circles.get(0);
            Circle maxPerimeterCircle = circles.get(0);
            
            for (Circle c : circles) {
                if (c.calculateArea() < minAreaCircle.calculateArea()) minAreaCircle = c;
                if (c.calculateArea() > maxAreaCircle.calculateArea()) maxAreaCircle = c;
                if (c.calculatePerimeter() < minPerimeterCircle.calculatePerimeter()) minPerimeterCircle = c;
                if (c.calculatePerimeter() > maxPerimeterCircle.calculatePerimeter()) maxPerimeterCircle = c;
            }
            
            System.out.println("Наименьшая по площади: " + minAreaCircle);
            System.out.printf("Её площадь: %.2f\n\n", minAreaCircle.calculateArea());
            
            System.out.println("Наибольшая по площади: " + maxAreaCircle);
            System.out.printf("Её площадь: %.2f\n\n", maxAreaCircle.calculateArea());
            
            System.out.println("Наименьшая по периметру: " + minPerimeterCircle);
            System.out.printf("Её периметр: %.2f\n\n", minPerimeterCircle.calculatePerimeter());
            
            System.out.println("Наибольшая по периметру: " + maxPerimeterCircle);
            System.out.printf("Её периметр: %.2f\n", maxPerimeterCircle.calculatePerimeter());
        }
    }
}