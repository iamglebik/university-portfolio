//окружность двигается горизонтально

import java.applet.*;
import java.awt.*;

public class MovingBall extends Applet {
    static int CX = 400, CY = 400;
    DrawBall db;
    static int rad;
    Color cc;
    
    public void init() {
        // Получаем радиус из параметра
        String s = getParameter("radius");
        try {
            rad = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            rad = 30; // значение по умолчанию
        }
        
        // Получаем цвет из параметра
        cc = getHtmlColor(getParameter("COLOR"), Color.GREEN);
        
        // Создаем панель для рисования окружности
        db = new DrawBall(cc);
        add(db); // Добавляем на апплет
        
        // Устанавливаем размер апплета
        setSize(CX, CY);
    }
    
    // Метод для преобразования HTML цвета (#RRGGBB) в объект Color
    public Color getHtmlColor(String strRGB, Color def) {
        if (strRGB != null && strRGB.charAt(0) == '#') {
            try {
                // Пропускаем '#' и преобразуем hex в int
                return new Color(Integer.parseInt(strRGB.substring(1), 16));
            } catch (NumberFormatException e) {
                return def;
            }
        }
        return def;
    }
    
    AppletThread at = null;
    
    public void start() {
        startThread();
    }
    
    public void stop() {
        stopThread();
    }
    
    public void destroy() {
        stopThread();
    }

    private void createThread() {
        if (at == null)
            at = new AppletThread(this);
    }
    
    private void startThread() {
        createThread();
        at.start();
    }
    
    private void stopThread() {
        if (at != null) {
            at.interrupt();
            at = null;
        }
    }
}

// Класс потока для анимации
class AppletThread extends Thread {
    MovingBall mb = null;
    
    public AppletThread(MovingBall mb) {
        super();
        this.mb = mb;
    }

    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(40); // 25 кадров в секунду
                mb.db.moving(5); // Обновляем позицию шарика
                mb.db.repaint(); // Перерисовываем
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}

// Класс для рисования движущейся окружности
class DrawBall extends Canvas {
    private boolean movingRight = true; // Направление движения
    private int xPos = 0; // Текущая позиция по X
    private Color ballColor;
    private int panelWidth, panelHeight;
    
    public DrawBall(Color color) {
        super();
        this.ballColor = color;
        
        // Устанавливаем черный фон для контраста
        setBackground(Color.BLACK);
        
        // Размер панели совпадает с размером апплета
        panelWidth = MovingBall.CX;
        panelHeight = MovingBall.CY;
        
        setPreferredSize(new Dimension(panelWidth, panelHeight));
    }
    
    public void paint(Graphics g) {
        super.paint(g); // Очищаем фон
        
        // Рисуем окружность
        g.setColor(ballColor);
        int diameter = MovingBall.rad * 2;
        
        // Центрируем по вертикали
        int yPos = (panelHeight - diameter) / 2;
        
        // Закрашенная окружность
        g.fillOval(xPos, yPos, diameter, diameter);
        
        // Контур для лучшей видимости
        g.setColor(Color.WHITE);
        g.drawOval(xPos, yPos, diameter, diameter);
    }
    
    // Метод для обновления позиции шарика
    public void moving(int speed) {
        int diameter = MovingBall.rad * 2;
        
        // Проверяем границы
        if (movingRight) {
            xPos += speed;
            if (xPos + diameter >= panelWidth) {
                movingRight = false;
                xPos = panelWidth - diameter;
            }
        } else {
            xPos -= speed;
            if (xPos <= 0) {
                movingRight = true;
                xPos = 0;
            }
        }
    }
}

/* 
Пример HTML для запуска апплета:

<html>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
<body>
<applet code="MovingBall.class" width="400" height="200">
    <param name="COLOR" value="#FF0000"> <!-- Красный цвет -->
    <param name="radius" value="30"> <!-- Радиус 30 пикселей -->
</applet>
</body>
</html>
*/

/*class DrawStar extends Canvas{

    Dimension dim;
    int ang = 0;
    Color starcol;
    public DrawStar(Color b){
        super();
        starcol = b;
        setBackground(Color.BLACK);
        dim = new Dimension(MovingBall.CX, MovingBall.CY);
        setMaximumSize( dim );
        setBounds( 0, 0, dim.width, dim.height);
    }

    public void paint(Graphics g){
        drawStar(g);
    }
    void drawStar(Graphics g){
        g.setColor(starcol);
        int X = dim.width/2, Y = dim.height/2;

        Graphics2D g2D= (Graphics2D) g;
        int r = (int)(Y/2*Math.tan(Math.toRadians(30)));

        g2D.rotate(Math.toRadians(ang),X/2 + r,Y/2+100);
        Polygon p = new Polygon();
       // g.drawLine(0,0,X,0);
        p.addPoint(X/2 - r,Y/2 + 100);
        p.addPoint(X/2 + r, Y/2 + 100);
        p.addPoint(X/2, 0+100);
        Polygon p2 = new Polygon();
        p2.addPoint(X/2, Y/2 + Y/7+100);
        p2.addPoint(X/2 - r,Y/7+100);
        p2.addPoint(X/2 + r,Y/7+100);

        //   p2.addPoint()
        g.fillPolygon(p2); g.fillPolygon(p);


    }
    public void rotate(int delta){

        if(ang>360)
            ang = delta - 360;
        ang+=delta;
    }
}*/



/* 
<html>
<meta http-equiv="Content-Type" content="text/html; charset=Cp1251"/>
<body>
<applet code=MovingBall.class width = "400" height = "400">
<param name="COLOR" value="#609060">
<param name="radius" value="50">
</applet>
</body>
</html>
*/

