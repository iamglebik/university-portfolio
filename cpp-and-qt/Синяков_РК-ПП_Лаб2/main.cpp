#include <iostream>
#include "quadratic_equation.h"
#include "linear_equation.h"
#include <functional>
#include <algorithm>

int main()
{
	std::vector<std::reference_wrapper<equation>> vector_of_equations;
	
	linear_equation one(2, -4);
	linear_equation two(0, -2);
	linear_equation three(0, 0);
	linear_equation four(2, 5);
	linear_equation five(-1, 7);
	quadratic_equation six(1, -4, 4);
	quadratic_equation seven(-1, 4, -3);
	quadratic_equation eight(1, 4, 5);
	quadratic_equation nine(1, -6, 9);
	quadratic_equation ten(1, 2, 1);
	vector_of_equations.push_back(one);
	vector_of_equations.push_back(two);
	vector_of_equations.push_back(three);
	vector_of_equations.push_back(four);
	vector_of_equations.push_back(five);
	vector_of_equations.push_back(six);
	vector_of_equations.push_back(seven);
	vector_of_equations.push_back(eight);
	vector_of_equations.push_back(nine);
	vector_of_equations.push_back(ten);
	for (auto& eq : vector_of_equations) {
		try {
			std::cout << "Equation: ";
			eq.get().print(std::cout);
			std::cout << "Solution: ";
			if (eq.get().solve().first == eq.get().solve().second) std::cout << eq.get().solve().first << std::endl;
			else std::cout << eq.get().solve().first << ' ' << eq.get().solve().first << std::endl;
		}
		catch (std::invalid_argument& ex) {
			std::cout << ex.what() << std::endl;
		}
	}
	int equations_with_infinite_number_of_solutions = 0;
	bool flag = true;
	std::cout << "Equations without solutions: " << std::endl;
	for (auto& data : vector_of_equations) {
		try {
			data.get().solve();
		}
		catch (std::invalid_argument& ex) {
			if (std::string(ex.what()) == "There are no solutions to your equation") {
				data.get().print(std::cout);
				flag = false;
			}
			else if (std::string(ex.what()) == "There are an infinite number of solutions to the equation") equations_with_infinite_number_of_solutions++;
		}
	}
	if (flag) std::cout << "All equations have solutions" << std::endl;
	std::cout << "Number of equations with an infinite number of solutions: " << equations_with_infinite_number_of_solutions << std::endl;
	std::sort(vector_of_equations.begin(), vector_of_equations.end(), [](std::reference_wrapper<equation>& first, std::reference_wrapper<equation>& second) {
		return first.get().Get_a() < second.get().Get_a();
		});
	std::cout << "Quadratic equations with negative discriminant: " << std::endl;
	flag = true;
	for (auto& data : vector_of_equations) {
		if (data.get().Get_Class() == "quadratic_equation") {
			try {
				data.get().solve();
			}
			catch (std::invalid_argument& ex) {
				data.get().print(std::cout);
				flag = false;
			}
		}
	}
		if (flag) std::cout << "All equations have positive discriminant" << std::endl;
		flag = true;
		std::cout << "All quadratic equations whose graphs point downwards: " << std::endl;
		for (auto& data : vector_of_equations) {
			if (data.get().Get_Class() == "quadratic_equation") {
				if (data.get().Get_a() < 0) data.get().print(std::cout);
				flag = false;
			}
		}
		if (flag) std::cout << "All quadratic equations have branches pointing upwards" << std::endl;
		std::cout << "All quadratic equations that are a perfect square: " << std::endl;
		flag = true;
		std::vector<std::reference_wrapper<equation>> perfect_square;
		for (auto& data : vector_of_equations) {
			if (data.get().Get_Class() == "quadratic_equation") {
				try{
					if (data.get().solve().first == data.get().solve().second) {
						data.get().print(std::cout);
						flag = false;
					}
				}
				catch (...) {}
			}
		}
		if (flag) std::cout << "You don't have perfect squares" << std::endl;
		std::sort(vector_of_equations.begin(), vector_of_equations.end(), [](std::reference_wrapper<equation>& first, std::reference_wrapper<equation>& second) {
			return first.get().Get_b() > second.get().Get_b();
			});
		std::cout << "All linear equations for which b > a:" << std::endl;
			flag = true;
		for (auto data : vector_of_equations) {
			if (data.get().Get_Class() == "linear_equation" && data.get().Get_b() > data.get().Get_a()) {
				data.get().print(std::cout);
				flag = false;
			}
		}
		if (flag) std::cout << "You don't have such equations" << std::endl;
}