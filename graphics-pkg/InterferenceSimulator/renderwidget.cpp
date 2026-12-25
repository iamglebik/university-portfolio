#include "renderwidget.h"
#include <QPainter>
#include <QMouseEvent>
#include <QKeyEvent>
#include <cmath>

RenderWidget::RenderWidget(QWidget *parent)
    : QWidget(parent), simulation(nullptr),
    wavelength1(20), wavelength2(20),
    currentFilter(0), showGrid(true), isRunning(true),
    phase(0), glowPhase(0),
    draggingSource1(false), draggingSource2(false)
{
    setMouseTracking(true);
    setFocusPolicy(Qt::StrongFocus);

    animationTimer.setInterval(33);
    connect(&animationTimer, &QTimer::timeout, this, [this]() {
        if (isRunning && simulation) {
            phase += 0.02f;
            glowPhase += 0.1f;
            if (phase > 2 * M_PI) phase -= 2 * M_PI;
            if (glowPhase > 2 * M_PI) glowPhase -= 2 * M_PI;
            simulation->updatePhase(0.05f);
        }
        update();
    });
    animationTimer.start();

    source1 = QPointF(width() / 2.0, height() / 2.0);
    source2 = QPointF(width() / 2.0, height() / 2.0);
}

void RenderWidget::setSimulation(Simulation* sim)
{
    simulation = sim;
    if (simulation) {
        connect(simulation, &Simulation::dataUpdated, this, [this]() { update(); });
        updateSourcePositions();
    }
}

void RenderWidget::setSource1(const QPointF& pos)
{
    source1 = pos;
    updateSourcePositions();
}

void RenderWidget::setSource2(const QPointF& pos)
{
    source2 = pos;
    updateSourcePositions();
}

void RenderWidget::setWavelength1(float w)
{
    wavelength1 = w;
    updateSimulation();
}

void RenderWidget::setWavelength2(float w)
{
    wavelength2 = w;
    updateSimulation();
}

void RenderWidget::setFilter(int f)
{
    currentFilter = f;
    update();
}

void RenderWidget::setShowGrid(bool show)
{
    showGrid = show;
    update();
}

void RenderWidget::setRunning(bool run)
{
    isRunning = run;
}

void RenderWidget::paintEvent(QPaintEvent *event)
{
    Q_UNUSED(event);

    QPainter painter(this);
    painter.setRenderHint(QPainter::Antialiasing);

    painter.fillRect(rect(), QColor(17, 17, 17));

    if (!simulation) return;

    QImage image = simulation->getImage(currentFilter);
    painter.drawImage(rect(), image.scaled(size(), Qt::IgnoreAspectRatio, Qt::SmoothTransformation));

    if (showGrid) {
        renderGrid(painter);
    }

    renderSources(painter);
    renderCursor(painter);
}

void RenderWidget::mousePressEvent(QMouseEvent *event)
{
    QPointF pos = event->position();
    cursorPos = pos;

    float dist1 = QLineF(pos, source1).length();
    float dist2 = QLineF(pos, source2).length();

    if (dist1 < 20) {
        draggingSource1 = true;
    } else if (dist2 < 20) {
        draggingSource2 = true;
    }

    emit cursorPositionChanged(pos);
    update();
}

void RenderWidget::mouseMoveEvent(QMouseEvent *event)
{
    QPointF pos = event->position();
    cursorPos = pos;

    if (draggingSource1) {
        source1 = pos;
        updateSourcePositions();
    } else if (draggingSource2) {
        source2 = pos;
        updateSourcePositions();
    }

    emit cursorPositionChanged(pos);
    update();
}

void RenderWidget::mouseReleaseEvent(QMouseEvent *event)
{
    Q_UNUSED(event);
    draggingSource1 = false;
    draggingSource2 = false;
}

void RenderWidget::resizeEvent(QResizeEvent *event)
{
    QWidget::resizeEvent(event);
    update();
}

