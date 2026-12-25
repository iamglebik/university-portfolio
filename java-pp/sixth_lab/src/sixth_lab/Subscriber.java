package sixth_lab;

import java.io.Serializable;

public class Subscriber implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String number;
    private String lastName;
    private String firstName;
    private String middleName;
    private String address;
    private String creditCardNumber;
    private double debit;
    private double credit;
    private int localCallTime;
    private int longDistanceCallTime;

    public Subscriber(String number, String lastName, String firstName, String middleName,
                     String address, String creditCardNumber, double debit, double credit,
                     int localCallTime, int longDistanceCallTime) {
        setNumber(number);
        setLastName(lastName);
        setFirstName(firstName);
        setMiddleName(middleName);
        setAddress(address);
        setCreditCardNumber(creditCardNumber);
        setDebit(debit);
        setCredit(credit);
        setLocalCallTime(localCallTime);
        setLongDistanceCallTime(longDistanceCallTime);
    }

    public String getNumber() { return number; }
    public void setNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер не может быть пустым");
        }
        this.number = number.trim();
    }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Фамилия не может быть пустой");
        }
        this.lastName = lastName.trim();
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) {
        this.firstName = (firstName != null) ? firstName.trim() : "";
    }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) {
        this.middleName = (middleName != null) ? middleName.trim() : "";
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Адрес не может быть пустым");
        }
        this.address = address.trim();
    }

    public String getCreditCardNumber() { return creditCardNumber; }
    public void setCreditCardNumber(String creditCardNumber) {
        this.creditCardNumber = (creditCardNumber != null) ? creditCardNumber.trim() : "";
    }

    public double getDebit() { return debit; }
    public void setDebit(double debit) {
        this.debit = debit;
    }

    public double getCredit() { return credit; }
    public void setCredit(double credit) {
        this.credit = credit;
    }

    public int getLocalCallTime() { return localCallTime; }
    public void setLocalCallTime(int localCallTime) {
        if (localCallTime < 0) {
            throw new IllegalArgumentException("Время городских разговоров не может быть отрицательным");
        }
        this.localCallTime = localCallTime;
    }

    public int getLongDistanceCallTime() { return longDistanceCallTime; }
    public void setLongDistanceCallTime(int longDistanceCallTime) {
        if (longDistanceCallTime < 0) {
            throw new IllegalArgumentException("Время междугородних разговоров не может быть отрицательным");
        }
        this.longDistanceCallTime = longDistanceCallTime;
    }

    @Override
    public String toString() {
        return String.format(
            "Номер: %s, ФИО: %s %s %s, Адрес: %s, Карта: %s, " +
            "Дебет: %.2f, Кредит: %.2f, Время городских: %d мин, Время междугородних: %d мин",
            number, lastName, firstName, middleName, address, creditCardNumber,
            debit, credit, localCallTime, longDistanceCallTime
        );
    }
}