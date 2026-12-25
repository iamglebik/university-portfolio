//#include <fstream>
//#include <bitset>
//#include <string>
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	long long number;
//	in >> number;
//	std::string bin = std::bitset<64>(number).to_string();
//	bin = bin.substr(bin.find('1'), bin.length());
//	int size = bin.length();
//	for (int i = size - 1; i >= 0; i--)
//	{
//		if (bin[i] == '1') out << size - i - 1 << std::endl;
//	}
//}