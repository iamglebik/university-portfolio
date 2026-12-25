import java.applet.Applet;
import java.awt.*;
import java.util.Random;
//у меня было сделать 2 точки,сделать прямую и определить по какую сторону лежат точки
class MyPoint {
    int x, y;
    Color color;
    final int SIZE = 20;
    
    public MyPoint(int appWidth, int appHeight) {
        Random rand = new Random();
        x = rand.nextInt(appWidth - SIZE) + SIZE / 2;
        y = rand.nextInt(appHeight - SIZE) + SIZE / 2;
        color = Color.BLACK; // начальный цвет
    }
}

class MyLine {
    int x1, y1, x2, y2;
    Color color;
    
    public MyLine(int x1, int y1, int x2, int y2, Color color) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
    }
    
    // ПРАВИЛЬНЫЙ метод для определения положения точки
    public int getPointPosition(MyPoint p) {
        // Формула: (x2-x1)*(y-y1) - (y2-y1)*(x-x1)
        int result = (x2 - x1) * (p.y - y1) - (y2 - y1) * (p.x - x1);
        
        if (result > 0) {
            return 1;      // слева от линии (если смотреть от (x1,y1) к (x2,y2))
        } else if (result < 0) {
            return -1;     // справа от линии
        } else {
            return 0;      // на линии
        }
    }
}

public class LineTwoPointsApplet extends Applet {
    private static final int WIDTH = 600;
    private static final int HEIGHT = 500;
    
    private MyLine line;
    private MyPoint point1, point2;
    private String resultText = "";

    public void init() {
        setSize(WIDTH, HEIGHT);
        setBackground(Color.WHITE);
        
        // Создаем линию (можно через параметры, как у вас)
        line = new MyLine(100, 100, 500, 400, Color.BLACK);
        
        // Создаем 2 точки
        point1 = new MyPoint(WIDTH, HEIGHT);
        point2 = new MyPoint(WIDTH, HEIGHT);
        
        // Определяем положение точек
        int pos1 = line.getPointPosition(point1);
        int pos2 = line.getPointPosition(point2);
        
        // Устанавливаем цвета
        point1.color = getColorForPosition(pos1);
        point2.color = getColorForPosition(pos2);
        
        // Формируем текст результата
        resultText = generateResultText(pos1, pos2);
    }
    
    private Color getColorForPosition(int position) {
        switch (position) {
            case 1: return Color.RED;     // слева
            case -1: return Color.GREEN;  // справа
            case 0: return Color.BLUE;    // на линии
            default: return Color.BLACK;
        }
    }
    
    private String generateResultText(int pos1, int pos2) {
        if (pos1 == pos2) {
            if (pos1 == 1) return "Обе точки слева от линии";
            if (pos1 == -1) return "Обе точки справа от линии";
            return "Обе точки на линии";
        } else if (pos1 == 0 || pos2 == 0) {
            // Одна точка на линии
            if (pos1 == 0) {
                return "Точка 1 на линии, Точка 2 " + 
                       (pos2 == 1 ? "слева" : "справа") + " от линии";
            } else {
                return "Точка 2 на линии, Точка 1 " + 
                       (pos1 == 1 ? "слева" : "справа") + " от линии";
            }
        } else {
            return "Точки по разные стороны от линии";
        }
    }
    
    public void paint(Graphics g) {
        // Рисуем линию
        g.setColor(line.color);
        g.drawLine(line.x1, line.y1, line.x2, line.y2);
        
        // Рисуем первую точку
        g.setColor(point1.color);
        g.fillOval(point1.x - point1.SIZE/2, point1.y - point1.SIZE/2, 
                  point1.SIZE, point1.SIZE);
        g.drawString("Точка 1", point1.x - 20, point1.y - point1.SIZE);
        
        // Рисуем вторую точку
        g.setColor(point2.color);
        g.fillOval(point2.x - point2.SIZE/2, point2.y - point2.SIZE/2, 
                  point2.SIZE, point2.SIZE);
        g.drawString("Точка 2", point2.x - 20, point2.y - point2.SIZE);
        
        // Выводим результат
        g.setColor(Color.BLACK);
        g.drawString(resultText, 20, 30);
        
        // Легенда
        g.setColor(Color.RED);
        g.fillRect(20, HEIGHT - 100, 15, 15);
        g.setColor(Color.BLACK);
        g.drawString("- слева от линии", 40, HEIGHT - 90);
        
        g.setColor(Color.GREEN);
        g.fillRect(20, HEIGHT - 80, 15, 15);
        g.setColor(Color.BLACK);
        g.drawString("- справа от линии", 40, HEIGHT - 70);
        
        g.setColor(Color.BLUE);
        g.fillRect(20, HEIGHT - 60, 15, 15);
        g.setColor(Color.BLACK);
        g.drawString("- на линии", 40, HEIGHT - 50);
    }
}

