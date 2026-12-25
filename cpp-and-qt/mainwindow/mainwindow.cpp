#include "mainwindow.h"
#include "ui_mainwindow.h"

#include <QPainter>
#include <QPen>
#include <QPalette>
#include <QPainterPathStroker>
#include <QtMath>

// Конструктор: задаём фон и фиксированный размер холста
PaintWidget::PaintWidget(QWidget *parent)
    : QWidget(parent),
    drawing(false),
    currentMode(DM_Line),
    m_penColor(Qt::black),
    m_thickness(2),
    m_selectedShapeIndex(-1),
    m_dragging(false),
    m_resizing(false),
    m_animation(nullptr)
{

    setFocusPolicy(Qt::StrongFocus);


    setAutoFillBackground(true);
    QPalette pal = palette();
    pal.setColor(QPalette::Window, Qt::white);
    setPalette(pal);
    setFixedSize(m_logicalSize);
}

void PaintWidget::setDrawMode(DrawMode mode) {
    currentMode = mode;
    clearSelection();
}

void PaintWidget::setPenColor(const QColor &color) {
    m_penColor = color;
    update();
}

void PaintWidget::setPenThickness(int thickness) {
    m_thickness = thickness;
    update();
}

bool PaintWidget::saveImage(const QString &fileName) {
    QImage image(m_logicalSize, QImage::Format_ARGB32);
    image.fill(Qt::white);
    QPainter painter(&image);
    painter.setRenderHint(QPainter::Antialiasing, true);
    if (!m_background.isNull())
        painter.drawImage(0, 0, m_background.scaled(m_logicalSize));
    for (const Shape &s : qAsConst(shapes)) {
        painter.save();
        if (!qFuzzyCompare(s.rotation, 0.0)) {
            QRectF bbox;
            if (s.mode == DM_FreeLine)
                bbox = s.path.boundingRect();
            else if (s.mode == DM_Line)
                bbox = QRectF(s.start, s.end).normalized();
            else if (s.mode == DM_Rectangle)
                bbox = QRectF(s.start, s.end).normalized();
            else if (s.mode == DM_Circle) {
                QRectF r = QRectF(s.start, s.end).normalized();
                qreal side = qMin(r.width(), r.height());
                bbox = QRectF(r.topLeft(), QSizeF(side, side));
            }
            QPointF center = bbox.center();
            painter.translate(center);
            painter.rotate(s.rotation);
            painter.translate(-center);
        }
        QPen pen(s.color, s.thickness);
        painter.setPen(pen);
        painter.setBrush(Qt::NoBrush);
        switch (s.mode) {
        case DM_Line:
            painter.drawLine(s.start, s.end);
            break;
        case DM_FreeLine:
            painter.drawPath(s.path);
            break;
        case DM_Rectangle:
            painter.drawRect(QRectF(s.start, s.end).normalized());
            break;
        case DM_Circle: {
            QRectF r = QRectF(s.start, s.end).normalized();
            qreal side = qMin(r.width(), r.height());
            QRectF sq(r.topLeft(), QSizeF(side, side));
            painter.drawEllipse(sq);
            break;
        }
        }
        painter.restore();
    }
    painter.end();
    return image.save(fileName);
}

bool PaintWidget::loadImage(const QString &fileName) {
    QImage image;
    if (image.load(fileName)) {
        m_background = image;
        shapes.clear();
        m_selectedShapeIndex = -1;
        emit shapesChanged();
        update();
        return true;
    }
    return false;
}

QStringList PaintWidget::getShapesDescriptions() const {
    QStringList list;
    for (int i = 0; i < shapes.size(); ++i) {
        const Shape &s = shapes[i];
        QString desc;
        switch (s.mode) {
        case DM_Line: desc = "Прямая"; break;
        case DM_FreeLine: desc = "Кривая"; break;
        case DM_Rectangle: desc = "Прямоугольник"; break;
        case DM_Circle: desc = "Круг"; break;
        }
        list << QString("%1 #%2").arg(desc).arg(i);
    }
    return list;
}

void PaintWidget::selectShape(int index) {
    if (index >= 0 && index < shapes.size())
        m_selectedShapeIndex = index;
    else
        m_selectedShapeIndex = -1;
    update();
    // Отправляем сигнал с описанием выбранной фигуры
    if (m_selectedShapeIndex == -1)
        emit shapeSelected("None");
    else {
        QStringList descs = getShapesDescriptions();
        if (!descs.isEmpty() && m_selectedShapeIndex < descs.size())
            emit shapeSelected(descs[m_selectedShapeIndex]);
    }
}


void PaintWidget::clearSelection() {
    m_selectedShapeIndex = -1;
    update();
}


