//#include <fstream>
//#include <vector>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, u;
//	in >> n;
//	std::vector<int> vector(n, 0);
//	for (int i = 1; i < n + 1; i++)
//	{
//		for (int j = 1; j < n + 1; j++)
//		{
//			in >> u;
//			if (u == 1) vector[j - 1] = i;
//		}
//	}
//	for (int a : vector) {
//		out << a << " ";
//	}
//}