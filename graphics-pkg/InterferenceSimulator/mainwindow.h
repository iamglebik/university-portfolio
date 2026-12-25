#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>
#include "simulation.h"
#include "renderwidget.h"

QT_BEGIN_NAMESPACE
namespace Ui { class MainWindow; }
QT_END_NAMESPACE

class MainWindow : public QMainWindow
{
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private slots:
    void onWave1Changed(int value);
    void onWave2Changed(int value);
    void onFilter1Clicked();
    void onFilter2Clicked();
    void onFilter3Clicked();
    void onGridToggle();
    void onPauseToggle();
    void onCursorPositionChanged(const QPointF& pos);
    void onSourcesChanged(const QPointF& s1, const QPointF& s2);
    void onSaveImage();

private:
    Ui::MainWindow *ui;
    Simulation* simulation;
    RenderWidget* renderWidget;
};
#endif
