
import numpy as np
import open3d as o3d


def analyze_mesh(mesh: o3d.geometry.TriangleMesh, name: str = "Mesh"):
  mesh.compute_vertex_normals()

  edge_manifold = mesh.is_edge_manifold(allow_boundary_edges=False)
  edge_manifold_boundary = mesh.is_edge_manifold(allow_boundary_edges=True)
  vertex_manifold = mesh.is_vertex_manifold()
  self_intersecting = mesh.is_self_intersecting()
  watertight = mesh.is_watertight()
  orientable = mesh.is_orientable()

  print(f"\n{name}")
  print(f"  edge_manifold:          {edge_manifold}")
  print(f"  edge_manifold_boundary: {edge_manifold_boundary}")
  print(f"  vertex_manifold:        {vertex_manifold}")
  print(f"  self_intersecting:      {self_intersecting}")
  print(f"  watertight:             {watertight}")
  print(f"  orientable:             {orientable}")

  geometries = [mesh]

  # Подсветка граничных рёбер (как на слайдах с Mobius / open box)
  if not edge_manifold_boundary:
    edges = np.asarray(mesh.edges)
    if len(edges) == 0:
      mesh.compute_triangle_normals()
    # Находим рёбра, принадлежащие ровно одному треугольнику
    triangles = np.asarray(mesh.triangles)
    edge_counts = {}
    for tri in triangles:
      for a, b in ((tri[0], tri[1]), (tri[1], tri[2]), (tri[2], tri[0])):
        key = tuple(sorted((int(a), int(b))))
        edge_counts[key] = edge_counts.get(key, 0) + 1
    boundary_edges = [e for e, cnt in edge_counts.items() if cnt == 1]
    if boundary_edges:
      line_set = o3d.geometry.LineSet(
          points=mesh.vertices,
          lines=o3d.utility.Vector2iVector(boundary_edges),
      )
      line_set.paint_uniform_color((0.0, 0.8, 0.2))
      geometries.append(line_set)

  # Подсветка самопересекающихся треугольников (как на слайде intersecting_boxes)
  if self_intersecting:
    intersecting_tris = np.asarray(mesh.get_self_intersecting_triangles())
    if len(intersecting_tris) > 0:
      colors = np.asarray(mesh.vertex_colors)
      if len(colors) != len(mesh.vertices):
        colors = np.full((len(mesh.vertices), 3), 0.7)
      else:
        colors = colors.copy()
      triangles = np.asarray(mesh.triangles)
      bad_verts = triangles[intersecting_tris.flatten()].flatten()
      colors[bad_verts] = [0.8, 0.2, 0.8]
      mesh.vertex_colors = o3d.utility.Vector3dVector(colors)

  o3d.visualization.draw_geometries(geometries, window_name=name)


def make_open_box():
  box = o3d.geometry.TriangleMesh.create_box(width=1.0, height=1.0, depth=1.0)
  tris = np.asarray(box.triangles)
  verts = np.asarray(box.vertices)
  # Убираем верхнюю грань (z == 1.0)
  keep = [
      i
      for i, t in enumerate(tris)
      if not np.all(np.isclose(verts[t, 2], 1.0))
  ]
  box.triangles = o3d.utility.Vector3iVector(tris[keep])
  box.remove_unreferenced_vertices()
  return box


def make_intersecting_boxes():
  b1 = o3d.geometry.TriangleMesh.create_box(width=1.0, height=1.0, depth=1.0)
  b2 = o3d.geometry.TriangleMesh.create_box(width=1.0, height=1.0, depth=1.0)
  b2.translate((0.5, 0.5, 0.5))
  return b1 + b2


# 1. Эталонная сетка из презентации
knot = o3d.io.read_triangle_mesh(o3d.data.KnotMesh().path)
analyze_mesh(knot, "KnotMesh")

# 2. Открытый куб (есть граничные рёбра, не watertight)
analyze_mesh(make_open_box(), "open_box")

# 3. Два пересекающихся куба (self_intersecting = True)
analyze_mesh(make_intersecting_boxes(), "intersecting_boxes")
