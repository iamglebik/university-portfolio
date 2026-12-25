//#include <fstream>
//#include <vector>
//#include <algorithm>
//#include <memory>
//#include <limits>
//
//struct Node {
//    int key;
//    std::unique_ptr<Node> left;
//    std::unique_ptr<Node> right;
//    int height;
//    int upward_max;
//    int max_dist;
//    int max_path_through;
//
//    Node(int k) : key(k), left(nullptr), right(nullptr), height(0),
//        upward_max(0), max_dist(0), max_path_through(0) {
//    }
//};
//
//class BST {
//    std::unique_ptr<Node> root;
//    int k;
//    std::vector<int> candidates;
//
//    int height(const Node* node) const {
//        return node ? node->height : -1;
//    }
//
//    int computeHeights(Node* node) {
//        if (!node) return -1;
//        node->height = 1 + std::max(computeHeights(node->left.get()),
//            computeHeights(node->right.get()));
//        return node->height;
//    }
//
//    void computeUpwardMax(Node* node, int parent_upward, Node* parent, bool is_left) {
//        if (!node) return;
//
//        if (!parent) {
//            node->upward_max = 0;
//        }
//        else {
//            int sibling_height = is_left ?
//                (parent->right ? parent->right->height : -1) :
//                (parent->left ? parent->left->height : -1);
//
//            int sibling_upward = (sibling_height >= 0) ? sibling_height + 1 : 0;
//
//            node->upward_max = 1 + std::max(parent_upward, sibling_upward);
//
//            if (node->upward_max < 0) {
//                node->upward_max = 0;
//            }
//        }
//
//        computeUpwardMax(node->left.get(), node->upward_max, node, true);
//        computeUpwardMax(node->right.get(), node->upward_max, node, false);
//    }
//
//    void computeMetrics(Node* node) {
//        if (!node) return;
//
//        int left_h = height(node->left.get());
//        int right_h = height(node->right.get());
//
//        int left_dist = (node->left) ? left_h + 1 : 0;
//        int right_dist = (node->right) ? right_h + 1 : 0;
//
//        node->max_dist = std::max({ left_dist, right_dist, node->upward_max });
//
//        long long through1 = static_cast<long long>(left_dist) + right_dist;
//        long long through2 = static_cast<long long>(left_dist) + node->upward_max;
//        long long through3 = static_cast<long long>(right_dist) + node->upward_max;
//
//        auto safe_max = [](long long a, long long b, long long c) -> int {
//            long long max_val = std::max({ a, b, c });
//            if (max_val > std::numeric_limits<int>::max()) {
//                return std::numeric_limits<int>::max();
//            }
//            if (max_val < std::numeric_limits<int>::min()) {
//                return std::numeric_limits<int>::min();
//            }
//            return static_cast<int>(max_val);
//            };
//
//        node->max_path_through = safe_max(through1, through2, through3);
//
//        computeMetrics(node->left.get());
//        computeMetrics(node->right.get());
//    }
//
//    void findCandidates(const Node* node) {
//        if (!node) return;
//
//        if (node->max_dist >= 0 && node->max_dist < k &&
//            node->max_path_through >= 0 && node->max_path_through < k) {
//            candidates.push_back(node->key);
//        }
//
//        findCandidates(node->left.get());
//        findCandidates(node->right.get());
//    }
//
//    Node* findMin(Node* node) const {
//        if (!node) return nullptr;
//        while (node->left) {
//            node = node->left.get();
//        }
//        return node;
//    }
//
//    std::unique_ptr<Node> rightDelete(std::unique_ptr<Node> node, int key) {
//        if (!node) return nullptr;
//
//        if (key < node->key) {
//            node->left = rightDelete(std::move(node->left), key);
//        }
//        else if (key > node->key) {
//            node->right = rightDelete(std::move(node->right), key);
//        }
//        else {
//            if (!node->left && !node->right) {
//                return nullptr;
//            }
//            else if (!node->left) {
//                return std::move(node->right);
//            }
//            else if (!node->right) {
//                return std::move(node->left);
//            }
//            else {
//                Node* minNode = findMin(node->right.get());
//                if (!minNode) {
//                    node->key = node->right->key;
//                    node->right = std::move(node->right->right);
//                }
//                else {
//                    node->key = minNode->key;
//                    node->right = rightDelete(std::move(node->right), minNode->key);
//                }
//            }
//        }
//        return node;
//    }
//
//    void preorder(const Node* node, std::vector<int>& result) const {
//        if (node) {
//            result.push_back(node->key);
//            preorder(node->left.get(), result);
//            preorder(node->right.get(), result);
//        }
//    }
//
//public:
//    BST() : root(nullptr), k(0) {}
//
//    void insert(int key) {
//        if (!root) {
//            root = std::make_unique<Node>(key);
//            return;
//        }
//
//        Node* current = root.get();
//        Node* parent = nullptr;
//        bool is_left = false;
//
//        while (current) {
//            parent = current;
//            if (key < current->key) {
//                if (!current->left) {
//                    current->left = std::make_unique<Node>(key);
//                    return;
//                }
//                current = current->left.get();
//                is_left = true;
//            }
//            else if (key > current->key) {
//                if (!current->right) {
//                    current->right = std::make_unique<Node>(key);
//                    return;
//                }
//                current = current->right.get();
//                is_left = false;
//            }
//            else {
//                return;
//            }
//        }
//    }
//
//    void process(int k_val) {
//        if (k_val < 0) {
//            k = 0;
//        }
//        else {
//            k = k_val;
//        }
//
//        candidates.clear();
//
//        if (!root) return;
//
//        computeHeights(root.get());
//        computeUpwardMax(root.get(), 0, nullptr, false);
//        computeMetrics(root.get());
//        findCandidates(root.get());
//    }
//
//    void deleteMaxCandidate() {
//        if (candidates.empty()) return;
//
//        auto max_it = std::max_element(candidates.begin(), candidates.end());
//        if (max_it != candidates.end()) {
//            int max_key = *max_it;
//            root = rightDelete(std::move(root), max_key);
//        }
//        candidates.clear();
//    }
//
//    std::vector<int> getPreorder() const {
//        std::vector<int> result;
//        if (root) {
//            preorder(root.get(), result);
//        }
//        return result;
//    }
//
//    bool isEmpty() const {
//        return !root;
//    }
//
//    BST(const BST&) = delete;
//    BST& operator=(const BST&) = delete;
//
//    BST(BST&&) = default;
//    BST& operator=(BST&&) = default;
//};
//
//int main() {
//    std::ifstream in("tst.in");
//    std::ofstream out("tst.out");
//
//    if (!in.is_open()) {
//        out << "Error opening input file" << std::endl;
//        return 1;
//    }
//
//    if (!out.is_open()) {
//        return 1;
//    }
//
//    int k;
//    if (!(in >> k)) {
//        out << "Empty" << std::endl;
//        return 0;
//    }
//
//    BST tree;
//    int key;
//
//    while (in >> key) {
//        if (!in.fail()) {
//            tree.insert(key);
//        }
//        else {
//            in.clear();
//            in.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
//        }
//    }
//
//    tree.process(k);
//    tree.deleteMaxCandidate();
//
//    if (tree.isEmpty()) {
//        out << "Empty" << std::endl;
//    }
//    else {
//        std::vector<int> preorder = tree.getPreorder();
//        for (size_t i = 0; i < preorder.size(); ++i) {
//            out << preorder[i];
//            if (i < preorder.size() - 1) {
//                out << std::endl;
//            }
//        }
//        if (preorder.empty()) {
//            out << std::endl;
//        }
//    }
//
//    return 0;
//}