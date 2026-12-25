#pragma once

#include "equation.h"

class linear_equation: public equation 
{
	double m_a;
	double m_b;
public:
	linear_equation(double our_a, double our_b);
	std::pair<double, double> solve() const override;
	std::ostream& print(std::ostream& out) const override;
	std::string Get_Class() const override {
		return "linear_equation";
	}
	double Get_a() const override {
		return m_a;
	}
	double Get_b() const override {
		return m_b;
	}
};