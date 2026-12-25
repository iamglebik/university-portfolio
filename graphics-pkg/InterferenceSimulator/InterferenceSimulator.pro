QT += core gui widgets

greaterThan(QT_MAJOR_VERSION, 4): QT += widgets

CONFIG += c++17

SOURCES += \
    main.cpp \
    mainwindow.cpp \
    simulation.cpp \
    renderwidget.cpp

HEADERS += \
    mainwindow.h \
    simulation.h \
    renderwidget.h

FORMS += \
    mainwindow.ui

RESOURCES +=
