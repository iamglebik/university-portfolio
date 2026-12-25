//Вариант 22.

//Задача с параболой - одна из лабораторных по апплетам
import javax.swing.*;
import java.awt.*;

public class Task3 extends JFrame {
    private static final double X_MIN = -1.0;
    private static final double X_MAX = 2.0;
    private static final double STEP = 0.05;

    public Task3() {
        setTitle("График функции y = x^2 - 1");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        
        int width = getWidth();
        int height = getHeight();
        int padding = 50;
        
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        
        g.setColor(Color.BLACK);
        g.drawLine(padding, height/2, width - padding, height/2);
        g.drawLine(width/2, padding, width/2, height - padding);
        
        g.setColor(Color.RED);
        
        double scaleX = (width - 2 * padding) / (X_MAX - X_MIN);
        double scaleY = (height - 2 * padding) / 4;
        
        int prevX = -1;
        int prevY = -1;
        
        for (double x = X_MIN; x <= X_MAX; x += STEP) {
            double y = x * x - 1;
            int screenX = (int)(padding + (x - X_MIN) * scaleX);
            int screenY = (int)(height/2 - y * scaleY);
            
            if (prevX != -1) {
                g.drawLine(prevX, prevY, screenX, screenY);
            }
            
            prevX = screenX;
            prevY = screenY;
        }
        
        g.setColor(Color.BLACK);
        g.drawString("y = x^2 - 1", width/2 - 30, padding - 10);
        g.drawString("X", width - padding + 10, height/2);
        g.drawString("Y", width/2, padding - 10);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Task3().setVisible(true);
        });
    }
}

/*<!DOCTYPE html>
<html>
<head>
    <title>График параболы</title>
</head>
<body>
    <center>
        <h3>График функции y = x² - 1</h3>
        <applet code="Plot.class" width="600" height="500" archive="">
            <param name="colorOfGrid" value="50 50 200">
            <param name="colorOfPlot" value="255 0 0">
            Ваш браузер не поддерживает Java апплеты.
            Для запуска используйте: appletviewer plot.html
        </applet>
        <br>
        <small>Параметры:<br>
        colorOfGrid: RGB цвет сетки (по умолчанию: 50 50 200 - синий)<br>
        colorOfPlot: RGB цвет графика (по умолчанию: 255 0 0 - красный)</small>
    </center>
</body>
</html>*/