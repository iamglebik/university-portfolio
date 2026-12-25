/*20 В следующих заданиях выполнить соответствующий рисунок в окне апплета:
1. Создать классы Point и Line. Объявить массив из n объектов класса Point.
Для объекта класса Line определить какие из объектов Point лежат на одной стороне
от прямой линии и какие - на другой. Реализовать ввод данных для объекта Line и
случайное задание данных для объектов Point.*/
package test_applet;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.util.Scanner;

class Point5 {
    int x, y;
    
    public Point5(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

class Line5 {
    int a, b, c;
    
    public Line5(int a, int b, int c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }
    
    public int side(Point5 p) {
        int value = a * p.x + b * p.y + c;
        return Integer.compare(value, 0);
    }
}

public class Task5 extends JFrame {
    private Point5[] points;
    private Line5 line;
    private String resultText = "";

    public Task5(int n) {
        Random rand = new Random();
        points = new Point5[n];
        
        for (int i = 0; i < n; i++) {
            points[i] = new Point5(rand.nextInt(700) + 50, rand.nextInt(500) + 50);
        }
        
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите коэффициенты прямой (a b c для ax + by + c = 0):");
        int a = scanner.nextInt();
        int b = scanner.nextInt();
        int c = scanner.nextInt();
        scanner.close();
        
        line = new Line5(a, b, c);
        
        int leftSide = 0;
        int rightSide = 0;
        int onLine = 0;
        
        for (Point5 p : points) {
            int side = line.side(p);
            if (side < 0) leftSide++;
            else if (side > 0) rightSide++;
            else onLine++;
        }
        
        resultText = String.format("Слева: %d, Справа: %d, На прямой: %d", leftSide, rightSide, onLine);
        
        setTitle("Точки и прямая");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(Color.RED);
        for (Point5 p : points) {
            g.fillOval(p.x - 3, p.y - 3, 6, 6);
        }
        
        int width = getWidth();
        g.setColor(Color.BLUE);
        if (line.b != 0) {
            int y1 = (-line.a * 0 - line.c) / line.b;
            int y2 = (-line.a * width - line.c) / line.b;
            g.drawLine(0, y1, width, y2);
        }
        
        g.setColor(Color.BLACK);
        g.drawString(resultText, 10, 20);
    }

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 20;
        SwingUtilities.invokeLater(() -> {
            new Task5(n).setVisible(true);
        });
    }
}


//LineApplet.html
/*<html>
<head>
    <title>Line and Points Applet</title>
</head>
<body>
    <applet code="LineApplet.class" width="400" height="450"></applet>
</body>
</html>*/