// src/main/java/Payroll/Taxable.java
package Payroll;

@FunctionalInterface
public interface Taxable {
    double calculateTax(double grossPay);
    
    default double calculateNetPay(double grossPay) {
        return grossPay - calculateTax(grossPay);
    }
    
    static void validateGrossPay(double grossPay) {
        if (grossPay < 0) {
            throw new IllegalArgumentException("Gross pay cannot be negative");
        }
    }
}