void PaintWidget::changeSelectedColor(const QColor &color) {
    if (m_selectedShapeIndex != -1 && m_selectedShapeIndex < shapes.size()) {
        shapes[m_selectedShapeIndex].color = color;
        update();
        emit shapesChanged(); // оповещаем, что список фигур может измениться (если цвет отображается в списке)
    }
}

bool PaintWidget::hitTest(const Shape &s, const QPointF &pt) const {
    if (s.mode == DM_Rectangle || s.mode == DM_Circle) {
        QRectF rect;
        if (s.mode == DM_Rectangle)
            rect = QRectF(s.start, s.end).normalized();
        else {
            QRectF r = QRectF(s.start, s.end).normalized();
            qreal side = qMin(r.width(), r.height());
            rect = QRectF(r.topLeft(), QSizeF(side, side));
        }
        QPointF center = rect.center();
        QTransform transform;
        transform.translate(center.x(), center.y());
        transform.rotate(s.rotation);
        transform.translate(-center.x(), -center.y());
        QPainterPath path;
        if (s.mode == DM_Rectangle)
            path.addRect(rect);
        else
            path.addEllipse(rect);
        return transform.map(path).contains(pt);
    } else if (s.mode == DM_Line) {
        QLineF line(s.start, s.end);
        qreal len = line.length();
        if (qFuzzyCompare(len, 0.0))
            return QLineF(s.start, pt).length() < 5.0;
        qreal t = ((pt.x() - s.start.x()) * (s.end.x() - s.start.x()) +
                   (pt.y() - s.start.y()) * (s.end.y() - s.start.y())) / (len * len);
        if (t < 0.0)
            return QLineF(s.start, pt).length() < 5.0;
        else if (t > 1.0)
            return QLineF(s.end, pt).length() < 5.0;
        QPointF projection(s.start.x() + t * (s.end.x() - s.start.x()),
                           s.start.y() + t * (s.end.y() - s.start.y()));
        return QLineF(projection, pt).length() < 5.0;
    }
    else if (s.mode == DM_FreeLine) {
        QPainterPathStroker stroker;
        stroker.setWidth(s.thickness + 5);
        QPainterPath stroke = stroker.createStroke(s.path);
        return stroke.contains(pt);
    }
    return false;
}

// Новый метод для запуска анимации (код как прежде, не повторяем его полностью)
// …

void PaintWidget::animateShape(int index) {
    // (Как в предыдущем примере – см. предыдущий код)
    // Этот метод остался без изменений из предыдущей версии выше
    // Он отвечает за анимацию по правому клику.
    if (index < 0 || index >= shapes.size())
        return;
    if (m_animation) {
        m_animation->stop();
        m_animation->deleteLater();
        m_animation = nullptr;
    }
    double origRotation = shapes[index].rotation;
    QPainterPath origPath = shapes[index].path;
    QColor origColor = shapes[index].color;
    m_animation = new QTimeLine(1000, this);
    m_animation->setFrameRange(0, 100);
    connect(m_animation, &QTimeLine::valueChanged, this,
            [this, index, origRotation, origPath, origColor](qreal value) {
                if (index < 0 || index >= shapes.size())
                    return;
                Shape &s = shapes[index];
                switch (s.mode) {
                case DM_Rectangle:
                    s.rotation = origRotation + 90 * value;
                    break;
                case DM_Line:
                    s.rotation = origRotation + 360 * value;
                    break;
                case DM_FreeLine:
                    if (!origPath.isEmpty()) {
                        qreal factor = 1.0 - 0.5 * value;
                        QRectF bbox = origPath.boundingRect();
                        QPointF center = bbox.center();
                        QTransform tr;
                        tr.translate(center.x(), center.y());
                        tr.scale(factor, factor);
                        tr.translate(-center.x(), -center.y());
                        s.path = tr.map(origPath);
                    }
                    break;
                case DM_Circle: {
                    int r = origColor.red() + int((255 - origColor.red()) * value);
                    int g = int(origColor.green() * (1 - value));
                    int b = int(origColor.blue() * (1 - value));
                    s.color = QColor(r, g, b, 255);
                    break;
                }
                }
                update();
            }
            );
    connect(m_animation, &QTimeLine::finished, this, [this, index, origRotation]() {
        if (index < 0 || index >= shapes.size())
            return;
        Shape &s = shapes[index];
        if (s.mode == DM_Rectangle || s.mode == DM_Line) {
            QRectF rect = QRectF(s.start, s.end).normalized();
            QPointF center = rect.center();
            QTransform tr;
            tr.translate(center.x(), center.y());
            tr.rotate(s.rotation);
            tr.translate(-center.x(), -center.y());
            s.start = tr.map(s.start);
            s.end = tr.map(s.end);
            s.rotation = 0;
        }
        if (m_animation) {
            m_animation->deleteLater();
            m_animation = nullptr;
        }
        update();
    }
            );
    m_animation->start();
}

