//#include <fstream>
//#include <vector>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, m, u, v;
//	in >> n >> m;
//	std::vector<std::vector<int>> matrix(n, std::vector<int>(n, 0));
//	for (int i = 0; i < m; i++)
//	{
//		in >> u >> v;
//		matrix[u - 1][v - 1] = 1;
//		matrix[v - 1][u - 1] = 1;
//	}
//	for (size_t i = 0; i < n; i++)
//	{
//		for (int a : matrix[i]) {
//			out << a << " ";
//		}
//		out << std::endl;
//	}
//}