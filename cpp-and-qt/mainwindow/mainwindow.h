#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QWidget>
#include <QMouseEvent>
#include <QPainterPath>
#include <QVector>
#include <QRectF>
#include <QColor>
#include <QStringList>
#include <QKeyEvent>
#include <QWheelEvent>
#include <QImage>
#include <QTimeLine>

class PaintWidget : public QWidget {
    Q_OBJECT
public:
    // Типы фигур
    enum DrawMode {
        DM_Line,       // прямая линия
        DM_FreeLine,   // кривая (произвольная линия)
        DM_Circle,     // круг
        DM_Rectangle   // прямоугольник
    };

    explicit PaintWidget(QWidget *parent = nullptr);

    // Методы установки параметров рисования
    void setDrawMode(DrawMode mode);
    void setPenColor(const QColor &color);
    void setPenThickness(int thickness);

    // Сохранение и загрузка изображения (холста)
    bool saveImage(const QString &fileName);
    bool loadImage(const QString &fileName);

    // Получение списка описаний фигур (для QComboBox)
    QStringList getShapesDescriptions() const;

public slots:
    // Слоты для выделения фигуры по индексу и для снятия выделения
    void selectShape(int index);
    void clearSelection();
    void changeSelectedColor(const QColor &color);

signals:
    // Сигнал для информирования об изменении списка фигур (для обновления QComboBox)
    void shapesChanged();
    void shapeSelected(const QString &shapeDescription);

protected:
    // Обработчики событий мыши, клавиатуры и колёсика
    void mousePressEvent(QMouseEvent *event) override;
    void mouseMoveEvent(QMouseEvent *event) override;
    void mouseReleaseEvent(QMouseEvent *event) override;
    void paintEvent(QPaintEvent *event) override;
    void keyPressEvent(QKeyEvent *event) override;
    void wheelEvent(QWheelEvent *event) override;


private:
    // Структура для хранения данных фигуры
    struct Shape {
        DrawMode mode;
        QPointF start;
        QPointF end;
        QPainterPath path;  // используется для DM_FreeLine
        QColor color;
        int thickness;
        double rotation;    // угол поворота в градусах
    };

    bool drawing;             // true, если создаётся новая фигура
    DrawMode currentMode;     // текущий выбранный режим рисования
    QColor m_penColor;        // текущий цвет пера
    int m_thickness;          // текущая толщина пера
    const QSize m_logicalSize = QSize(1000, 1000); // фиксированный размер холста

    QVector<Shape> shapes;    // список нарисованных фигур
    Shape currentShape;       // фигура, создающаяся в данный момент

    // Для работы с выделенной фигурой (перемещение, изменение размера)
    int m_selectedShapeIndex; // индекс выделенной фигуры (-1, если нет)
    bool m_dragging;          // true, если производится перетаскивание выделенной фигуры
    QPointF m_lastMousePos;   // последняя позиция мыши при перемещении

    // Новый флаг и переменные для режима изменения размера
    bool m_resizing;                  // true, если в режиме изменения размеров
    QPointF m_resizeStartPos;         // первоначальная позиция мыши при старте resize
    QPointF m_origStart;              // исходные координаты start выделенной фигуры
    QPointF m_origEnd;                // исходные координаты end выделенной фигуры
    QPainterPath m_origPath;          // исходный путь для DM_FreeLine

    QImage m_background;      // фоновое изображение (если загружено)

    // Для анимации
    QTimeLine* m_animation;

    // Хелпер для проверки попадания точки в фигуру (с учётом вращения)
    bool hitTest(const Shape &s, const QPointF &pt) const;

    // Метод запуска анимации для фигуры (по индексу)
    void animateShape(int index);
};

#endif // PAINTWIDGET_H

