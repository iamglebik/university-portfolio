#include <iostream>
using namespace std;
extern "C" int __stdcall MassivA(int, int*);
extern "C" int __cdecl MassivB(int, int*);
extern "C" int __stdcall MassivC(int, int*);
extern "C" int __cdecl MassivD(int, int*);
extern "C" int __fastcall MassivE(int, int*);

int main() {
	int n = 7;
	int* a = new int[n] { 27, 13, 84, 11, 10, 15, 60 };
	MassivA(n, a);
	cout << a[0] << ' ' << a[1] << ' ' << a[2] << ' ' << a[3] << ' ' << 
		a[4] << ' ' << a[5] << ' ' << a[6] << endl;
	int* b = new int[n] { 27, 13, 84, 11, 10, 15, 60 };
	MassivB(n, b);
	cout << b[0] << ' ' << b[1] << ' ' << b[2] << ' ' << b[3] << ' ' <<
		b[4] << ' ' << b[5] << ' ' << b[6] << endl;
	int* c = new int[n] { 27, 13, 84, 11, 10, 15, 60 };
	MassivC(n, c);
	cout << c[0] << ' ' << c[1] << ' ' << c[2] << ' ' << c[3] << ' ' <<
		c[4] << ' ' << c[5] << ' ' << c[6] << endl;
	int* d = new int[n] { 27, 13, 84, 11, 10, 15, 60 };
	MassivD(n, d);
	cout << d[0] << ' ' << d[1] << ' ' << d[2] << ' ' << d[3] << ' ' <<
		d[4] << ' ' << d[5] << ' ' << d[6] << endl;
	int* e = new int[n] { 27, 13, 84, 11, 10, 15, 60 };
	MassivE(n, e);
	cout << e[0] << ' ' << e[1] << ' ' << e[2] << ' ' << e[3] << ' ' << 
		e[4] << ' ' << e[5] << ' ' << e[6] << endl;
	system("Pause");
	return 0;
}

