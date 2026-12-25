//#include<fstream>
//#include<memory>
//#include<vector>
//
//
//struct TreeNode {
//	int data;
//	std::unique_ptr<TreeNode> left;
//	std::unique_ptr<TreeNode> right;
//
//	TreeNode(int value) : data(value) {}
//};
//
//class Tree {
//private:
//	std::unique_ptr<TreeNode> root;
//public:
//	void insert(int value) {
//		insertAll(root, value);
//	}
//	
//	std::vector<int> straight_left_order() const{
//		std::vector<int> result;
//		rec(root.get(), result);
//		return result;
//	}
//
//	void delete_value(int value) {
//		del(root, value);
//	}
//private:
//	void insertAll(std::unique_ptr<TreeNode>& node, int value) {
//		if (!node) {
//			node = std::make_unique<TreeNode>(value);
//			return;
//		}
//		if (node->data == value) return;
//		if (node->data > value) {
//			insertAll(node->left, value);
//			return;
//		}
//		if (node->data < value) {
//			insertAll(node->right, value);
//			return;
//		}
//	}
//	void rec(const TreeNode* node, std::vector<int>& result) const{
//		if (!node) return;
//
//		result.push_back(node->data);
//		rec(node->left.get(), result);
//		rec(node->right.get(), result);
//	}
//	void del(std::unique_ptr<TreeNode>& node, int value) {
//		if (!node) return;
//
//		if (value < node->data) del(node->left, value);
//		else if (value > node->data) del(node->right, value);
//		else {
//			if (!node->left && !node->right) node.reset();
//			else if (!node->left) node = std::move(node->right);
//			else if (!node->right) node = std::move(node->left);
//			else {
//				TreeNode* mini = node->right.get();
//				while (mini->left) mini = mini->left.get();
//				node->data = mini->data;
//				delmin(node->right);
//			}
//		}
//	}
//	void delmin(std::unique_ptr<TreeNode>& node) {
//		if (!node) return;
//		if (node->left)delmin(node->left);
//		else {
//			if (node->right) node = std::move(node->right);
//			else node.reset();
//		}
//	}
//};
//
//int main() {
//	std::ifstream in("input.txt");
//	std::ofstream out("output.txt");
//	Tree tree;
//	int number, value;
//	in >> value;
//	in >> std::ws;
//	while (in >> number) {
//		tree.insert(number);
//	}
//	tree.delete_value(value);
//	std::vector<int> answer = tree.straight_left_order();
//	for (int num : answer) {
//		out << num << std::endl;
//	}
//}