/* Вариант 21
* Изобразить в окне апплета гармонические колебания точки вдоль некоторого
* горизонтального отрезка. Если длина отрезка равна q, то расстояние от точки до левого
* конца в момент времени t можно считать равным q(1+cos(wt))/2,где w - некоторая константа.
* Указанные величины вводятся через параметры апплета.
*/

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Task4 extends JFrame {
    private double q = 200;
    private double w = 1.0;
    private double t = 0;
    private double amplitude = 100;

    public Task4(double q, double w, double amplitude) {
        this.q = q;
        this.w = w;
        this.amplitude = amplitude;
        
        setTitle("Гармонические колебания");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Timer timer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                t += 0.1;
                repaint();
            }
        });
        timer.start();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        
        int width = getWidth();
        int height = getHeight();
        
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        
        int centerX = width/2;
        int centerY = height/2;
        
        g.setColor(Color.BLACK);
        g.drawLine(centerX - (int)q/2, centerY, centerX + (int)q/2, centerY);
        g.drawLine(centerX - (int)q/2, centerY - 5, centerX - (int)q/2, centerY + 5);
        g.drawLine(centerX + (int)q/2, centerY - 5, centerX + (int)q/2, centerY + 5);
        
        double distance = q * (1 + Math.cos(w * t)) / 2;
        int pointX = centerX - (int)q/2 + (int)distance;
        int pointY = centerY;
        
        g.setColor(Color.RED);
        g.fillOval(pointX - 5, pointY - 5, 10, 10);
        
        g.setColor(Color.BLUE);
        g.drawString(String.format("t = %.2f, x = %.2f", t, distance), 10, 20);
    }

    public static void main(String[] args) {
        double q = args.length > 0 ? Double.parseDouble(args[0]) : 200;
        double w = args.length > 1 ? Double.parseDouble(args[1]) : 1.0;
        double amplitude = args.length > 2 ? Double.parseDouble(args[2]) : 100;
        
        SwingUtilities.invokeLater(() -> {
            new Task4(q, w, amplitude).setVisible(true);
        });
    }
}

/*<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Гармонические колебания точки</title>
</head>
<body>
    <h2>Демонстрация гармонических колебаний</h2>
    <p>Апплет показывает движение точки по горизонтальному отрезку.</p>
    
    <applet code="test_applet/Task_21.class" 
            width="600" 
            height="500"
            archive="Task_21.jar">
        <param name="q" value="300">
        <param name="w" value="2">
        Ваш браузер не поддерживает Java апплеты.
    </applet>
    
    <div style="margin-top: 20px;">
        <h4>Параметры:</h4>
        <ul>
            <li><strong>q</strong> - длина отрезка (по умолчанию: 300)</li>
            <li><strong>w</strong> - частота колебаний (по умолчанию: 2)</li>
        </ul>
    </div>
</body>
</html>*/