//#include <fstream>
//#include <vector>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n;
//	in >> n;
//	std::vector<int> heap(n + 1);
//	heap[0] = INT32_MIN;
//	int i, k = 1;
//	while (in >> i) {
//		if (i < heap[k / 2]) {
//			out << "No";
//			return 0;
//		}
//		heap[k] = i;
//		k++;
//	}
//	out << "Yes";
//	return 0;
//}