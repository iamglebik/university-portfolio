//#include <iostream>
//#include <vector>
//
//int main() {
//	int n;
//	std::cin >> n;
//	std::vector<int> first(n), second(n);
//	for (int i = 0; i < n; i++)
//	{
//		std::cin >> first[i];
//	}
//	for (int i = 0; i < n; i++)
//	{
//		std::cin >> second[i];
//	}
//	std::vector<std::vector<int>> dp(n + 1, std::vector<int>(n + 1, 0));
//	for (int i = 1; i <= n; i++)
//	{
//		for (int j = 1; j <= n; j++)
//		{
//			if (first[i - 1] == second[j -1]) {
//				dp[i][j] = dp[i - 1][j - 1] + 1;
//			}
//			else {
//				if (dp[i - 1][j] > dp[i][j - 1]) dp[i][j] = dp[i - 1][j];
//				else dp[i][j] = dp[i][j - 1];
//			}
//		}
//	}
//
//	std::cout << dp[n][n] << std::endl;
//	std::vector<int> indexA, indexB;
//	int i = n, j = n;
//	while (i > 0 && j > 0) {
//		if (first[i - 1] == second[j - 1]) {
//			indexA.push_back(i - 1);
//			indexB.push_back(j - 1);
//			i--;
//			j--;
//		}
//		else if (dp[i - 1][j] > dp[i][j - 1]) i--;
//		else j--;
//	}
//
//	for (auto i = indexA.rbegin(); i < indexA.rend(); i++)
//	{
//		std::cout << *i << " ";
//	}
//	std::cout << std::endl;
//	for (auto i = indexB.rbegin(); i < indexB.rend(); i++)
//	{
//		std::cout << *i << " ";
//	}
//	return 0;
//}