void RenderWidget::keyPressEvent(QKeyEvent *event)
{
    int step = 5;

    switch (event->key()) {
    case Qt::Key_W:
        moveSource1(0, -step);
        break;
    case Qt::Key_S:
        moveSource1(0, step);
        break;
    case Qt::Key_A:
        moveSource1(-step, 0);
        break;
    case Qt::Key_D:
        moveSource1(step, 0);
        break;
    case Qt::Key_Up:
        moveSource2(0, -step);
        break;
    case Qt::Key_Down:
        moveSource2(0, step);
        break;
    case Qt::Key_Left:
        moveSource2(-step, 0);
        break;
    case Qt::Key_Right:
        moveSource2(step, 0);
        break;
    default:
        QWidget::keyPressEvent(event);
        return;
    }

    updateSourcePositions();
    update();
}

void RenderWidget::moveSource1(int dx, int dy)
{
    source1.setX(qBound(10.0, source1.x() + dx, width() - 10.0));
    source1.setY(qBound(10.0, source1.y() + dy, height() - 10.0));
}

void RenderWidget::moveSource2(int dx, int dy)
{
    source2.setX(qBound(10.0, source2.x() + dx, width() - 10.0));
    source2.setY(qBound(10.0, source2.y() + dy, height() - 10.0));
}

void RenderWidget::updateSimulation()
{
    if (simulation) {
        float scaleX = simulation->getWidth() / static_cast<float>(width());
        float scaleY = simulation->getHeight() / static_cast<float>(height());

        QPointF simSource1(source1.x() * scaleX, source1.y() * scaleY);
        QPointF simSource2(source2.x() * scaleX, source2.y() * scaleY);

        simulation->calculate(simSource1, simSource2, wavelength1, wavelength2);
    }
}

void RenderWidget::updateSourcePositions()
{
    updateSimulation();
    emit sourcesChanged(source1, source2);
}

void RenderWidget::renderGrid(QPainter& painter)
{
    painter.setPen(QPen(QColor(255, 255, 255, 50), 1));

    float stepX = width() / 10.0f;
    float stepY = height() / 10.0f;

    for (int i = 0; i <= 10; ++i) {
        painter.drawLine(i * stepX, 0, i * stepX, height());
        painter.drawLine(0, i * stepY, width(), i * stepY);
    }
}

void RenderWidget::renderSources(QPainter& painter)
{
    QColor source1Color(76, 3, 31);
    QColor source2Color(179, 252, 224);

    renderGlow(painter, source1, source1Color);
    renderGlow(painter, source2, source2Color);

    renderRays(painter, source1, QColor(source1Color.red(), source1Color.green(), source1Color.blue(), 100));
    renderRays(painter, source2, QColor(source2Color.red(), source2Color.green(), source2Color.blue(), 100));

    painter.setBrush(source1Color);
    painter.setPen(Qt::NoPen);
    painter.drawEllipse(source1, 10, 10);

    painter.setBrush(source2Color);
    painter.drawEllipse(source2, 10, 10);
}

void RenderWidget::renderCursor(QPainter& painter)
{
    painter.setBrush(QColor(255, 255, 0));
    painter.setPen(Qt::NoPen);
    painter.drawEllipse(cursorPos, 5, 5);
}

void RenderWidget::renderRays(QPainter& painter, const QPointF& center, const QColor& color)
{
    painter.setPen(QPen(color, 1));

    int numRays = 12;
    for (int i = 0; i < numRays; ++i) {
        float angle = 2 * M_PI / numRays * i + phase;
        QPointF end(center.x() + std::cos(angle) * width(),
                    center.y() + std::sin(angle) * height());
        painter.drawLine(center, end);
    }
}

void RenderWidget::renderGlow(QPainter& painter, const QPointF& center, const QColor& color)
{
    float intensity = 0.4f + 0.3f * std::sin(glowPhase);
    QColor glowColor = color;
    glowColor.setAlphaF(intensity);

    QRadialGradient gradient(center, 50);
    gradient.setColorAt(0, glowColor);
    gradient.setColorAt(1, Qt::transparent);

    painter.setBrush(gradient);
    painter.setPen(Qt::NoPen);
    painter.drawEllipse(center, 50, 50);
}
