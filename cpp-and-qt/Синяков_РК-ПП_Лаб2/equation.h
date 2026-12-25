#pragma once

#include <vector>
#include <stdexcept>
#include <string>

class equation {
public:
	virtual std::pair<double, double> solve() const = 0;
	virtual std::ostream& print(std::ostream& out) const = 0;
	virtual std::string Get_Class() const = 0;
	virtual double Get_a() const = 0;
	virtual double Get_b() const = 0;
};