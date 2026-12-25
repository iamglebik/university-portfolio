import numpy as np
import open3d as o3d

knot_mesh = o3d.io.read_triangle_mesh(o3d.data.KnotMesh().path)

# Создаём зашумлённую сетку (как в презентации)
noisy_mesh = o3d.geometry.TriangleMesh(knot_mesh)
vertices = np.asarray(noisy_mesh.vertices)
noise = 5
vertices += np.random.uniform(0, noise, size=vertices.shape)
noisy_mesh.vertices = o3d.utility.Vector3dVector(vertices)
noisy_mesh.compute_vertex_normals()
o3d.visualization.draw_geometries([noisy_mesh], window_name="Noisy mesh")

# 1. Средний фильтр (1 и 5 итераций)
for iters in (1, 5):
  m_avg = noisy_mesh.filter_smooth_simple(number_of_iterations=iters)
  m_avg.compute_vertex_normals()
  o3d.visualization.draw_geometries(
      [m_avg], window_name=f"Average filter ({iters} iters)"
  )

# 2. Лапласианский фильтр (10 и 50 итераций)
for iters in (10, 50):
  m_lap = noisy_mesh.filter_smooth_laplacian(number_of_iterations=iters)
  m_lap.compute_vertex_normals()
  o3d.visualization.draw_geometries(
      [m_lap], window_name=f"Laplacian filter ({iters} iters)"
  )

# 3. Фильтр Таубина (10 и 100 итераций)
for iters in (10, 100):
  m_taubin = noisy_mesh.filter_smooth_taubin(number_of_iterations=iters)
  m_taubin.compute_vertex_normals()
  o3d.visualization.draw_geometries(
      [m_taubin], window_name=f"Taubin filter ({iters} iters)"
  )
