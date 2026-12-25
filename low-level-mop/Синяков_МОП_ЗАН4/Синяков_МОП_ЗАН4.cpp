#include <iostream>
#include <time.h>
using namespace std;

int main() {
    int a[] = { 4, 6, 8, 10 };
    int x, y, pr;
    short y1;
    short a1[] = { 4, 6, 8, 10 };

    _asm {
        mov ecx, 4
        xor eax, eax
        xor esi, esi
        cikl :
        add eax, dword ptr a[esi]
            add esi, 4
                loop cikl
                mov y, eax
    }

    cout << "sum=" << y << endl;

    _asm {
        mov ecx, 4
        xor eax, eax
        lea esi, a
        cikl2 :
        add eax, [esi]
            add esi, 4
                loop cikl2
                mov y, eax
    }

    cout << "sum=" << y << endl;

    _asm {
        mov ecx, 4
        xor eax, eax
        xor esi, esi
        cikl3 :
        add ax, word ptr a1[esi]
            add esi, 2
                loop cikl3
                mov y1, ax
    }

    cout << "sum=" << y1 << endl;

    return 0;
}