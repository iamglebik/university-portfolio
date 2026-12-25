#include "mainwindow.h"
#include <QFont>

TicTacToe::TicTacToe(int gridSize, bool vsComputer, QWidget *parent)
    : QWidget(parent), gridSize(gridSize), vsComputer(vsComputer), currentPlayer(1) {
    setupUI();
}

void TicTacToe::setupUI() {
    QGridLayout *gridLayout = new QGridLayout(this);
    gridLayout->setSpacing(5);

    for (int row = 0; row < gridSize; ++row) {
        for (int col = 0; col < gridSize; ++col) {
            QPushButton *button = new QPushButton();
            button->setSizePolicy(QSizePolicy::Expanding, QSizePolicy::Expanding);
            button->setFont(QFont("Arial", 24));
            gridLayout->addWidget(button, row, col);
            buttons.append(button);
            connect(button, &QPushButton::clicked, this, &TicTacToe::handleButtonClick);
        }
    }

    statusLabel = new QLabel(currentPlayer == 1 ? "Player 1 (X)" : "Player 2 (O)");
    statusLabel->setAlignment(Qt::AlignCenter);
    statusLabel->setFont(QFont("Arial", 16));
    gridLayout->addWidget(statusLabel, gridSize, 0, 1, gridSize);

    QPushButton *clearButton = new QPushButton("Clear");
    clearButton->setFont(QFont("Arial", 14));
    gridLayout->addWidget(clearButton, gridSize + 1, 0, 1, gridSize);
    connect(clearButton, &QPushButton::clicked, this, &TicTacToe::handleClearClick);

    setLayout(gridLayout);
    setWindowTitle("Tic Tac Toe");
}

void TicTacToe::handleButtonClick() {
    QPushButton *button = qobject_cast<QPushButton*>(sender());
    if (button && button->text().isEmpty()) {
        makeMove(button);

        if (checkWin()) {
            gameOver(currentPlayer);
            return;
        }

        if (checkDraw()) {
            gameOver(0);
            return;
        }

        switchPlayer();

        if (vsComputer && currentPlayer == 2) {
            QTimer::singleShot(500, this, &TicTacToe::makeComputerMove);
        }
    }
}

void TicTacToe::handleClearClick() {
    clearBoard();
    currentPlayer = 1;
    statusLabel->setText("Player 1 (X)");
}

// Реализации остальных методов TicTacToe
void TicTacToe::makeMove(QPushButton *button) {
    button->setText(currentPlayer == 1 ? "X" : "O");
    button->setEnabled(false);
}

void TicTacToe::makeComputerMove() {
    QVector<QPushButton*> emptyButtons;
    for (QPushButton *button : buttons) {
        if (button->text().isEmpty()) {
            emptyButtons.append(button);
        }
    }

    if (!emptyButtons.isEmpty()) {
        int index = QRandomGenerator::global()->bounded(emptyButtons.size());
        makeMove(emptyButtons[index]);

        if (checkWin()) {
            gameOver(currentPlayer);
            return;
        }

        if (checkDraw()) {
            gameOver(0);
            return;
        }

        switchPlayer();
    }
}

bool TicTacToe::checkWin() {
    QString symbol = currentPlayer == 1 ? "X" : "O";

    // Check rows
    for (int row = 0; row < gridSize; ++row) {
        bool win = true;
        for (int col = 0; col < gridSize; ++col) {
            if (buttons[row * gridSize + col]->text() != symbol) {
                win = false;
                break;
            }
        }
        if (win) return true;
    }

    // Check columns
    for (int col = 0; col < gridSize; ++col) {
        bool win = true;
        for (int row = 0; row < gridSize; ++row) {
            if (buttons[row * gridSize + col]->text() != symbol) {
                win = false;
                break;
            }
        }
        if (win) return true;
    }

    // Check diagonals
    bool win = true;
    for (int i = 0; i < gridSize; ++i) {
        if (buttons[i * gridSize + i]->text() != symbol) {
            win = false;
            break;
        }
    }
    if (win) return true;

    win = true;
    for (int i = 0; i < gridSize; ++i) {
        if (buttons[i * gridSize + (gridSize - 1 - i)]->text() != symbol) {
            win = false;
            break;
        }
    }
    return win;
}

bool TicTacToe::checkDraw() {
    for (QPushButton *button : buttons) {
        if (button->text().isEmpty()) {
            return false;
        }
    }
    return true;
}

void TicTacToe::gameOver(int winner) {
    QString message;
    if (winner == 0) {
        message = "It's a draw!";
    } else {
        message = QString("Player %1 wins!").arg(winner);
    }
    QMessageBox::information(this, "Game Over", message);
    clearBoard();
}

void TicTacToe::clearBoard() {
    for (QPushButton *button : buttons) {
        button->setText("");
        button->setEnabled(true);
    }
}

void TicTacToe::switchPlayer() {
    currentPlayer = currentPlayer == 1 ? 2 : 1;
    statusLabel->setText(currentPlayer == 1 ? "Player 1 (X)" :
                             vsComputer ? "Computer (O)" : "Player 2 (O)");
}

// MainWindow implementation
MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent) {
    game = new TicTacToe(3, true, this);
    setCentralWidget(game);
    resize(400, 400);
    setWindowTitle("Tic Tac Toe");
}

MainWindow::~MainWindow() {
    delete game;
}
