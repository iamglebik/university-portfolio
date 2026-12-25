#include <iostream>
#include <string>
#include <fstream>
#include <stdexcept>
#include <functional>
#include <vector>

int ID_Repository = 10000;

enum class class_specialisation {
	vrat,
	sash,
	polsash,
	nap
};

class footbolist {
	static int ID_Repository;
	const int ID;
	static int New_ID() {
		return ID_Repository++;
	}
	std::string surname;
	class_specialisation specialisation;
	const int year_of_end;
public:
	footbolist() = delete;
	footbolist(std::string our_surname, class_specialisation our_specialisation, int our_year) : ID(New_ID()), surname(our_surname),
		specialisation(our_specialisation), year_of_end(our_year) {
	}
	footbolist(const footbolist& another) : ID(New_ID()), surname(another.surname), specialisation(another.specialisation), 
		year_of_end(another.year_of_end){}
	footbolist(const footbolist&& another) noexcept : ID(another.ID), surname(std::move(another.surname)), specialisation(another.specialisation),
		year_of_end(another.year_of_end) {
	}
	footbolist& operator = (const footbolist& our) {
		if (&our == this) return *this;
		this->surname = our.surname;
		this->specialisation = our.specialisation;
		return *this;
	}
	footbolist& operator = (const footbolist&& our) noexcept {
		if (&our == this) return *this;
		this->surname = our.surname;
		this->specialisation = our.specialisation;
		return *this;
	}
	bool operator == (const footbolist& another) const {
		return this->specialisation == another.specialisation;
	}


	int Get_ID() const{
		return ID;
	}

	std::string Get_Surname() const {
		return surname;
	}

	void Set_Surname(const std::string& new_sername) {
		this->surname = new_sername;
	}
	class_specialisation Get_Class_Spec() const{
		return specialisation;
	}

	std::string Get_String_Spec() const {
		if (specialisation == class_specialisation::vrat) return "vratar";
		else if (specialisation == class_specialisation::sash) return "sashitnik";
		else if (specialisation == class_specialisation::polsash) return "polysashitnik";
		else if (specialisation == class_specialisation::nap) return "napadayshii";
	}

	void Set_Spec(const class_specialisation& new_spec) {
		this->specialisation = new_spec;
	}

	int Get_Year_of_end() const {
		return year_of_end;
	}
	
	~footbolist() {}
};

int footbolist::ID_Repository = 10000;

std::ostream& operator << (std::ostream& os, const footbolist& our) {
	os << "ID of our footbolist: " << our.Get_ID() << std::endl
		<< "Surname of our footbolist: " << our.Get_Surname() << std::endl
		<< "Specialisation of our footbolist: " << our.Get_String_Spec() << std::endl
		<< "Year the end of contract: " << our.Get_Year_of_end() << std::endl;
	return os;
}

class resulting : public footbolist {
	const int max_col = 100;
	int real_col;
	int* goal_col;
public:
	resulting() = delete;
	resulting(const footbolist& another, int our_real_col, int size, int* massiv) : footbolist(another), real_col(our_real_col) {
		goal_col = new int[size];
		for (int i = 0; i < size; i++) {
			goal_col[i] = massiv[i];
		}
	}
	resulting(const resulting& another) : footbolist(another), real_col(another.real_col) {
		delete goal_col;
		for (int i = 0; i < sizeof(another.goal_col); i++) {
			goal_col[i] = another.goal_col[i];
		}
	}
	resulting& operator = (const resulting& another) {
		this->real_col = another.real_col;
		delete this->goal_col;
		this->goal_col = another.goal_col;
		return *this;
	}

	int Get_Col() const{
		if (this->Get_String_Spec() == "vratar") return goal_col[0];
		else if(this->Get_String_Spec() == "polysashitnik") return goal_col[1];
		else if (this->Get_String_Spec() == "sashitnik") return goal_col[2];
		else if (this->Get_String_Spec() == "napadayshii") return goal_col[3];
	}

	int Get_Real_Col() const{
		return real_col;
	}
	void Set_Real_Col(const int& our_col) {
		if (our_col > max_col) throw std::invalid_argument("You enter too much amount");
	}

	~resulting() {
		delete goal_col;
	}

};

std::ostream& operator << (std::ostream& os, const resulting& our) {
	os << "ID of our footbolist: " << our.Get_ID() << std::endl
		<< "Surname of our footbolist: " << our.Get_Surname() << std::endl
		<< "Specialisation of our footbolist: " << our.Get_String_Spec() << std::endl
		<< "Year the end of contract: " << our.Get_Year_of_end() << std::endl
		<< "Real amount of games: " << our.Get_Real_Col() << std::endl
		<< "Amount of goals from this footbolist: " << our.Get_Col() << std::endl;
	return os;
}

class vector_of_footbolists {
	std::vector<std::reference_wrapper<footbolist>> vec;
public:
	vector_of_footbolists(const std::vector<std::reference_wrapper<footbolist>>& our_vec) : vec(our_vec) {}
};

int main() {
	try {
		footbolist a("Sakovich", class_specialisation::nap, 2025);
		footbolist b(a);
		footbolist c = a;
		std::cout << a << b << c;
		int* massiv = new int[4];
		massiv[0] = 2;
		massiv[1] = 8;
		massiv[2] = 6;
		massiv[3] = 4;
		resulting d(a, 20, sizeof(massiv), massiv);
		resulting f(d);
		std::cout << d;
	}
	catch (std::invalid_argument& error) {
		std::cout << error.what();
	}
}