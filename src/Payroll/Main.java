// src/main/java/Payroll/Main.java
package Payroll;

// All classes are in the same Payroll package

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class Main {
    
    public static void main(String[] args) {
        System.out.println("Payroll System - OOP2 Assignment");
        
        // Initialize services
        PayrollService payrollService = new PayrollService();
        
        try {
            // Initialize with sample data
            payrollService.initializeWithSampleData();
            
            // Process payroll concurrently
            System.out.println("\nProcessing payroll...");
            CompletableFuture<List<Payslip>> payslipsFuture = 
                payrollService.processPayroll(LocalDate.now());
            
            // When complete, save payslips and show analytics
            payslipsFuture.thenAccept(payslips -> {
                try {
                    // Save payslips with US locale
                    FileUtils.savePayslips(payslips, Locale.US);
                    System.out.println("Saved " + payslips.size() + " payslips");
                    
                    // Show analytics
                    showAnalytics(payrollService);
                    
                } catch (Exception e) {
                    System.err.println("Error processing payslips: " + e.getMessage());
                    e.printStackTrace();
                }
            }).join(); // Wait for completion in this example
            
        } finally {
            payrollService.shutdown();
        }
    }
    
    private static void showAnalytics(PayrollService service) {
        System.out.println("\n=== Payroll Analytics ===");
        
        // Average salary by department
        System.out.println("\nAverage Salary by Department:");
        service.averageSalaryByDepartment().forEach((dept, avg) -> 
            System.out.printf("%-20s: $%,.2f%n", dept.getDisplayName(), avg)
        );
        
        // High earners
        System.out.println("\nTop Earners:");
        service.processHighEarners();
        
        // Salary distribution
        System.out.println("\nSalary Distribution:");
        var salaryGroups = service.partitionBySalaryThreshold(50000);
        System.out.printf("High earners (>= $50,000): %d%n", 
            salaryGroups.get(true).size());
        System.out.printf("Other employees: %d%n", 
            salaryGroups.get(false).size());
    }
}