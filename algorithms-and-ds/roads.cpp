//#include <fstream>
//#include <vector>
//
//int find(std::vector<int>& vec, int& num) {
//	int root = num;
//	while (vec[root - 1] > 0) {
//		root = vec[root - 1];
//	}
//	int temp = num;
//	while (vec[temp - 1] > 0) {
//		int next = vec[temp - 1];
//		vec[temp - 1] = root;
//		temp = next;
//	}
//	return root;
//}
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, q, u, v, count, first_root, second_root;
//	in >> n >> q;
//	count = n;
//	std::vector<int> array(n, -1);
//	for (size_t i = 0; i < q; i++)
//	{
//		in >> u >> v;
//		first_root = find(array, u);
//		second_root = find(array, v);
//		if (first_root != second_root) {
//			if (array[first_root - 1] <= array[second_root - 1]) {
//				array[second_root - 1] += array[first_root - 1];
//				array[first_root - 1] = second_root;
//				count--;
//			}
//			else {
//				array[first_root - 1] += array[second_root - 1];
//				array[second_root - 1] = first_root;
//				count--;
//			}
//		}
//		out << count << std::endl;
//	}
//}