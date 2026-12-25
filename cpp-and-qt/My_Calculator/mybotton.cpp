#include "mybotton.h"

mybotton::mybotton(const QString &text, QWidget *parent) :
    QToolButton(parent){
    setText(text);
    setSizePolicy(QSizePolicy::Expanding, QSizePolicy::Preferred);
}
