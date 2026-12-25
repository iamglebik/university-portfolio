#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>
#include <QWidget>
#include <QGridLayout>
#include <QPushButton>
#include <QLabel>
#include <QMessageBox>
#include <QVector>
#include <QTimer>
#include <QRandomGenerator>

class TicTacToe : public QWidget {
    Q_OBJECT

public:
    explicit TicTacToe(int gridSize = 3, bool vsComputer = true, QWidget *parent = nullptr);

private slots:
    void handleButtonClick();
    void handleClearClick();

private:
    int gridSize;
    bool vsComputer;
    int currentPlayer;
    QVector<QPushButton*> buttons;
    QLabel *statusLabel;

    void setupUI();
    void makeMove(QPushButton *button);
    void makeComputerMove();
    bool checkWin();
    bool checkDraw();
    void gameOver(int winner);
    void clearBoard();
    void switchPlayer();
};

class MainWindow : public QMainWindow {
    Q_OBJECT

public:
    explicit MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private:
    TicTacToe *game;
};

#endif // MAINWINDOW_H
