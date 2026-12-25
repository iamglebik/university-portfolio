#include "functions.h"
#include <iostream>

int main() {
	KQueue first(20), second;
	for (int i = 0; i < 10; i++) {
		first.Push(i + 1);
		second.Push(i);
	}
	first.Pop();
	first.Push(12);
	std::cout <<"First queue: " << first<< "Second queue: " << second;
	std::cout <<"Size: " << first.Size() << std::endl;
	if (second.IsFull()) std::cout << "Your queue is full" << std::endl;
	else std::cout << second;
	second.Clear();
	if (second.IsEmpty()) std::cout << "Your queue is empty" << std::endl;
	else std::cout << second << std::endl;
	std::cout << "Your first element: " << first.Front() << std::endl << "Your last element: " << first.Back() << std::endl;
	second.Push(2);
	second.Push(3);
	second.Push(5);
	std::cout << "Index of the first non-matching element: " << mismatch(first, second);
}
