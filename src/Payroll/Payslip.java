// src/main/java/Payroll/Payslip.java
package Payroll;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.Objects;

public record Payslip(Employee employee, double grossPay, 
                     double tax, double netPay, LocalDate payDate) {
    
    public Payslip {
        if (grossPay < 0 || tax < 0 || netPay < 0) {
            throw new IllegalArgumentException("Pay values cannot be negative");
        }
        if (payDate == null) {
            throw new IllegalArgumentException("Pay date cannot be null");
        }
    }
    
    public String toLocalizedString(Locale locale) {
        ResourceBundle messages = ResourceBundle.getBundle(
            "Payroll.PayslipMessages", 
            Objects.requireNonNullElse(locale, Locale.getDefault())
        );
        
        return MessageFormat.format(
            messages.getString("payslip.format"),
            employee.name(),
            employee.id(),
            employee.dept().getDisplayName(),
            grossPay,
            tax,
            netPay,
            payDate.format(DateTimeFormatter.ofPattern(
                messages.getString("date.format"),
                locale
            ))
        );
    }
    
    @Override
    public String toString() {
        return toLocalizedString(Locale.getDefault());
    }
}