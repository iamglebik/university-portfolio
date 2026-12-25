//#include <iostream>
//#include <vector>
//
//int main() {
//	std::cin.tie(0);
//	int m, n;
//	std::cin >> n >> m;
//	std::vector<std::vector<long long>> matrix(n, std::vector<long long>(m));
//	for (int i = 0; i < n; ++i)
//	{
//		for (int j = 0; j < m; j++)
//		{
//			std::cin >> matrix[i][j];
//		}
//	}
//	long long max = 0;
//
//	for (int top = 0; top < n; ++top)
//	{
//		std::vector<long long> col_sum(m, 0);
//		for (int botton = top; botton < n; ++botton)
//		{
//			long long current = 0;
//			for (int j = 0; j < m; j++)
//			{
//				col_sum[j] += matrix[botton][j];
//				if (current + col_sum[j] < col_sum[j]) current = col_sum[j];
//				else current += col_sum[j];
//				if (current > max) max = current;
//			}
//		}
//	}
//	std::cout << max;
//	return 0;
//}