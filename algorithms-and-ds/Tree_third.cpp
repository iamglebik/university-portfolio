//#include<fstream>
//#include<vector>
//
//struct interval {
//	long long data;
//	long long lower_bound = LLONG_MIN;
//	long long upper_bound = LLONG_MAX;
//
//	interval(int value) : data(value) {}
//};
//
//int main() {
//	std::ifstream in("bst.in");
//	std::ofstream out("bst.out");
//
//	size_t size;
//	int prev;
//	long long root;
//	char side;
//	in >> size;
//	std::vector<interval> check;
//	in >> root;
//	check.push_back(interval(root));
//	for (size_t i = 1; i < size; i++)
//	{
//		in >> value >> prev >> side;
//		check.push_back(interval(value));
//		if (side == 'L') {
//			check[].upper_bound = check[prev - 1].data;
//			check[i].lower_bound = check[prev - 1].lower_bound;
//		}
//		else if (side == 'R') {
//			check[i].lower_bound = check[prev - 1].data;
//			check[i].upper_bound = check[prev - 1].upper_bound;
//		}
//		if (check[i].data < check[i].lower_bound || check[i].data >= check[i].upper_bound) {
//			out << "NO";
//			return 0;
//		}
//	}
//	out << "YES";
//	return 0;
//}