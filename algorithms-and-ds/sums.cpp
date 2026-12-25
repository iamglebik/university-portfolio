//#include <iostream>
//#include <vector>
//#include <string>
//#include <cmath>
//
//long long sum(std::vector<long long>& array, int l, int r) {
//	long long ans = 0;
//	for (int i = l; i < r; i++)
//	{
//		ans += array[i];
//	}
//	return ans;
//}
//
//
//class Sum {
//	std::vector<long long> a;
//	std::vector<long long> b;
//	int k;
//public:
//	Sum(std::vector<long long> array) {
//		k = floor(sqrt(array.size()));
//		for (int i = 0; i < array.size(); i += k)
//		{
//			b.push_back(sum(array, i, std::min(i + k, static_cast<int>(array.size()))));
//		}
//		a.insert(a.begin(), array.begin(), array.end());
//	}
//
//	void Add(int i, int x) {
//		a[i] += x;
//		b[i / k] += x;
//	}
//
//	int FindSum(int left, int right) {
//		int jl = left / k;
//		int jr = right / k;
//
//		if (jl == jr) {
//			return sum(a, left, right);
//		}
//		else {
//			return (sum(a, left, (jl + 1) * k) + sum(b, jl + 1, jr) + sum(a, jr * k, right));
//		}
//	}
//};
//
//
//int main() {
//	int n, q, first, second;
//	std::cin >> n;
//	std::vector<long long> array(n);
//	for (int i = 0; i < n; i++)
//	{
//		std::cin >> array[i];
//	}
//	Sum obj(array);
//	std::string request;
//	std::cin >> q;
//	for (int i = 0; i < q; i++)
//	{
//		std::cin >> request >> first >> second;;
//		if (request == "FindSum") {
//			std::cout << obj.FindSum(first, second) << std::endl;
//		}
//		else {
//			obj.Add(first, second);
//		}
//	}
//}