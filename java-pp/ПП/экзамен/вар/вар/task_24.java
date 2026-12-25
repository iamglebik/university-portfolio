//Вариант 24.
//HTML!!!!!!!!!!!!!!!!1


/*Cоздать апплет со строкой, которая движется горизонтально,
отражаясь от границ апплета и меняя при этом свой цвет на цвет.
Строка вводится через параметры апплета.*/
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class Task1 extends JFrame {
    private String text;
    private int x = 0;
    private int dx = 5;
    private Color color = Color.RED;
    private Color[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.ORANGE, Color.MAGENTA};
    private int colorIndex = 0;

    public Task1(String text) {
        this.text = text;
        setTitle("Движущаяся строка");
        setSize(600, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Timer timer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                x += dx;
                if (x + getFontMetrics(getFont()).stringWidth(text) > getWidth() || x < 0) {
                    dx = -dx;
                    colorIndex = (colorIndex + 1) % colors.length;
                    color = colors[colorIndex];
                }
                repaint();
            }
        });
        timer.start();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.setColor(color);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString(text, x, getHeight() / 2);
    }

    public static void main(String[] args) {
        String text = args.length > 0 ? args[0] : "Hello World!";
        SwingUtilities.invokeLater(() -> {
            new Task1(text).setVisible(true);
        });
    }
}

/*import java.applet.Applet;
import java.awt.*;

public class Appl extends Applet {
    private static final long serialVersionUID = 1L;
    private boolean animationDone = false;

    boolean hittedEdge = false;
    String str;

    int windowWidth = this.getWidth();
    int windowHeight = this.getHeight();

    int ctr = 0;

    public void init() {
        str = getParameter("text");

        windowWidth = this.getWidth();
        windowHeight = this.getHeight();


        new Thread(() -> {
            while (!animationDone) {
                updateAnimation();
                repaint();
                delayAnimation();
            }
        }).start();
    }

    public void delayAnimation() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void updateAnimation() {
        if(!hittedEdge)
            ctr++;
        else
            ctr--;
    }
    public void paint(Graphics g) {
        if (ctr+g.getFontMetrics().stringWidth(str)>windowWidth) {
            hittedEdge = !hittedEdge;
        }
        if (ctr==0) {
            hittedEdge = !hittedEdge;
        }
        if (hittedEdge) {
            g.setColor(Color.RED);
            g.drawString(str, ctr, windowHeight / 2);
        } else  {
            g.setColor(Color.BLACK);
            g.drawString(str, ctr, windowHeight / 2);
        }
    }
}

*/


/*<!DOCTYPE html>
<html>
<head>
    <title>Движущаяся строка - Вариант 24</title>
</head>
<body style="background-color: #f0f0f0;">
    <center>
        <h2>Апплет с движущейся строкой</h2>
        <p>Строка движется горизонтально, отражаясь от границ и меняя цвет</p>
        
        <applet code="task_24.class" width="600" height="500">
            <param name="str" value="Hello World!">
            Ваш браузер не поддерживает Java апплеты.
        </applet>
        
        <br><br>
        <div style="font-family: Arial; font-size: 12px;">
            Чтобы изменить текст, отредактируйте параметр str в теге applet
        </div>
    </center>
</body>
</html>*/