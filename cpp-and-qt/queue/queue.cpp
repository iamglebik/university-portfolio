#include <iostream>
#include <fstream>
#include <random>
#include <vector>
#include <algorithm>
#include <cmath>
#include <sstream>

const int INF = (int)1e9;

int main() {
    std::ifstream inputFile("stdin.txt");
    std::ofstream outputFile("stdout.txt");

    if (!inputFile.is_open()) {
        std::cerr << "Error opening input file stdin.txt" << std::endl;
        return 1;
    }

    if (!outputFile.is_open()) {
        std::cerr << "Error opening output file stdout.txt" << std::endl;
        return 1;
    }

    int n;
    std::string line;

    // Читаем количество людей из первой строки
    if (std::getline(inputFile, line)) {
        std::stringstream ss(line);
        ss >> n;
    }
    else {
        std::cerr << "Error reading number of people from input file" << std::endl;
        return 1;
    }

    std::vector<std::string> lastName(n + 1);
    std::vector<std::string> firstName(n + 1);
    std::vector<int> a((n + 1) * (n + 1));
    std::vector<int> original_indices(n + 1);
    std::vector<int> permutation_indices(n + 1);

    for (int i = 1; i <= n; ++i) {
        if (!std::getline(inputFile, line)) {
            std::cerr << "Error reading data for person " << i << " from input file" << std::endl;
            return 1;
        }
        std::stringstream ss(line);
        original_indices[i] = i;
        permutation_indices[i] = i;
        ss >> lastName[i] >> firstName[i];
        for (int j = 1; j <= n; ++j) {
            double x;
            ss >> x;
            a[i * (n + 1) + j] = -(int)round(x * 10);
        }
    }


    const int SEED = 1 ^ 13042001;
    std::mt19937 gen(SEED);
    for (int i = 1; i <= n; ++i) {
        std::uniform_int_distribution<> uid(1, i);
        int j = uid(gen);
        for (int k = 0; k <= n; k++)
            std::swap(a[i * (n + 1) + k], a[j * (n + 1) + k]);
        std::swap(permutation_indices[i], permutation_indices[j]);
    }

    // Implementation of the Hungarian Algorithm
    std::vector<int> u(n + 1, 0), v(n + 1, 0), p(n + 1, 0), way(n + 1, 0);
    for (int i = 1; i <= n; ++i) {
        p[0] = i;
        int j0 = 0;
        std::vector<int> minv(n + 1, INF);
        std::vector<bool> used(n + 1, false);
        do {
            used[j0] = true;
            int i0 = p[j0], delta = INF, j1;
            for (int j = 1; j <= n; ++j) {
                if (!used[j]) {
                    int cur = a[i0 * (n + 1) + j] - u[i0] - v[j];
                    if (cur < minv[j]) {
                        minv[j] = cur;
                        way[j] = j0;
                    }
                    if (minv[j] < delta) {
                        delta = minv[j];
                        j1 = j;
                    }
                }
            }
            for (int j = 0; j <= n; ++j) {
                if (used[j]) {
                    u[p[j]] += delta;
                    v[j] -= delta;
                }
                else
                    minv[j] -= delta;
            }
            j0 = j1;
        } while (p[j0] != 0);
        do {
            int j1 = way[j0];
            p[j0] = p[j1];
            j0 = j1;
        } while (j0);
    }

    for (int i = 1; i <= n; ++i) {
        int original_index = original_indices[permutation_indices[p[i]]];
        outputFile << i << ". " << lastName[original_index] << " " << firstName[original_index] << std::endl;

    }

    inputFile.close();
    outputFile.close();
    return 0;
}