// --- Режим изменения размера выделенной фигуры ---


// Вводим новые переменные для resize (не забудьте их объявить в private в paintwidget.h):
// bool m_resizing;
// QPointF m_resizeStartPos;
// QPointF m_origStart, m_origEnd;
// QPainterPath m_origPath;

void PaintWidget::mousePressEvent(QMouseEvent *event) {
    QPointF pos = event->pos();
    // Если правая кнопка – запускаем анимацию (оставляем как есть)
    if (event->button() == Qt::RightButton) {
        int foundIndex = -1;
        for (int i = shapes.size() - 1; i >= 0; --i) {
            if (hitTest(shapes[i], pos)) {
                foundIndex = i;
                break;
            }
        }
        if (foundIndex != -1) {
            animateShape(foundIndex);
            return;
        }
    }
    // Если левая кнопка
    if (event->button() == Qt::LeftButton) {
        // Если нажата клавиша Shift – режим изменения размера
        if ((event->modifiers() & Qt::ShiftModifier) && m_selectedShapeIndex != -1 && hitTest(shapes[m_selectedShapeIndex], pos)) {
            m_resizing = true;
            m_resizeStartPos = pos;
            m_origStart = shapes[m_selectedShapeIndex].start;
            m_origEnd = shapes[m_selectedShapeIndex].end;
            if (shapes[m_selectedShapeIndex].mode == DM_FreeLine)
                m_origPath = shapes[m_selectedShapeIndex].path;
            return;
        }
        // Ищем фигуру под курсором для выделения (начиная с верхней)
        int foundIndex = -1;
        for (int i = shapes.size() - 1; i >= 0; --i) {
            if (hitTest(shapes[i], pos)) {
                foundIndex = i;
                break;
            }
        }
        if(foundIndex != -1) {
            // Вместо прямого присвоения используем метод selectShape()
            selectShape(foundIndex);
            m_dragging = true;
            m_lastMousePos = pos;
            return;
        } else {
            clearSelection();
        }
        // Если ни одна фигура не обнаружена – начинаем создание новой фигуры
        drawing = true;
        currentShape.mode = currentMode;
        currentShape.start = pos;
        currentShape.end = pos;
        currentShape.path = QPainterPath();
        currentShape.color = m_penColor;
        currentShape.thickness = m_thickness;
        currentShape.rotation = 0;
        if (currentMode == DM_FreeLine)
            currentShape.path.moveTo(pos);
        update();
    }
}


void PaintWidget::mouseMoveEvent(QMouseEvent *event) {
    QPointF pos = event->pos();
    if (m_resizing && m_selectedShapeIndex != -1) {
        // Вычисляем коэффициент масштабирования по горизонтали
        QRectF origRect = QRectF(m_origStart, m_origEnd).normalized();
        qreal origWidth = origRect.width();
        if (origWidth < 1.0) origWidth = 1.0; // во избежание деления на ноль
        qreal deltaX = pos.x() - m_resizeStartPos.x();
        qreal factor = (origWidth + deltaX) / origWidth;
        // Изменяем положение относительно центра
        QPointF center = origRect.center();
        if (shapes[m_selectedShapeIndex].mode != DM_FreeLine) {
            QPointF newStart = center + (m_origStart - center) * factor;
            QPointF newEnd   = center + (m_origEnd - center) * factor;
            shapes[m_selectedShapeIndex].start = newStart;
            shapes[m_selectedShapeIndex].end = newEnd;
        } else {
            // Для кривой масштабируем путь
            QRectF pathRect = m_origPath.boundingRect();
            QPointF pathCenter = pathRect.center();
            QTransform tr;
            tr.translate(pathCenter.x(), pathCenter.y());
            tr.scale(factor, factor);
            tr.translate(-pathCenter.x(), -pathCenter.y());
            shapes[m_selectedShapeIndex].path = tr.map(m_origPath);
        }
        update();
        return;
    }
    if (m_dragging && m_selectedShapeIndex != -1) {
        QPointF delta = pos - m_lastMousePos;
        shapes[m_selectedShapeIndex].start += delta;
        shapes[m_selectedShapeIndex].end += delta;
        if (shapes[m_selectedShapeIndex].mode == DM_FreeLine)
            shapes[m_selectedShapeIndex].path = shapes[m_selectedShapeIndex].path.translated(delta);
        m_lastMousePos = pos;
        update();
        return;
    }
    if (drawing) {
        if (currentMode == DM_FreeLine)
            currentShape.path.lineTo(pos);
        else
            currentShape.end = pos;
        update();
    }
}

