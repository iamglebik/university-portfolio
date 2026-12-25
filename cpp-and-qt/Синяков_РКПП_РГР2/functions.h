#ifndef FUNCTIONS
#define FUNCTIONS



#include<fstream>


class KQueue {
	int* massiv;
	int capacity;
	int size;
	int begin;
	int end;
public:
	friend class KQueueIter;
	KQueue(int cap = 10);
	KQueue(const KQueue& other);
	KQueue& operator = (const KQueue& other);
	int Size();
	void Clear();
	bool IsEmpty();
	bool IsFull();
	int Front();
	int Back();
	void Push(int);
	int Pop();
	friend std::ostream& operator << (std::ostream&, const KQueue&);
	~KQueue();
	KQueueIter* CreateIterator() const;
};

class KQueueIter {
	const KQueue* q;
	int index;
public:
	KQueueIter(const KQueue* p);
	void first();
	void last();
	void next();
	bool isDone();
	int currentItem();
	int currentIndex();
	void operator++();
	bool operator()();
	int operator *();
};
int mismatch(const KQueue& first, const KQueue& second);
#endif 