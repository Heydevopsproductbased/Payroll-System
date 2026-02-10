// src/main/java/payroll/model/Employee.java
package Payroll;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

public sealed interface Employee extends Taxable
    permits Employee.Salaried, Employee.Hourly {

    String id();
    String name();
    Department dept();
    LocalDate hireDate();
    
    double calculatePay();
    double calculateOvertime();
    
    default long yearsOfService() {
        return ChronoUnit.YEARS.between(hireDate(), LocalDate.now());
    }
    
    static Employee createSalaried(String id, String name, Department dept, 
                                 double salary, LocalDate hireDate) {
        return new Salaried(id, name, dept, salary, hireDate);
    }
    
    static Employee createHourly(String id, String name, Department dept, 
                               double rate, int hours, LocalDate hireDate) {
        return new Hourly(id, name, dept, rate, hours, hireDate);
    }
    
    static Comparator<Employee> byName() {
        return Comparator.comparing(Employee::name);
    }
    
    static Comparator<Employee> byHireDate() {
        return Comparator.comparing(Employee::hireDate);
    }
    
    static Comparator<Employee> byPay() {
        return Comparator.comparing(Employee::calculatePay);
    }
    
    record Salaried(String id, String name, Department dept, 
                   double salary, LocalDate hireDate) implements Employee {
        
        @Override
        public double calculatePay() {
            return salary / 12; // Monthly pay
        }
        
        @Override
        public double calculateOvertime() {
            return 0;
        }
        
        @Override
        public double calculateTax(double grossPay) {
            if (grossPay <= 50000) return grossPay * 0.20;
            if (grossPay <= 100000) return 10000 + (grossPay - 50000) * 0.30;
            return 25000 + (grossPay - 100000) * 0.40;
        }
    }
    
    record Hourly(String id, String name, Department dept, 
                 double rate, int hours, LocalDate hireDate) implements Employee {
        
        @Override
        public double calculatePay() {
            int regularHours = Math.min(hours, 40);
            int overtimeHours = Math.max(0, hours - 40);
            return (regularHours * rate) + (overtimeHours * rate * 1.5);
        }
        
        @Override
        public double calculateOvertime() {
            return Math.max(0, hours - 40) * rate * 0.5;
        }
        
        @Override
        public double calculateTax(double grossPay) {
            return grossPay * 0.22;
        }
    }
    
    default String getEmployeeType() {
        return switch (this) {
            case Salaried _ -> "Salaried Employee";
            case Hourly _ -> "Hourly Employee";
        };
    }
}