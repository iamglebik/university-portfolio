import sys
from PyQt6.QtWidgets import QApplication, QMainWindow, QPushButton, QVBoxLayout, QWidget, QLabel
from PyQt6.QtGui import QPixmap
from PyQt6.QtCore import Qt

class MainMenu(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle("Космический защитник")
        self.setFixedSize(800, 600)

        # Инициализация БД
        init_db()

        # Центральный виджет
        central_widget = QWidget()
        self.setCentralWidget(central_widget)

        # Layout и кнопки
        layout = QVBoxLayout()
        self.start_btn = QPushButton("Начать игру")
        self.stats_btn = QPushButton("Статистика")
        self.exit_btn = QPushButton("Выход")

        # Подключение кнопок
        self.start_btn.clicked.connect(self.start_game)
        self.stats_btn.clicked.connect(self.show_stats)
        self.exit_btn.clicked.connect(self.close)

        # Добавляем кнопки в layout
        layout.addWidget(self.start_btn)
        layout.addWidget(self.stats_btn)
        layout.addWidget(self.exit_btn)

        central_widget.setLayout(layout)

    def start_game(self):
        from game_window import GameWindow
        self.game = GameWindow()
        self.game.show()
        self.close()
        # Явно передаем фокус новому окну
        self.game.activateWindow()
        self.game.setFocus()

    def show_stats(self):
        from stats_window import StatsWindow
        self.stats = StatsWindow()
        self.stats.show()

if __name__ == "__main__":
    app = QApplication(sys.argv)
    window = MainMenu()
    window.show()
    sys.exit(app.exec())