void PaintWidget::mouseReleaseEvent(QMouseEvent *event) {
    if (m_resizing && event->button() == Qt::LeftButton) {
        m_resizing = false;
        update();
        return;
    }
    if (m_dragging && event->button() == Qt::LeftButton) {
        m_dragging = false;
        update();
        return;
    }
    if (drawing && event->button() == Qt::LeftButton) {
        if (currentMode != DM_FreeLine)
            currentShape.end = event->pos();
        shapes.push_back(currentShape);
        drawing = false;
        emit shapesChanged();
        update();
    }
}

void PaintWidget::keyPressEvent(QKeyEvent *event) {

    if (event->key() == Qt::Key_Delete && m_selectedShapeIndex != -1) {            // Удаление выделенной фигуры
        shapes.remove(m_selectedShapeIndex);
        m_selectedShapeIndex = -1;
        emit shapesChanged();  // Сигнал для обновления внешних виджетов (например, QComboBox)
        update();              // Перерисовка холста
    } else {
        QWidget::keyPressEvent(event);
    }

}

void PaintWidget::wheelEvent(QWheelEvent *event) {
    if (m_selectedShapeIndex != -1) {
        int delta = event->angleDelta().y();
        double angleDelta = (delta / 120.0) * 5;
        shapes[m_selectedShapeIndex].rotation += angleDelta;
        update();
        event->accept();
    } else {
        QWidget::wheelEvent(event);
    }
}

void PaintWidget::paintEvent(QPaintEvent *event) {
    Q_UNUSED(event);
    QPainter painter(this);
    painter.setRenderHint(QPainter::Antialiasing, true);

    if (!m_background.isNull())
        painter.drawImage(0, 0, m_background.scaled(m_logicalSize));

    for (int i = 0; i < shapes.size(); ++i) {
        const Shape &s = shapes[i];
        painter.save();
        if (!qFuzzyCompare(s.rotation, 0.0)) {
            QRectF bbox;
            if (s.mode == DM_FreeLine)
                bbox = s.path.boundingRect();
            else if (s.mode == DM_Line)
                bbox = QRectF(s.start, s.end).normalized();
            else if (s.mode == DM_Rectangle)
                bbox = QRectF(s.start, s.end).normalized();
            else if (s.mode == DM_Circle) {
                QRectF r = QRectF(s.start, s.end).normalized();
                qreal side = qMin(r.width(), r.height());
                bbox = QRectF(r.topLeft(), QSizeF(side, side));
            }
            QPointF center = bbox.center();
            painter.translate(center);
            painter.rotate(s.rotation);
            painter.translate(-center);
        }
        QPen pen(s.color, s.thickness);
        painter.setPen(pen);
        painter.setBrush(Qt::NoBrush);
        switch (s.mode) {
        case DM_Line:
            painter.drawLine(s.start, s.end);
            break;
        case DM_FreeLine:
            painter.drawPath(s.path);
            break;
        case DM_Rectangle:
            painter.drawRect(QRectF(s.start, s.end).normalized());
            break;
        case DM_Circle: {
            QRectF r = QRectF(s.start, s.end).normalized();
            qreal side = qMin(r.width(), r.height());
            QRectF sq(r.topLeft(), QSizeF(side, side));
            painter.drawEllipse(sq);
            break;
        }
        }
        if (i == m_selectedShapeIndex) {
            QPen highlightPen(Qt::red, s.thickness, Qt::DashLine);
            painter.setPen(highlightPen);
            QRectF bbox;
            if (s.mode == DM_FreeLine)
                bbox = s.path.boundingRect();
            else if (s.mode == DM_Line)
                bbox = QRectF(s.start, s.end).normalized();
            else if (s.mode == DM_Rectangle)
                bbox = QRectF(s.start, s.end).normalized();
            else if (s.mode == DM_Circle) {
                QRectF r = QRectF(s.start, s.end).normalized();
                qreal side = qMin(r.width(), r.height());
                bbox = QRectF(r.topLeft(), QSizeF(side, side));
            }
            painter.drawRect(bbox);
        }
        painter.restore();
    }
    if (drawing) {
        QPen pen(m_penColor, m_thickness);
        painter.setPen(pen);
        painter.setBrush(Qt::NoBrush);
        if (currentMode == DM_Line)
            painter.drawLine(currentShape.start, currentShape.end);
        else if (currentMode == DM_FreeLine)
            painter.drawPath(currentShape.path);
        else if (currentMode == DM_Rectangle)
            painter.drawRect(QRectF(currentShape.start, currentShape.end).normalized());
        else if (currentMode == DM_Circle) {
            QRectF r = QRectF(currentShape.start, currentShape.end).normalized();
            qreal side = qMin(r.width(), r.height());
            QRectF sq(r.topLeft(), QSizeF(side, side));
            painter.drawEllipse(sq);
        }
    }
}
