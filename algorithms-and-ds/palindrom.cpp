//#include <fstream>
//#include <vector>
//#include <algorithm>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	std::string str;
//	in >> str;
//	std::vector<std::vector<int>> dp(str.length(), std::vector<int>(str.length(), 0));
//	for (int i = 0; i < str.length(); i++) {
//		dp[i][i] = 1;
//	}
//	for (int i = str.length() - 1; i >= 0; i--)
//	{
//		for (int j = i + 1; j < str.length(); j++)
//		{
//			if (str[i] == str[j]) dp[i][j] = dp[i + 1][j - 1] + 2;
//			else dp[i][j] = dp[i + 1][j] > dp[i][j - 1] ? dp[i + 1][j] : dp[i][j - 1];
//		}
//	}
//
//	int i = 0;
//	int j = str.length() - 1;
//	std::string answer = "";
//	while (i <= j) {
//		if (str[i] == str[j]) {
//			answer += str[i];
//			i++;
//			j--;
//		}
//		else if (dp[i + 1][j] >= dp[i][j - 1]) i++;
//		else j--;
//	}
//	if (dp[0][str.length() - 1] % 2 == 0) {
//		std::string reverse = answer;
//		std::reverse(reverse.begin(), reverse.end());
//		answer += reverse;
//	}
//	else {
//		std::string reverse(answer.begin(), answer.end() - 1);
//		std::reverse(reverse.begin(), reverse.end());
//		answer += reverse;
//	}
//	out << dp[0][str.length() - 1] << std::endl << answer;
//}