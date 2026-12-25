import open3d as o3d

bunny = o3d.data.BunnyMesh()
mesh_in = o3d.io.read_triangle_mesh(bunny.path)
mesh_in.compute_vertex_normals()
print(
    f"Исходная сетка: {len(mesh_in.vertices)} вершин,"
    f" {len(mesh_in.triangles)} треугольников"
)

for target_tris in (6500, 1700):
  mesh_smp = mesh_in.simplify_quadric_decimation(
      target_number_of_triangles=target_tris
  )
  mesh_smp.compute_vertex_normals()
  print(
      f"Упрощённая ({target_tris}): {len(mesh_smp.vertices)} вершин,"
      f" {len(mesh_smp.triangles)} треугольников"
  )
  o3d.visualization.draw_geometries(
      [mesh_smp], window_name=f"Decimation target={target_tris}"
  )
