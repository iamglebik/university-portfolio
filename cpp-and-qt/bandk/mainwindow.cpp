#include "mainwindow.h"
#include "ui_mainwindow.h"
#include <ctime>
#include <algorithm>
#include <fstream>
#include <map>
#include <string>
#include <iostream>
#include <QVBoxLayout>
#include <QHBoxLayout>
#include <QPushButton>
#include <QLabel>
#include <QLineEdit>


ModalWindow::ModalWindow(QWidget *parent) : QDialog(parent) {
    name = "";
    setWindowTitle("Input");

    QHBoxLayout *first = new QHBoxLayout;
    QHBoxLayout *second = new QHBoxLayout;
    QHBoxLayout *third = new QHBoxLayout;

    QLabel* lb = new QLabel("Name:");
    le = new QLineEdit();
    QPushButton* ok = new QPushButton("OK");
    QPushButton* canc = new QPushButton("Cancel");

    first->addWidget(lb);
    second->addWidget(le);
    third->addWidget(ok);
    third->addWidget(canc);

    QVBoxLayout* v = new QVBoxLayout;

    v->addLayout(first);
    v->addLayout(second);
    v->addLayout(third);

    setLayout(v);

    resize(200, 150);


    connect(canc, SIGNAL(clicked()), this, SLOT(accept()));
    connect(ok, SIGNAL(clicked()), this, SLOT(on_OK_clicked()));
}

void ModalWindow::on_OK_clicked(){
    name = this->le->text();
    accept();
}

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::MainWindow)
{
    ui->setupUi(this);

    ui->pushButton_3->setEnabled(false);
    ui->Table->setEditTriggers(QAbstractItemView::NoEditTriggers);
    ui->Table->horizontalHeader()->setSectionResizeMode(QHeaderView::Stretch);
    ui->lineEdit->setValidator(new QIntValidator(0, 9999, this));


    std::ifstream file("records.txt");
    if (!file.is_open()) {
        std::cout << "Error! File is not found" << std::endl;
        return;
    }

    std::string line;
    int end_of_number;

    while (std::getline(file, line)) {
        end_of_number = line.find(";");
        mp.insert({std::stoi(line.substr(0, end_of_number)), line.substr(end_of_number+1)});
    }
}

MainWindow::~MainWindow()
{
    delete ui;
}

void MainWindow::on_pushButton_clicked()
{

    ui->pushButton_3->setEnabled(true);
    ui->lineEdit->setText("");
    ui->Table->setRowCount(0);

    popytki = 0;
    int f, b, c, d;


    f = std::rand()%10;
    b = f;
    c = f;
    d = f;

    while(b == f){
        b = std::rand()%10;
    }
    while(c == f || c == b){
        c = std::rand()%10;
    }
    while(d == f || d == b || d == c){
        d = std::rand()%9+1;
    }

    a = d*1000+c*100+b*10+f;

    ui->label->setText(QString::number(a)+"game is playing");
    ui->label->setText("game is playing");
}


void MainWindow::on_pushButton_3_clicked()
{
    QString text = ui->lineEdit->text();

    if(a == text.toInt()){
        popytki++;
        ui->label->setText("YOU WiN, popytki: " + QString::number(popytki));

        int Row_count = ui->Table->rowCount();
        ui->Table->insertRow(Row_count);

        ui->Table->setItem(Row_count, 0, new QTableWidgetItem(QString::number(a)));
        ui->Table->setItem(Row_count, 1, new QTableWidgetItem("YOU WIN!!!"));
        ui->label->setText("game is over");

        ui->pushButton_3->setEnabled(false);


        auto it = mp.end();
        if(!mp.empty()){
            it--;
        }


        if( it->first > popytki || mp.size()<10 ){

            ModalWindow *mw = new ModalWindow(this);
            mw->setModal(true);
            mw->exec();

            if(mw->name == ""){return;}

            mp.insert({popytki, mw->name.toStdString()});


            std::ofstream file2("records.txt", std::ios::out);

            if(mp.size()>10){
                mp.erase(it->first);
            }

            it = mp.begin();
            for(;it!=mp.end(); it++){
                file2<<it->first<<";"<<it->second<<"\n";
            }

            file2.close();
        }


        return;
    }



    if(text.isEmpty()){
        ui->label->setText("It cannot be empty!!!");
        return;
    }


    bool flag = true;

    text.toInt(&flag);

    if(!flag){
        ui->label->setText("It could be number!!");
        return;
    }

    int d = text.toInt();

    if(d>9999 ||d<1000){
        ui->label->setText("number could be between 1000 and 9999");
        return;
    }

    int byki = 0, cows = 0;


    int arr[4];
    int f = d;
    int b = a;
    int arr_a[4];
    for(int i = 0; i<4; i++){
        arr_a[i] = b%10;
        b/=10;

        arr[i] = f%10;
        f/=10;
    }


    for(int i = 0; i<3; i++){
        for(int j = i+1; j<4; j++){
            if(arr[i] == arr[j]){
                ui->label->setText("It cannot be the same numbers!!");
                return;
            }
        }
    }

    for(int i = 0; i<4; i++){
        for(int j = 0; j<4; j++){
            if(i == j && arr[i] == arr_a[j]){
                byki++;
                break;
            }else if(arr[i] == arr_a[j]&& i!= j){
                cows++;
                break;
            }
        }
    }

    popytki++;
    QString curr_text = ui->label->text();
    QString text_new = QString::number(d)+";  BYKI: "+QString::number(byki)+", COWS: "+QString::number(cows);

    int Row_count = ui->Table->rowCount();
    ui->Table->insertRow(Row_count);

    ui->Table->setItem(Row_count, 0, new QTableWidgetItem(QString::number(d)));
    ui->Table->setItem(Row_count, 1, new QTableWidgetItem("BYKI: "+QString::number(byki)+", COWS: "+QString::number(cows)));

    ui->label->setText(text_new);

}


void MainWindow::on_pushButton_2_clicked()
{
    Record* r = new Record();
    r->setAttribute(Qt::WA_DeleteOnClose);


    QTableWidget* table = new QTableWidget(0, 2, r);
    table->setEditTriggers(QAbstractItemView::NoEditTriggers);

    table->setHorizontalHeaderLabels({"Попытки", "Имя"});
    table->horizontalHeader()->setSectionResizeMode(QHeaderView::Stretch);
    auto it = mp.begin();


    for(int i = 0; it!=mp.end(); it++, i++){
        table->insertRow(i);
        table->setItem(i, 0, new QTableWidgetItem(QString::number(it->first)));
        table->setItem(i, 1, new QTableWidgetItem(QString::fromStdString(it->second)));
    }



    QVBoxLayout *layout = new QVBoxLayout(r);

    layout->addWidget(table);

    r->setLayout(layout);

    r->show();
}
