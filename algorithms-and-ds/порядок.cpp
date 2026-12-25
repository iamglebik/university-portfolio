//#include <iostream>
//#include <vector>
//#include <fstream>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	int s;
//	in >> s;
//	std::vector<int> num(s + 1);
//	for (size_t i = 0; i < s; i++)
//	{
//		int k, m;
//		in >> k >> m;
//		if (i == 0) {
//			num[i] = k;
//		}
//		num[i + 1] = m;
//	}
//
//	std::vector<std::vector<int>> dp(s, std::vector<int>(s, 0));
//
//	for (int chain = 2; chain <= s; chain++)
//	{
//		for (int first = 0; first <= s - chain; first++)
//		{
//			int last = first + chain - 1;
//			int min = -1;
//			for (int center = first; center < last; center++)
//			{
//				int result = dp[first][center] + dp[center + 1][last] + num[first] * num[last + 1] * num[center + 1];
//
//				if (min == -1 || result < min) {
//					min = result;
//				}
//			}
//			dp[first][last] = min;
//		}
//	}
//	out << dp[0][s - 1];
//	return 0;
//}