/*<html>
<body>
<applet code="LineTwoPointsApplet.class" width="600" height="500"></applet>
</body>
</html>
*/

//requires java.desktop;

/*package z19;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

class Point_ extends Canvas {
    private static final long serialVersionUID = 1L;
    Color clr;
    int x, y;
    Dimension dim = new Dimension(20, 20);

    public Point_(int appWidth, int appHeight) {
        setMaximumSize(dim);
        setBackground(null);
        setBounds(0, 0, dim.width, dim.height);
        clr = Color.black;

        x = new Random().nextInt(appWidth - dim.width) + dim.width / 2;
        y = new Random().nextInt(appHeight - dim.height) + dim.height / 2;
    }

    public void paint(Graphics g) {
        g.setColor(clr);
        g.fillOval(0, 0, dim.width, dim.height);
    }

    public void setColor(Color clr) {
        this.clr = clr;
    }

    public Dimension getMinimumSize() { return dim; }
    public Dimension getPreferredSize() { return dim; }
}

class Line_ {
    Color clr;
    int x1, y1, x2, y2;

    public Line_(Color c, int x1, int y1, int x2, int y2) {
        clr = c;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    public int compare(Point_ p) {
        double tg = (double)(y2 - y1) / (x2 - x1);
        int xt = (int)(x1 - (double)(y1 - p.y) / tg);

        if (p.x < xt) return -1;
        else if (p.x > xt) return 1;

        int yt = (int)(y1 - tg * (x1 - p.x));
        if (p.y < yt) return 1;
        else if (p.y > yt) return -1;

        return 0;
    }
}

public class z19 extends JFrame {

    static final int CX = 600, CY = 500;
    Canvas point_first;
    Canvas point_second;
    Line_ Line_;
    String s;

    public z19() {
        setTitle("z19 — Swing version");
        setSize(CX, CY);
        setLayout(null);
        setBackground(Color.white);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color clr = Color.BLACK;
        int x1 = 50, y1 = 50, x2 = 550, y2 = 450;

        Line_ = new Line_(clr, x1, y1, x2, y2);

        point_first = new Point_(CX, CY);
        point_second = new Point_(CX, CY);

        int ans_first = Line_.compare((Point_) point_first);
        int ans_second = Line_.compare((Point_) point_second);

        Color cl_first;
        Color cl_second;

        switch (ans_first) {
            case -1: cl_first = Color.red; break;
            case 1: cl_first = Color.green; break;
            default: cl_first = Color.yellow;
        }

        switch (ans_second) {
            case -1: cl_second = Color.red; break;
            case 1: cl_second = Color.green; break;
            default: cl_second = Color.yellow;
        }

        if (ans_second == ans_first) {
            if (ans_second == -1)
                s = "Обе точки слева от прямой";
            else if (ans_second == 1)
                s = "Обе точки справа от прямой";
            else
                s = "Обе точки на прямой";
        } else {
            if (ans_second + ans_first == 0)
                s = "Точки по разные стороны прямой";
            else {
                s = "Одна точка ";
                if (ans_second == -1 || ans_first == -1)
                    s += "слева";
                else
                    s += "справа";
                s += " от прямой";
            }
        }

        ((Point_) point_first).setColor(cl_first);
        point_first.setLocation(((Point_) point_first).x, ((Point_) point_first).y);
        add(point_first);

        ((Point_) point_second).setColor(cl_second);
        point_second.setLocation(((Point_) point_second).x, ((Point_) point_second).y);
        add(point_second);
    }

    public void paint(Graphics g) {
        super.paint(g);
        g.drawString(s, 20, 280);
        g.setColor(Line_.clr);
        g.drawLine(Line_.x1, Line_.y1, Line_.x2, Line_.y2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new z19().setVisible(true));
    }
}
*/