//#include <iostream>
//#include <vector>
//
//const int MOD = 1e9 + 7;
//std::vector<long long> memory_first(1000001, -1);
//std::vector<long long> memory_second(1000001, -1);
//
//long long fact(long long number) {
//	if (number == 0 or number == 1) return 1;
//	if (memory_first[number] != -1) return memory_first[number];
//	return memory_first[number] = number * fact(number - 1) % MOD;
//}
//
//long long inv(long long number) {
//	long long res = 1;
//	long long check = MOD - 2;
//	while (check > 0) {
//		if (check & 1) res = res * number % MOD;
//		number = number * number % MOD;
//		check >>= 1;
//	}
//	return res;
//}
//
//int  main() {
//	std::cin.tie(0);
//	int n, m;
//	std::cin >> n >> m;
//
//	std::cout << ((fact(n) * inv(fact(m))) % MOD * inv(fact(n - m))) % MOD;
//	return 0;
//}