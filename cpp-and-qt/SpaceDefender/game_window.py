from PyQt6.QtWidgets import QGraphicsView, QGraphicsScene, QGraphicsRectItem, QLabel, QMessageBox
from PyQt6.QtCore import Qt, QTimer
from PyQt6.QtGui import QBrush, QColor
import random
import sqlite3

class Player(QGraphicsRectItem):
    def __init__(self):
        super().__init__(0, 0, 50, 50)
        self.setBrush(QBrush(QColor(Qt.GlobalColor.blue)))

    def keyPressEvent(self, event):
        if event.key() == Qt.Key.Key_Left:
            self.setX(max(0, self.x() - 10))
        elif event.key() == Qt.Key.Key_Right:
            self.setX(min(750, self.x() + 10))

class Enemy(QGraphicsRectItem):
    def __init__(self, game_window):
        super().__init__(0, 0, 30, 30)
        self.setBrush(QBrush(QColor(Qt.GlobalColor.red)))
        self.setPos(random.randint(0, 770), -30)
        self.game_window = game_window
        self.speed = random.randint(2, 5)

        self.timer = QTimer()
        self.timer.timeout.connect(self.move_down)
        self.timer.start(50)

    def move_down(self):
        self.setY(self.y() + self.speed)

        # Проверка выхода за границы
        if self.y() > 600:
            self.game_window.score += 10
            self.game_window.score_label.setText(f"Очки: {self.game_window.score} | Уровень: {self.game_window.level}")
            self.scene().removeItem(self)
            self.timer.stop()
            return

        # Проверка столкновения с игроком
        if self.collidesWithItem(self.game_window.player):
            self.game_window.game_over()

class GameWindow(QGraphicsView):
    def __init__(self, main_menu):
        super().__init__()
        self.main_menu = main_menu
        self.setWindowTitle("Игра: Космический защитник")
        self.setFixedSize(800, 600)

        self.scene = QGraphicsScene()
        self.setScene(self.scene)

        self.player = Player()
        self.scene.addItem(self.player)
        self.player.setFocus()

        self.score = 0
        self.level = 1
        self.score_label = QLabel(f"Очки: {self.score} | Уровень: {self.level}", self)
        self.score_label.setGeometry(10, 10, 300, 30)
        self.score_label.setStyleSheet("color: white; font-size: 16px;")

        self.spawn_timer = QTimer()
        self.spawn_timer.timeout.connect(self.spawn_enemy)
        self.spawn_timer.start(1000)

        self.collision_timer = QTimer()
        self.collision_timer.timeout.connect(self.check_collisions)
        self.collision_timer.start(50)

        self.setFocusPolicy(Qt.FocusPolicy.StrongFocus)  # Установка фокуса на окно игры

    def keyPressEvent(self, event):
        self.player.keyPressEvent(event)  # Передать событие клавиши игроку

    def spawn_enemy(self):
        enemy = Enemy(self)
        self.scene.addItem(enemy)

    def check_collisions(self):
        for item in self.scene.items():
            if isinstance(item, Enemy) and item.collidesWithItem(self.player):
                self.game_over()
                return

    def game_over(self):
        # Остановка таймеров
        self.spawn_timer.stop()
        self.collision_timer.stop()

        # Сохранение результата
        conn = sqlite3.connect("stats.db")
        cursor = conn.cursor()
        cursor.execute("INSERT INTO results (score, level) VALUES (?, ?)",
                       (self.score, self.level))
        conn.commit()
        conn.close()

        # Показ сообщения
        QMessageBox.information(self, "Игра окончена",
                                f"Ваш счет: {self.score}\nУровень: {self.level}")

        # Возврат в главное меню
        self.close()
        self.main_menu.show()
