//#include <fstream>
//#include <queue>
//
//
//int main() {
//	std::ifstream in("huffman.in");
//	std::ofstream out("huffman.out");
//	std::queue<int> first, second;
//	int n, number, answer = 0;
//	in >> n;
//	for (size_t i = 0; i < n; i++)
//	{
//		in >> number;
//		first.push(number);
//	}
//	for (size_t i = 0; i < n - 1; i++)
//	{
//		int  subtree = 0;
//		if (second.empty() || (!first.empty() && first.front() <= second.front())) {
//			subtree += first.front();
//			first.pop();
//		}
//		else {
//			subtree += second.front();
//			second.pop();
//		}
//		if (second.empty()) {
//			subtree += first.front();
//			first.pop();
//		}
//		else if (first.empty()) {
//			subtree += second.front();
//			second.pop();
//		}
//		else if (first.front() <= second.front()) {
//			subtree += first.front();
//			first.pop();
//		}
//		else {
//			subtree += second.front();
//			second.pop();
//		}
//			answer += subtree;
//			second.push(subtree);
//	}
//	out << answer;
//}