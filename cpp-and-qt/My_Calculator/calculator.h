#ifndef CALCULATOR_H
#define CALCULATOR_H

#include <QWidget>
#include <QLineEdit>
#include <QLabel>

class Calculator : public QWidget
{
    Q_OBJECT
public:
    Calculator();
private:
    double m_sum_in_memory;

    QString m_pending_operation;

    QLineEdit* m_display_up;
    QLineEdit* m_display_down;
    QLabel*    m_sign;
};

#endif // CALCULATOR_H
