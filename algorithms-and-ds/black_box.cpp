//#include <fstream>
//#include <vector>
//#include <queue>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int m, n, a, request;
//	in >> m >> n;
//	std::vector<int> vec(m);
//	std::priority_queue<int> max;
//	std::priority_queue<int, std::vector<int>, std::greater<int>> min;
//	for (int i = 0; i < m; i++)
//	{
//		in >> a;
//		vec[i] = a;
//	}
//	int j = 0;
//	for (int i = 1; i < n + 1; i++)
//	{
//		in >> request;
//		while (min.size() + max.size() < request) {
//			if (max.empty() || vec[j] <= max.top()) {
//				max.push(vec[j]);
//			}
//			else {
//				min.push(vec[j]);
//			}
//			j++;
//		}
//		while (max.size() < i) {
//			max.push(min.top());
//			min.pop();
//		}
//		while (max.size() > i) {
//			min.push(max.top());
//			max.pop();
//		}
//		out << max.top() << " ";
//	}
//}