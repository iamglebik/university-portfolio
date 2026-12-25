//Вариант 23.

/*Есть фраза, переданная через параметры апплета. Сделать так, чтобы она собиралась в центре
апплета по буквам, которые двигаются из 4 углов по очереди*/

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class Task2 extends JFrame {
    private String phrase;
    private ArrayList<Character> letters;
    private int currentIndex = 0;
    private Point[] corners = new Point[4];
    private ArrayList<Point> positions;
    private ArrayList<Point> targets;
    private int speed = 5;

    public Task2(String phrase) {
        this.phrase = phrase;
        letters = new ArrayList<>();
        positions = new ArrayList<>();
        targets = new ArrayList<>();
        
        for (char c : phrase.toCharArray()) {
            letters.add(c);
            positions.add(new Point(0, 0));
            targets.add(new Point(0, 0));
        }

        setTitle("Сборка фразы");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Timer timer = new Timer(30, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updatePositions();
                repaint();
            }
        });
        timer.start();
    }

    private void updatePositions() {
        for (int i = 0; i < letters.size(); i++) {
            Point current = positions.get(i);
            Point target = targets.get(i);
            
            if (current.distance(target) > speed) {
                double angle = Math.atan2(target.y - current.y, target.x - current.x);
                current.x += speed * Math.cos(angle);
                current.y += speed * Math.sin(angle);
            } else {
                current.setLocation(target);
            }
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        
        corners[0] = new Point(0, 0);
        corners[1] = new Point(getWidth(), 0);
        corners[2] = new Point(getWidth(), getHeight());
        corners[3] = new Point(0, getHeight());
        
        if (currentIndex < letters.size()) {
            positions.get(currentIndex).setLocation(corners[currentIndex % 4]);
            targets.get(currentIndex).setLocation(getWidth()/2 - (letters.size() * 10) + currentIndex * 20, getHeight()/2);
            currentIndex++;
        }

        g.setFont(new Font("Arial", Font.BOLD, 24));
        for (int i = 0; i < letters.size(); i++) {
            g.drawString(String.valueOf(letters.get(i)), (int)positions.get(i).x, (int)positions.get(i).y);
        }
    }

    public static void main(String[] args) {
        String phrase = args.length > 0 ? args[0] : "Java Applet";
        SwingUtilities.invokeLater(() -> {
            new Task2(phrase).setVisible(true);
        });
    }
}


/*<!DOCTYPE html>
<html>
<head>
    <title>Апплет с движением букв</title>
</head>
<body>
    <h2>Движение букв из углов</h2>
    <applet code="Appl.class" width="800" height="400">
        <param name="text" value="HelloWorld">
        Ваш браузер не поддерживает апплеты. 
        Для работы необходимо использовать Java.
    </applet>
    <p>Параметр "text" содержит фразу для отображения</p>
</body>
</html>*/