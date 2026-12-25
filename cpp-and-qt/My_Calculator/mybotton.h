#ifndef MYBOTTON_H
#define MYBOTTON_H

#include <QToolButton>

class mybotton : QToolButton
{
    Q_OBJECT
public:
    explicit mybotton(const QString& text, QWidget *parent = nullptr);
};

#endif // MYBOTTON_H
