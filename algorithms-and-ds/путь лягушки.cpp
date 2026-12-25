//#include <iostream>
//#include <vector>
//
//int main() {
//	int n, sum = 0;
//	std::cin >> n;
//	int* array = new int[n];
//	for (size_t i = 0; i < n; i++)
//	{
//		std::cin >> array[i];
//	}
//	if (n == 2) {
//		std::cout << -1;
//		return 0;
//	}
//	else if (n == 1) {
//		std::cout << array[0] << std::endl << "1";
//		return 0;
//	}
//    std::vector<long long> dp(n, -1);
//    std::vector<int> prev(n, -1);
//    dp[0] = array[0];
//    if (n >= 3) {
//        dp[2] = array[0] + array[2];
//        prev[2] = 0;
//    }
//    if (n >= 4) {
//        dp[3] = array[0] + array[3];
//        prev[3] = 0;
//    }
//    for (int i = 4; i < n; i++) {
//        if (dp[i - 2] != -1 && dp[i - 3] != -1) {
//            if (dp[i - 2] >= dp[i - 3]) {
//                dp[i] = array[i] + dp[i - 2];
//                prev[i] = i - 2;
//            }
//            else {
//                dp[i] = array[i] + dp[i - 3];
//                prev[i] = i - 3;
//            }
//        }
//        else if (dp[i - 2] != -1) {
//            dp[i] = array[i] + dp[i - 2];
//            prev[i] = i - 2;
//        }
//        else if (dp[i - 3] != -1) {
//            dp[i] = array[i] + dp[i - 3];
//            prev[i] = i - 3;
//        }
//    }
//    if (dp[n - 1] == -1) {
//        std::cout << -1;
//        return 0;
//    }
//    std::vector<int> path;
//    int current = n - 1;
//    while (current != -1) {
//        path.push_back(current + 1);
//        current = prev[current];
//    }
//	std::cout << dp[n - 1] << std::endl;
//	for (auto it = path.crbegin(); it < path.crend(); it++) {
//		std::cout << *it << " ";
//	}
//}