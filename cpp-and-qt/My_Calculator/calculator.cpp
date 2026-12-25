#include "calculator.h"

#include <QGridLayout>

#include <QToolButton>

#include "mybotton.h"

Calculator::Calculator() {
    m_display_up   = new QLineEdit();
    m_display_down = new QLineEdit();
    m_sign         = new QLabel();
    QGridLayout* mainLayout = new QGridLayout();

    mainLayout->setSizeConstraint(QLayout::SetFixedSize);

    m_display_up->setReadOnly(true);
    m_display_down->setReadOnly(true);

    m_display_up->setAlignment(Qt::AlignRight);
    m_display_down->setAlignment(Qt::AlignRight);

    m_display_up->setMaxLength(15);
    m_display_down->setMaxLength(15);

    QFont font = m_display_up->font();
    font.setPointSize(font.pointSize() + 8);
    m_display_up->setFont(font);
    m_display_down->setFont(font);

    mybotton* dig1 = new mybotton("1");


    mainLayout->addWidget(dig1, 3, 0, 6, 1);


    mainLayout->addWidget(m_display_up,   0, 0, 6, 1);
    mainLayout->addWidget(m_sign,         1, 5, 1, 1);
    mainLayout->addWidget(m_display_down, 2, 0, 6, 1);
    setLayout(mainLayout);
    setWindowTitle("Calculator");
}
