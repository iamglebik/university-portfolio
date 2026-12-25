import numpy as np
import open3d as o3d

# 1. Путь к изображению (префикс r нужен для корректной обработки слэшей в Windows)
file_path = r"D:\Important\Labs\A3DM_labs\open3D\P.jpg"
print(f"Загружаем: {file_path}")

# 2. Читаем изображение через Open3D и переводим в массив NumPy
img = o3d.io.read_image(file_path)
img_np = np.asarray(img)

# 3. Переводим в оттенки серого для расчёта высоты (ось Z)
if img_np.ndim == 3:
    gray = img_np.mean(axis=2)
else:
    gray = img_np

# 4. Создаём 3D-координаты
h, w = gray.shape
x, y = np.meshgrid(np.arange(w), np.arange(h))

# Коэффициент 0.3 задаёт выраженность рельефа (можно менять)
z = gray * 0.3

points = np.stack((x, -y, z), axis=-1).reshape(-1, 3)

# Добавляем исходные цвета пикселей
colors = img_np.reshape(-1, 3) / 255.0 if img_np.ndim == 3 else None

# 5. Формируем облако точек и открываем 3D-просмотрщик
pcd = o3d.geometry.PointCloud()
pcd.points = o3d.utility.Vector3dVector(points)
if colors is not None:
    pcd.colors = o3d.utility.Vector3dVector(colors)

o3d.visualization.draw_geometries(
    [pcd], window_name="3D-фото", width=1024, height=768
)
