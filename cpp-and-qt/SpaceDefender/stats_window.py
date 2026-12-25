from PyQt6.QtWidgets import QMainWindow, QTableWidget, QVBoxLayout, QWidget, QComboBox, QTableWidgetItem
from PyQt6.QtCharts import QChart, QChartView, QLineSeries
from PyQt6.QtCore import QPointF
from PyQt6.QtGui import QPainter
from database import get_results

class StatsWindow(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle("Статистика")
        self.setFixedSize(800, 600)

        central_widget = QWidget()
        self.setCentralWidget(central_widget)
        layout = QVBoxLayout()

        self.filter_combo = QComboBox()
        self.filter_combo.addItems(["Все", "За день", "За неделю", "За месяц"])
        self.filter_combo.currentTextChanged.connect(self.update_stats)

        self.table = QTableWidget()
        self.table.setColumnCount(3)
        self.table.setHorizontalHeaderLabels(["Очки", "Уровень", "Дата"])

        self.chart_view = QChartView()
        self.chart_view.setRenderHint(QPainter.RenderHint.Antialiasing)  # Исправлено

        layout.addWidget(self.filter_combo)
        layout.addWidget(self.table)
        layout.addWidget(self.chart_view)
        central_widget.setLayout(layout)

        self.update_stats()

    def update_stats(self, filter_text="Все"):
        filter_map = {
            "Все": None,
            "За день": 1,
            "За неделю": 7,
            "За месяц": 30
        }
        results = get_results(filter_map[filter_text])

        self.table.setRowCount(len(results))
        for row, (score, level, date) in enumerate(results):
            self.table.setItem(row, 0, QTableWidgetItem(str(score)))
            self.table.setItem(row, 1, QTableWidgetItem(str(level)))
            self.table.setItem(row, 2, QTableWidgetItem(date))

        self.update_chart(results[:20])

    def update_chart(self, data):
        chart = QChart()
        series = QLineSeries()

        for row, (score, _, _) in enumerate(data):
            series.append(QPointF(row, score))

        chart.addSeries(series)
        chart.createDefaultAxes()
        chart.setTitle("Прогресс игрока")
        self.chart_view.setChart(chart)
