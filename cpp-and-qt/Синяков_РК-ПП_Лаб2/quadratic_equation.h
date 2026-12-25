#pragma once
#include "equation.h"

class quadratic_equation : public equation 
{
	double m_a;
	double m_b;
	double m_c;
public:
	quadratic_equation(double a, double b, double c);
	std::pair<double, double> solve() const override;
	std::ostream& print(std::ostream& out) const override;
	std::string Get_Class() const override {
		return "quadratic_equation";
	}
	double Get_a() const {
		return m_a;
	}
	double Get_b() const override {
		return m_b;
	}
};