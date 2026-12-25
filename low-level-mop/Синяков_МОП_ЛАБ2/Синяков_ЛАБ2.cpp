#include <iostream>

int main() {
	int a[] = { 27,13,84,11 };
	size_t n = sizeof(a) - sizeof(a[0]);
	size_t our_size = sizeof(a[0]);
	_asm {
		xor eax, eax
		xor ebx, ebx
		mov esi, n
		xor edi, edi
		cicle :
		mov eax, dword ptr a[esi]
			mov ebx, dword ptr a[edi]
				mov a[edi], eax
					mov a[esi], ebx
					sub esi, our_size
					add edi, our_size
					cmp edi, esi
					jl cicle
	}
	for (size_t i = 0; i < sizeof(a) / sizeof(a[0]); i++) {
		std::cout << a[i] << ' ';
	}
}