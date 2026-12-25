#include "mainwindow.h"
#include "./ui_mainwindow.h"
#include <QFileDialog>
#include <QMessageBox>
#include <QPainter>
#include <QImage>

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::MainWindow)
    , simulation(nullptr)
    , renderWidget(nullptr)
{
    ui->setupUi(this);

    simulation = new Simulation(200, 200, this);

    renderWidget = new RenderWidget(this);
    renderWidget->setSimulation(simulation);

    QHBoxLayout* mainLayout = qobject_cast<QHBoxLayout*>(ui->centralwidget->layout());
    if (mainLayout) {
        mainLayout->addWidget(renderWidget);
    }

    connect(renderWidget, &RenderWidget::cursorPositionChanged,
            this, &MainWindow::onCursorPositionChanged);

    connect(renderWidget, &RenderWidget::sourcesChanged,
            this, &MainWindow::onSourcesChanged);

    connect(ui->wave1Slider, &QSlider::valueChanged,
            this, &MainWindow::onWave1Changed);
    connect(ui->wave2Slider, &QSlider::valueChanged,
            this, &MainWindow::onWave2Changed);

    connect(ui->filter1Button, &QPushButton::clicked,
            this, &MainWindow::onFilter1Clicked);
    connect(ui->filter2Button, &QPushButton::clicked,
            this, &MainWindow::onFilter2Clicked);
    connect(ui->filter3Button, &QPushButton::clicked,
            this, &MainWindow::onFilter3Clicked);

    connect(ui->gridButton, &QPushButton::clicked,
            this, &MainWindow::onGridToggle);
    connect(ui->pauseButton, &QPushButton::clicked,
            this, &MainWindow::onPauseToggle);
    connect(ui->saveButton, &QPushButton::clicked,
            this, &MainWindow::onSaveImage);

    ui->wave1Slider->setValue(20);
    ui->wave2Slider->setValue(20);

    QPointF center = renderWidget->getSource1();
    ui->infoLabel->setText(QString("Источник 1: (%1, %2)").arg(center.x() / renderWidget->width(), 0, 'f', 2).arg(center.y() / renderWidget->height(), 0, 'f', 2));
    ui->infoLabel_2->setText(QString("Источник 2: (%1, %2)").arg(center.x() / renderWidget->width(), 0, 'f', 2).arg(center.y() / renderWidget->height(), 0, 'f', 2));
}

MainWindow::~MainWindow()
{
    delete ui;
}

void MainWindow::onWave1Changed(int value)
{
    renderWidget->setWavelength1(value);
    ui->infoLabel_3->setText(QString("Длина волны 1: %1").arg(value));
}

void MainWindow::onWave2Changed(int value)
{
    renderWidget->setWavelength2(value);
    ui->infoLabel_4->setText(QString("Длина волны 2: %1").arg(value));
}

void MainWindow::onFilter1Clicked()
{
    renderWidget->setFilter(0);
}

void MainWindow::onFilter2Clicked()
{
    renderWidget->setFilter(1);
}

void MainWindow::onFilter3Clicked()
{
    renderWidget->setFilter(2);
}

void MainWindow::onGridToggle()
{
    static bool showGrid = true;
    showGrid = !showGrid;
    renderWidget->setShowGrid(showGrid);
    ui->gridButton->setText(showGrid ? "Сетка: Выкл" : "Сетка: Вкл");
}

void MainWindow::onPauseToggle()
{
    static bool running = true;
    running = !running;
    renderWidget->setRunning(running);
    ui->pauseButton->setText(running ? "Пауза" : "Старт");
}

void MainWindow::onCursorPositionChanged(const QPointF& pos)
{
    QString text = QString("Курсор: (%1, %2)")
                       .arg(pos.x() / renderWidget->width(), 0, 'f', 2)
                       .arg(pos.y() / renderWidget->height(), 0, 'f', 2);
    ui->cursorLabel->setText(text);
}

void MainWindow::onSourcesChanged(const QPointF& s1, const QPointF& s2)
{
    ui->infoLabel->setText(QString("Источник 1: (%1, %2)").arg(s1.x() / renderWidget->width(), 0, 'f', 2).arg(s1.y() / renderWidget->height(), 0, 'f', 2));
    ui->infoLabel_2->setText(QString("Источник 2: (%1, %2)").arg(s2.x() / renderWidget->width(), 0, 'f', 2).arg(s2.y() / renderWidget->height(), 0, 'f', 2));
}

void MainWindow::onSaveImage()
{
    QString fileName = QFileDialog::getSaveFileName(this,
                                                    "Сохранить изображение", "interference.png", "PNG Files (*.png)");

    if (!fileName.isEmpty()) {
        QImage image(renderWidget->size(), QImage::Format_ARGB32);
        QPainter painter(&image);
        renderWidget->render(&painter);
        painter.end();

        if (image.save(fileName)) {
            QMessageBox::information(this, "Успех", "Изображение сохранено");
        } else {
            QMessageBox::warning(this, "Ошибка", "Не удалось сохранить изображение");
        }
    }
}
