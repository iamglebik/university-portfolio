#include "mainwindow.h"
#include <QApplication>
#include <QtWidgets>
#include <QFrame>
#include <QApplication>
#include <QWidget>
#include <QHBoxLayout>
#include <QVBoxLayout>
#include <QScrollArea>
#include <QPushButton>
#include <QColorDialog>
#include <QInputDialog>
#include <QFileDialog>
#include <QComboBox>
#include <QLabel>

int main(int argc, char *argv[])
{
    QApplication app(argc, argv);

    // Основное окно
    QWidget window;
    window.setWindowTitle("Рисование с анимацией, сохранением, загрузкой, выделением и изменением размера");

    // Главный вертикальный лейаут: основной контент + строка состояния снизу
    QVBoxLayout *vMainLayout = new QVBoxLayout(&window);

    // --- Верхняя часть: горизонтальный лейаут с левой панелью и областью холста ---
    QHBoxLayout *hLayout = new QHBoxLayout;

    // Левый раздел: панель кнопок и выпадающий список
    QWidget *buttonPanel = new QWidget;
    QVBoxLayout *buttonLayout = new QVBoxLayout(buttonPanel);

    QPushButton *btnLine = new QPushButton("Прямая");
    QPushButton *btnFreeLine = new QPushButton("Кривая");
    QPushButton *btnCircle = new QPushButton("Круг");
    QPushButton *btnRectangle = new QPushButton("Прямоугольник");
    QPushButton *btnColor = new QPushButton("Выбрать цвет (новый для рисования)");
    QPushButton *btnChangeSelectedColor = new QPushButton("Изменить цвет выделенной фигуры");
    QPushButton *btnThickness = new QPushButton("Изменить толщину");
    QPushButton *btnSave = new QPushButton("Сохранить изображение");
    QPushButton *btnLoad = new QPushButton("Загрузить изображение");
    QComboBox *comboBox = new QComboBox;
    comboBox->setEditable(false);
    comboBox->addItem("Выберите фигуру");

    buttonLayout->addWidget(btnLine);
    buttonLayout->addWidget(btnFreeLine);
    buttonLayout->addWidget(btnCircle);
    buttonLayout->addWidget(btnRectangle);
    buttonLayout->addWidget(btnColor);
    buttonLayout->addWidget(btnChangeSelectedColor);
    buttonLayout->addWidget(btnThickness);
    buttonLayout->addWidget(btnSave);
    buttonLayout->addWidget(btnLoad);
    buttonLayout->addWidget(comboBox);
    buttonLayout->addStretch();

    // Правый раздел: область рисования (холст)
    PaintWidget *paintWidget = new PaintWidget;
    // Для обработки клавиатурных событий (например, Delete) задаем политику фокуса:
    paintWidget->setFocusPolicy(Qt::StrongFocus);
    QScrollArea *scrollArea = new QScrollArea;
    scrollArea->setWidget(paintWidget);
    scrollArea->setWidgetResizable(false);  // холст имеет фиксированный размер (например, 1000×1000)
    scrollArea->setAlignment(Qt::AlignCenter);

    // Добавляем левую и правую части в горизонтальный лейаут
    hLayout->addWidget(buttonPanel);
    hLayout->addWidget(scrollArea, 1);

    // --- Нижняя часть: строка состояния ---
    QLabel *statusLabel = new QLabel("Выбранная фигура: None");
    statusLabel->setFrameStyle(QFrame::Panel | QFrame::Sunken);
    statusLabel->setMinimumHeight(20);
    // Можно задать выравнивание по левому краю:
    statusLabel->setAlignment(Qt::AlignLeft | Qt::AlignVCenter);

    // Добавляем верхнюю часть и строку состояния в главный вертикальный лейаут
    vMainLayout->addLayout(hLayout);
    vMainLayout->addWidget(statusLabel);

    // --- Подключаем кнопки и сигналы ---

    // Режимы рисования
    QObject::connect(btnLine, &QPushButton::clicked, [=]() {
        paintWidget->setDrawMode(PaintWidget::DM_Line);
    });
    QObject::connect(btnFreeLine, &QPushButton::clicked, [=]() {
        paintWidget->setDrawMode(PaintWidget::DM_FreeLine);
    });
    QObject::connect(btnCircle, &QPushButton::clicked, [=]() {
        paintWidget->setDrawMode(PaintWidget::DM_Circle);
    });
    QObject::connect(btnRectangle, &QPushButton::clicked, [=]() {
        paintWidget->setDrawMode(PaintWidget::DM_Rectangle);
    });
    // Кнопка выбора цвета для нового рисования
    QObject::connect(btnColor, &QPushButton::clicked, [&window, paintWidget]() {
        QColor color = QColorDialog::getColor(Qt::black, &window, "Выберите цвет для рисования", QColorDialog::ShowAlphaChannel);
        if(color.isValid())
            paintWidget->setPenColor(color);
    });
    // Кнопка для изменения цвета выделенной фигуры
    QObject::connect(btnChangeSelectedColor, &QPushButton::clicked, [&window, paintWidget]() {
        QColor newColor = QColorDialog::getColor(Qt::black, &window, "Измените цвет выделенной фигуры", QColorDialog::ShowAlphaChannel);
        if(newColor.isValid())
            paintWidget->changeSelectedColor(newColor);
    });
    // Кнопка изменения толщины пера
    QObject::connect(btnThickness, &QPushButton::clicked, [&window, paintWidget]() {
        bool ok = false;
        int thickness = QInputDialog::getInt(&window, "Изменить толщину пера", "Толщина пера:", 2, 1, 20, 1, &ok);
        if(ok)
            paintWidget->setPenThickness(thickness);
    });
    // Кнопка сохранения изображения
    QObject::connect(btnSave, &QPushButton::clicked, [&window, paintWidget]() {
        QString fileName = QFileDialog::getSaveFileName(&window, "Сохранить изображение", "",
                                                        "PNG Images (*.png);;JPEG Images (*.jpg *.jpeg)");
        if(!fileName.isEmpty()){
            if(!paintWidget->saveImage(fileName))
                qWarning() << "Ошибка сохранения изображения:" << fileName;
        }
    });
    // Кнопка загрузки изображения
    QObject::connect(btnLoad, &QPushButton::clicked, [&window, paintWidget]() {
        QString fileName = QFileDialog::getOpenFileName(&window, "Загрузить изображение", "",
                                                        "Image Files (*.png *.jpg *.jpeg *.bmp)");
        if(!fileName.isEmpty()){
            if(!paintWidget->loadImage(fileName))
                qWarning() << "Ошибка загрузки изображения:" << fileName;
        }
    });
    // Обновление выпадающего списка фигур
    QObject::connect(paintWidget, &PaintWidget::shapesChanged, [=]() {
        comboBox->clear();
        QStringList list = paintWidget->getShapesDescriptions();
        if(list.isEmpty())
            comboBox->addItem("Выберите фигуру");
        else
            comboBox->addItems(list);
    });
    // При выборе фигуры из выпадающего списка выделяем её и обновляем строку состояния
    QObject::connect(comboBox, QOverload<int>::of(&QComboBox::activated), [=](int index) {
        // Если первый элемент — заголовок, скорректировать индекс
        if(comboBox->itemText(0) == "Выберите фигуру")
            paintWidget->selectShape(index - 1);
        else
            paintWidget->selectShape(index);

        // Обновляем строку состояния с названием выбранной фигуры
        if(index < 0) {
            statusLabel->setText("Выбранная фигура: None");
        } else {
            QString shapeName = comboBox->currentText();
            statusLabel->setText("Выбранная фигура: " + shapeName);
        }
    });

    QObject::connect(paintWidget, &PaintWidget::shapeSelected,
                     [statusLabel](const QString &desc) {
                         statusLabel->setText("Выбранная фигура: " + desc);
                     });

    window.resize(800, 600);
    window.show();

    return app.exec();
}
