#include <iostream>
#include <cstdlib>
#include <ctime>
extern "C" int _cdecl func1(int, int[], int*);
extern "C" int _stdcall func2(int, int[], int*);
extern "C" int _fastcall func3(int, int[], int*);
void main() {
	srand(static_cast<int>(time(0)));
	int a[]{ 5, 4, 3, 2, 1 };
	int* b = new int[5]{1,2,3,4,5};
	//std::cout << func1(5, a, b);
	//std::cout << func2(5, a, b);
	func3(5, a, b);
	std::cout << b[0] << b[1] << b[2] << b[3] << b[4];
	delete[] b;
	std::cout << std::endl;
	int** ar = new int* [10];
	for (size_t i = 0; i < 10; i++) {
		ar[i] = new int[10];
	}
	for (size_t i = 0; i < 10; i++) {
		delete[] ar[i];
	}
	delete[] ar;
}