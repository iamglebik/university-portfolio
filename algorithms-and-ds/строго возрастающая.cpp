//#include <fstream>
//#include <vector>
//#include <algorithm>
//
//int main() {
//	int n;
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	in >> n;
//	std::vector<int> array(n, 0);
//	for (size_t i = 0; i < n; i++)
//	{
//		in >> array[i];
//	}
//	std::vector<int> tail;
//	for (size_t i = 0; i < n; i++)
//	{
//		auto it = lower_bound(tail.begin(), tail.end(), array[i]);
//		if (it == tail.end()) tail.push_back(array[i]);
//		else *it = array[i];
//	}
//	out << tail.size();
//
//}