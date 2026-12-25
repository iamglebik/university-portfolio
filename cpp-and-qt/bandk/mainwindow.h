#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>
#include <map>
#include <QDialog>
#include <QLineEdit>

QT_BEGIN_NAMESPACE
namespace Ui {
class MainWindow;
}
QT_END_NAMESPACE

class MainWindow : public QMainWindow
{
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private slots:
    void on_pushButton_clicked();

    void on_pushButton_3_clicked();

    void on_pushButton_2_clicked();

private:
    Ui::MainWindow *ui;
    int a;
    int popytki = 0;
    std::multimap<int, std::string> mp;
};



class Record : public QWidget{
public:
    Record(QWidget* parent = nullptr): QWidget(parent){
        resize(300, 200);
        setWindowTitle("Records");
    }
};


class ModalWindow : public QDialog {
    Q_OBJECT
public:
    ModalWindow(QWidget *parent = nullptr);
    QString name;
private:
    QLineEdit* le;

private slots:
    void on_OK_clicked();
};
#endif // MAINWINDOW_H
