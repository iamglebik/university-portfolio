#include "linear_equation.h"
#include <stdexcept>
#include <iostream>

linear_equation::linear_equation(double a, double b)
	: m_a{a}, m_b{b}
{}

std::ostream& linear_equation::print(std::ostream& out) const
{
	if (m_a == 1) out << 'x';
	else if (m_a == -1) out << "-x";
	else out << m_a << 'x';
	if (m_b > 0) out << " + " << m_b;
	else if (m_b < 0) out << " - " << abs(m_b);
	out << " = 0" << std::endl;
	return out;
}

std::pair<double, double> linear_equation::solve() const {
	if (m_a == 0 && m_b != 0) throw std::invalid_argument("There are no solutions to your equation");
	else if (m_a == 0 && m_b == 0) throw std::invalid_argument("There are an infinite number of solutions to the equation");
	return std::make_pair(-m_b/m_a, -m_b/m_a);
}