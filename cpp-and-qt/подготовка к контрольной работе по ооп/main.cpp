#include <iostream>
#include <string>
#include <fstream>
#include <stdexcept>
#include <vector>
#include <functional>
enum class_arttefacts {
	artefact1,
	artefact2,
	dildo
};
enum class_state {
	normal,
	paralised,
	dead
};
const enum class_race {
	man,
	dwarf,
	elf
};

class character {
	static int ID_Repository;
	const int ID;
	static int NewID() {
	return (ID_Repository++);
	}
	std::string name;
	class_state state;
	const class_race race;
	bool opportunity;
	int real;
public:
	character(std::string name_of_character, class_state state_of_character, class_race race_of_character, bool opportunity_of_move, int real_obj) : 
		ID(NewID()), name(name_of_character), state(state_of_character), race(race_of_character), opportunity(opportunity_of_move), real(real_obj){};
	character(const character& other) : ID(NewID()), race(other.race), name(other.name), state(other.state), opportunity(other.opportunity), real(other.real) {
	}
	int Get_ID() const {
		return ID;
	}
	character(character&& other) noexcept : ID(other.ID), race(other.race), name(std::move(other.name)), state(other.state), opportunity(other.opportunity), real(other.real) {
		other.state = normal;
		other.opportunity = true;
		other.real = 0;
	}

	std::string Get_Name() const {
		return name;
	}

	void Set_Name(const std::string& new_name) {
		name = new_name;
	}

	std::string Get_State() const {
		if (state == normal) return "normal";
		else if (state == paralised) return "paralised";
		else if (state == dead) return "dead";
		else return "We don't have this state";
	}

	void Set_State(const class_state& new_state) {
		state = new_state;
	}

	std::string Get_Race() const {
		if (race == man) return "man";
		else if (race == dwarf) return "dwarf";
		else if (race == elf) return "elf";
	}

	std::string Get_Opportunity() const {
		if (opportunity) return "you can move";
		else return "you can't move";
	}

	void Set_Opportunity(const bool& new_opportunity) {
		opportunity = new_opportunity;
	}

	int Get_Amount() const {
		return real;
	}

	void Set_Amount(const int& new_real) {
		real = new_real;
	}

	virtual void Get_Class() {
		std::cout << "Character";
	}

	character& operator = (const character& our) {
		if (&our == this) return *this;
		if (this->race != our.race) throw std::invalid_argument ("You can't do this");
		*this = our;
		return *this;
	}

	character& operator = (character&& our) noexcept {
		if (&our == this) return *this;
		name = std::move(our.name);
		state = our.state;
		our.state = normal;
		opportunity = our.opportunity;
		our.opportunity = true;
		real = our.real;
		our.real = 0;
		return *this;
	}

	bool operator < (const character& our) {
		return this->real < our.real;
	}
};

std::ostream& operator << (std::ostream& os, character& object){
	os << object.Get_ID() << std::endl <<
		object.Get_Name() << std::endl <<
		object.Get_Opportunity() << std::endl <<
		object.Get_Race() << std::endl <<
		object.Get_State() << std::endl;
	return os;
}

class magician : public character {
	const int max_mana = 100;
	int mana;
	int artefacts;
	class_arttefacts* massiv_artefacts = nullptr;
public:
	magician(character& our, int our_mana, int our_artefacts) : character(our), mana(our_mana), artefacts(our_artefacts) {
		if (mana > max_mana) throw std::invalid_argument("You too much mana");
		massiv_artefacts = new class_arttefacts[artefacts];
		for (int i = 0; i < artefacts; ++i) {
			massiv_artefacts[i] = artefact1;
		}
	}
	void Get_Class() override {
		std::cout << "Magician";
	}
	~magician(){
		delete[] massiv_artefacts;
	}
};

class vector {
	std::vector<std::reference_wrapper<character>> our_vector;
public:
	vector(std::vector<std::reference_wrapper<character>> our) {
		for (int i = 0; i < our.size(); i++) {
			our_vector[i] = our[i];
		}
	}
};

int character::ID_Repository = 10000;

int main() {
	character a("Gleb", normal, elf, true, 15);
	magician b(a, 25, 15);
	std::vector<std::reference_wrapper<character>> c;
	c.push_back(a);
	c.push_back(b);
	c[0].get().Get_Class();
	std::cout << std::endl;
	c[1].get().Get_Class();
}