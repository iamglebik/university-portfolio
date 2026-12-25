#include <iostream>
#include "quadratic_equation.h"

quadratic_equation::quadratic_equation(double a, double b, double c) :
	m_a{ a }, m_b{ b }, m_c{ c } {
	if (m_a == 0) throw std::invalid_argument("The coefficient a cannot be equal to zero");
}

std::ostream& quadratic_equation::print(std::ostream& out) const {
	if (m_a == 1) out << "x^2";
	else if (m_a == -1) out << "-x^2";
	else out << m_a << "x^2";
	if (m_b > 0) out << " + " << m_b << 'x';
	else if (m_b < 0) out << " - " << abs(m_b) << 'x';
	if (m_c > 0) out << " + " << m_c;
	else if (m_c < 0) out << " - " << abs(m_c);
	out << " = 0" << std::endl;
	return out;
}

std::pair<double, double> quadratic_equation::solve() const {
	double discriminant = m_b * m_b - 4 * m_a * m_c;
	if (discriminant < 0) throw std::invalid_argument("There are no solutions to your equation");
	return std::make_pair((- m_b + sqrt(discriminant))/ (2 * m_a), (- m_b - sqrt(discriminant)) / (2 * m_a));
}