#include "functions.h"

KQueue::KQueue(int cap) : capacity(cap), begin(0), size(0), end(-1) {
	massiv = new int[capacity];
}

KQueue::KQueue(const KQueue& other) {
	capacity = other.capacity;
	size = other.size;
	begin = other.begin;
	end = other.end;
	massiv = new int[capacity];
	for (int i = 0; i < size; i++) {
		massiv[i] = other.massiv[(other.begin + i) % capacity];
	}
}

KQueue::~KQueue() {
	delete[] massiv;
}


KQueue& KQueue::operator = (const KQueue& other) {
	if (this != &other) {
		delete[] massiv;
		capacity = other.capacity;
		size = other.size;
		begin = other.begin;
		end = other.end;
		massiv = new int[capacity];
		for (int i = 0; i < size; i++) {
			massiv[i] = other.massiv[(other.begin + i) % capacity];
		}
	}
	return *this;
}

int KQueue::Size(){
	return size;
}

void KQueue::Clear() {
	size = 0;
	begin = 0;
	end = -1;
}

bool KQueue::IsEmpty() {
	return size == 0;
}

bool KQueue::IsFull() {
	return size == capacity;
}

int KQueue::Front() {
	if(this->IsEmpty()) throw std::runtime_error("Queue is empty");
	return massiv[begin];
}
int KQueue::Back() {
	if (this->IsEmpty()) throw std::runtime_error("Queue is empty");
	return massiv[end];
};
void KQueue::Push(int element) {
	if (IsFull()) throw std::runtime_error("Queue is full");
	end = (end + 1) % capacity;
	massiv[end] = element;
	size++;
};
int KQueue::Pop() {
	if (IsEmpty()) throw std::runtime_error("Queue is empty");
	int x = massiv[begin];
	begin = (begin + 1) % capacity;
	size--;
	return x;
};

std::ostream& operator << (std::ostream& os, const KQueue& queue) {
	for (int i = queue.begin; i != queue.end + 1; i++) {
		os << queue.massiv[i] << ' ';
	}
	os << std::endl;
	return os;
}

KQueueIter::KQueueIter(const KQueue* p) {
	q = p;
}

void KQueueIter::first() {
	index = q->begin;
}

void KQueueIter::last() {
	index = q->end;
}

void KQueueIter::next() {
	index++;
}

bool KQueueIter::isDone() {
	return index >= q->size;
}

int KQueueIter::currentItem() {
	return q->massiv[(q->begin + index) % q->capacity];
}

int KQueueIter::currentIndex() {
	return index;
}
KQueueIter* KQueue::CreateIterator() const {
	return new KQueueIter(this);
}

int mismatch(const KQueue& first, const KQueue& second) {
	KQueueIter* itf = first.CreateIterator();
	KQueueIter* its = second.CreateIterator();

	while (!itf->isDone() && !its->isDone()) {
		if (itf->currentItem() != its->currentItem()) {
			return itf->currentIndex();
			delete itf;
			delete its;
		}
		itf->next();
		its->next();
	}

	delete itf;
	delete its;
	return -1;
}

void KQueueIter::operator++() {
	index++;
}

bool KQueueIter::operator()() {
	return index < q->size;
}
int KQueueIter::operator *() {
	return q->massiv[index];
}