"use strict"; 

var lab1models;

if (lab1models === undefined) {
  lab1models = {};
}

lab1models.myDataModel = function () {
  return [
    { id: 1, name: "Tesla Model S" },
    { id: 2, name: "BMW X5" },
    { id: 3, name: "Toyota Camry" },
    { id: 4, name: "Ford Mustang" },
    { id: 5, name: "Chevrolet Corvette" },
    { id: 6, name: "Hyundai Tucson" },
    { id: 7, name: "Mercedes-Benz E-Class" },
    { id: 8, name: "Audi Q7" },
    { id: 9, name: "Volkswagen Golf" },
    { id: 10, name: "Porsche 911" }
  ];
};