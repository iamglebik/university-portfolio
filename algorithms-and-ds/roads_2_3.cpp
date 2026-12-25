//#include <fstream>
//#include <vector>
//#include <algorithm>
//#include <string>
//
//class DSU {
//	std::vector<int> parent;
//	int components;
//public:
//	DSU(int n) {
//		parent.resize(n + 1, -1);
//		components = n;
//	}
//	int find(int x) {
//		if (parent[x] < 0) return x;
//		else return parent[x] = find(parent[x]);
//	}
//
//	void unite(int x, int y) {
//		x = find(x);
//		y = find(y);
//		if (x == y) return;
//
//		if (parent[x] > parent[y]) std::swap(x, y);
//		parent[x] += parent[y];
//		parent[y] = x;
//		components--;
//	}
//
//	int return_components() {
//		return components;
//	}
//};
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//
//	int n, m, q;
//	in >> n >> m >> q;
//
//	std::vector<std::pair<int, int>> edges(m + 1);
//	for (size_t i = 1; i <= m; i++)
//	{
//		in >> edges[i].first >> edges[i].second;
//	}
//
//	std::vector<int> earthquak(q);
//	std::vector<bool> destroy(m + 1, false);
//	for (size_t i = 0; i < q; i++)
//	{
//		in >> earthquak[i];
//		destroy[earthquak[i]] = true;
//	}
//
//	DSU dsu(n);
//	for (size_t i = 1; i <= m; i++)
//	{
//		if (!destroy[i]) {
//			dsu.unite(edges[i].first, edges[i].second);
//		}
//	}
//
//	std::string answer = "";
//
//	for (auto i = earthquak.rbegin(); i != earthquak.rend(); i++)
//	{
//		if (dsu.return_components() == 1) {
//			answer += '1';
//		}
//		else {
//			answer += '0';
//		}
//
//		dsu.unite(edges[*i].first, edges[*i].second);
//	}
//	std::reverse(answer.begin(), answer.end());
//	out << answer;
//}