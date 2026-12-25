//#include <fstream>
//#include <vector>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, m, u, v;
//	in >> n >> m;
//	std::vector<std::vector<int>> a(n);
//	for (int i = 0; i < m; i++)
//	{
//		in >> u >> v;
//		a[u - 1].push_back(v);
//		a[v - 1].push_back(u);
//	}
//	for (int i = 0; i < n; i++)
//	{
//		if (a[i].empty()) {
//			out << '0';
//		}
//		else {
//			out << a[i].size() << " ";
//			for (int num : a[i])
//			{
//				out << num << " ";
//			}
//		}
//		out << std::endl;
//	}
//}