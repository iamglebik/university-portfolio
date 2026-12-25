//#include <fstream>
//#include <vector>
//
//int m, c;
//
//int hash(int& x, int& i);
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int n, x, i;
//	in >> m >> c >> n;
//	std::vector<int> vector(m, -1);
//	for (int j = 0; j < n; j++)
//	{
//		i = 0;
//		in >> x;
//
//		bool exists = false;
//		for (int k = 0; k < m; k++) {
//			if (vector[k] == x) {
//				exists = true;
//				break;
//			}
//		}
//		if(!exists){
//			while (vector[hash(x, i)] != -1) {
//				i++;
//			}
//			vector[hash(x, i)] = x;
//		}
//	}
//	for (int a : vector) {
//		out << a << " ";
//	}
//}
//
//
//int hash(int& x, int& i) {
//	return ((x % m) + c * i) % m;
//}