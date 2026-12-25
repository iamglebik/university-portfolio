//#include <fstream>
//#include <vector>
//#include <stack>
//#include <algorithm>
//
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, attempt, label = 1;
//	in >> n;
//	std::vector<std::vector<int>> massiv(n + 1);
//	std::vector<bool> passed(n + 1, false);
//	std::stack<int> stack;
//	std::vector<int> answer(n + 1);
//	for (int i = 1; i <= n; i++)
//	{
//		for (int j = 1; j <= n; j++)
//		{
//			in >> attempt;
//			if (attempt == 1) {
//				massiv[i].push_back(j);
//			}
//		}
//	}
//	for (int i = 1; i <= n; i++)
//	{
//		if (!passed[i]) {
//			stack.push(i);
//			while (!stack.empty()) {
//				attempt = stack.top();
//				stack.pop();
//
//					if (!passed[attempt]) {
//						passed[attempt] = true;
//						answer[attempt] = label++;
//						std::reverse(massiv[attempt].begin(), massiv[attempt].end());
//						for (int neighbor : massiv[attempt]) {
//							if (!passed[neighbor]) {
//								stack.push(neighbor);
//							}
//						}
//				}
//			}
//		}
//	}
//	for (int i = 1; i <= n; i++) {
//		out << answer[i] << " ";
//	}
//}
