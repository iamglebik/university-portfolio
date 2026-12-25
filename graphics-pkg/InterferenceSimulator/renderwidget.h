#ifndef RENDERWIDGET_H
#define RENDERWIDGET_H

#include <QWidget>
#include <QTimer>
#include <QPointF>
#include "simulation.h"

class RenderWidget : public QWidget
{
    Q_OBJECT

public:
    explicit RenderWidget(QWidget *parent = nullptr);

    void setSimulation(Simulation* sim);

    void setSource1(const QPointF& pos);
    void setSource2(const QPointF& pos);
    void setWavelength1(float w);
    void setWavelength2(float w);
    void setFilter(int f);
    void setShowGrid(bool show);
    void setRunning(bool run);

    QPointF getSource1() const { return source1; }
    QPointF getSource2() const { return source2; }

signals:
    void cursorPositionChanged(const QPointF& pos);
    void sourcesChanged(const QPointF& s1, const QPointF& s2);

protected:
    void paintEvent(QPaintEvent *event) override;
    void mousePressEvent(QMouseEvent *event) override;
    void mouseMoveEvent(QMouseEvent *event) override;
    void mouseReleaseEvent(QMouseEvent *event) override;
    void resizeEvent(QResizeEvent *event) override;
    void keyPressEvent(QKeyEvent *event) override;

private:
    Simulation* simulation;
    QTimer animationTimer;

    QPointF source1;
    QPointF source2;
    float wavelength1;
    float wavelength2;
    int currentFilter;
    bool showGrid;
    bool isRunning;

    float phase;
    float glowPhase;

    bool draggingSource1;
    bool draggingSource2;
    QPointF cursorPos;

    void updateSimulation();
    void renderGrid(QPainter& painter);
    void renderSources(QPainter& painter);
    void renderCursor(QPainter& painter);
    void renderRays(QPainter& painter, const QPointF& center, const QColor& color);
    void renderGlow(QPainter& painter, const QPointF& center, const QColor& color);

    void moveSource1(int dx, int dy);
    void moveSource2(int dx, int dy);
    void updateSourcePositions();
};

#endif
