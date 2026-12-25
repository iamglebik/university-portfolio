//#include <fstream>
//#include <vector>
//#include <queue>
//#include <cstdint>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, m;
//	in >> n >> m;
//	std::vector<long long> dist(n + 1, LLONG_MAX);
//	std::vector<std::vector<std::pair<long long, int>>> graph(n + 1);
//	int u, v, w;
//	dist[1] = 0;
//	for (int i = 0; i < m; i++)
//	{
//		in >> u >> v >> w;
//		graph[u].push_back({w, v});
//		graph[v].push_back({w, u});
//	}
//	std::priority_queue<std::pair<long long, int>, std::vector<std::pair<long long, int>>, std::greater<std::pair<long long, int>>> pq;
//	pq.push({0, 1});
//
//	while (!pq.empty()) {
//		long long current_dist = pq.top().first;
//		int u = pq.top().second;
//		pq.pop();
//
//		if (current_dist > dist[u]) {
//			continue;
//		}
//
//		for (auto& edge : graph[u]) {
//			long long weight = edge.first;
//			int v = edge.second;
//
//			if (dist[v] > weight + dist[u]) {
//				dist[v] = weight + dist[u];
//				pq.push({ weight + dist[u], v });
//			}
//		}
//	}
//	out << dist[n];
//}