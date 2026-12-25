package fourth_lab;

import java.util.*;

public class Account implements Comparable<Account>, Iterable<Object> {
    private String ownerName;
    private String accountNumber;
    private String currency;
    private double annualPercentage;
    private double amount;
    private String compareField;

    public Account(String ownerName, String accountNumber, String currency, 
                  double annualPercentage, double amount) {
        setOwnerName(ownerName);
        setAccountNumber(accountNumber);
        setCurrency(currency);
        setAnnualPercentage(annualPercentage);
        setAmount(amount);
        this.compareField = "ownerName";
    }

    public Account(String data) {
        fromString(data);
        this.compareField = "ownerName";
    }

    public String getOwnerName() { return ownerName; }
    
    public void setOwnerName(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО владельца не может быть пустым");
        }
        this.ownerName = ownerName.trim();
    }

    public String getAccountNumber() { return accountNumber; }
    
    public void setAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер счёта не может быть пустым");
        }
        this.accountNumber = accountNumber.trim();
    }

    public String getCurrency() { return currency; }
    
    public void setCurrency(String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("Валюта счёта не может быть пустой");
        }
        this.currency = currency.trim();
    }

    public double getAnnualPercentage() { return annualPercentage; }
    
    public void setAnnualPercentage(double annualPercentage) {
        if (annualPercentage < 0) {
            throw new IllegalArgumentException("Годовой процент не может быть отрицательным");
        }
        this.annualPercentage = annualPercentage;
    }

    public double getAmount() { return amount; }
    
    public void setAmount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Сумма не может быть отрицательной");
        }
        this.amount = amount;
    }

    public void setCompareField(String field) {
        if (!Arrays.asList("ownerName", "accountNumber", "currency", "annualPercentage", "amount").contains(field)) {
            throw new IllegalArgumentException("Недопустимое поле для сравнения: " + field);
        }
        this.compareField = field;
    }
    
    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма для снятия должна быть положительной");
        }
        if (amount > this.amount) {
            throw new IllegalArgumentException("Недостаточно средств на счете");
        }
        this.amount -= amount;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма для пополнения должна быть положительной");
        }
        this.amount += amount;
    }

    public void accrueInterest(int months) {
        if (months <= 0) {
            throw new IllegalArgumentException("Период должен быть положительным");
        }
        double monthlyRate = annualPercentage / 12 / 100;
        double interest = amount * monthlyRate * months;
        this.amount += interest;
    }

    @Override
    public int compareTo(Account other) {
        switch (compareField) {
            case "ownerName":
                return this.ownerName.compareTo(other.ownerName);
            case "accountNumber":
                return this.accountNumber.compareTo(other.accountNumber);
            case "currency":
                return this.currency.compareTo(other.currency);
            case "annualPercentage":
                return Double.compare(this.annualPercentage, other.annualPercentage);
            case "amount":
                return Double.compare(this.amount, other.amount);
            default:
                return this.ownerName.compareTo(other.ownerName);
        }
    }

    public static Comparator<Account> getComparator(String field) {
        return (acc1, acc2) -> {
            switch (field) {
                case "ownerName":
                    return acc1.ownerName.compareTo(acc2.ownerName);
                case "accountNumber":
                    return acc1.accountNumber.compareTo(acc2.accountNumber);
                case "currency":
                    return acc1.currency.compareTo(acc2.currency);
                case "annualPercentage":
                    return Double.compare(acc1.annualPercentage, acc2.annualPercentage);
                case "amount":
                    return Double.compare(acc1.amount, acc2.amount);
                default:
                    return acc1.ownerName.compareTo(acc2.ownerName);
            }
        };
    }

    @Override
    public Iterator<Object> iterator() {
        List<Object> fields = Arrays.asList(ownerName, accountNumber, currency, annualPercentage, amount);
        return fields.iterator();
    }

    @Override
    public String toString() {
        return String.format("%s|%s|%s|%.2f|%.2f", 
            ownerName, accountNumber, currency, annualPercentage, amount);
    }

	public void fromString(String data) {
	    if (data == null || data.trim().isEmpty()) {
	        throw new IllegalArgumentException("Строка данных не может быть пустой");
	    }
	    
	    String[] parts = data.split("\\|");
	    if (parts.length != 5) {
	        throw new IllegalArgumentException("Неверный формат данных. Ожидается: ФИО|номер|валюта|процент|сумма");
	    }
	    
	    try {
	        setOwnerName(parts[0]);
	        setAccountNumber(parts[1]);
	        setCurrency(parts[2]);
	        
	        String percentageStr = parts[3].replace(',', '.');
	        String amountStr = parts[4].replace(',', '.');
	        
	        setAnnualPercentage(Double.parseDouble(percentageStr));
	        setAmount(Double.parseDouble(amountStr));
	    } catch (NumberFormatException e) {
	        throw new IllegalArgumentException("Неверный формат числовых данных", e);
	    }
	}

    public double calculateAnnualInterest() {
        return amount * annualPercentage / 100;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return accountNumber.equals(account.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }
}

