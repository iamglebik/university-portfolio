//#include <fstream>
//#include <vector>
//#include <algorithm>
//
//int main() {
//	std::ifstream in("in.txt");
//	std::ofstream out("out.txt");
//	int x, y, z;
//	in >> x >> y >> z;
//	std::string A, B;
//	in >> A >> B;
//	size_t n, m;
//	n = A.length();
//	m = B.length();
//	std::vector<std::vector<int>> matrix(n + 1, std::vector<int>(m + 1));
//	matrix[0][0] = 0;
//	for (int i = 1; i <= n; i++)
//	{
//		matrix[i][0] = i * x;
//	}
//	for (int i = 1; i <= m; i++)
//	{
//		matrix[0][i] = i * y;
//	}
//	for (size_t i = 1; i <= n; i++)
//	{
//		for (size_t j = 1; j <= m; j++)
//		{
//			matrix[i][j] = std::min({ matrix[i - 1][j] + x, matrix[i][j - 1] + y, matrix[i - 1][j - 1] + (A[i - 1] == B[j - 1] ? 0 : z) });
//		}
//	}
//	out << matrix[n][m];
//}