// src/main/java/payroll/service/PayrollService.java
package Payroll;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.Arrays;

public class PayrollService {
    private final List<Employee> employees = new CopyOnWriteArrayList<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(
        Runtime.getRuntime().availableProcessors()
    );
    
    public void addEmployee(Employee employee) {
        Objects.requireNonNull(employee, "Employee cannot be null");
        employees.add(employee);
    }
    
    public CompletableFuture<List<Payslip>> processPayroll(LocalDate payDate) {
        List<Callable<Payslip>> tasks = employees.stream()
            .map(emp -> (Callable<Payslip>)() -> processEmployee(emp, payDate))
            .toList();
            
        try {
            List<Future<Payslip>> futures = executor.invokeAll(tasks);
            
            // Convert List<Future<Payslip>> to CompletableFuture<?>[]
            @SuppressWarnings("unchecked")
            CompletableFuture<Payslip>[] completableFutures = futures.stream()
                .map(future -> CompletableFuture.supplyAsync(() -> {
                    try {
                        return future.get();
                    } catch (Exception e) {
                        throw new RuntimeException("Error getting future result", e);
                    }
                }, executor))
                .toArray(CompletableFuture[]::new);
                
            return CompletableFuture.allOf(completableFutures)
                .thenApply(v -> Arrays.stream(completableFutures)
                    .map(CompletableFuture::join)
                    .filter(Objects::nonNull)
                    .toList());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Payroll processing interrupted", e);
        }
    }
    
    private Payslip getFutureResult(Future<Payslip> future) {
        try {
            return future.get();
        } catch (Exception e) {
            System.err.println("Error processing employee: " + e.getMessage());
            return null;
        }
    }
    
    private Payslip processEmployee(Employee employee, LocalDate payDate) {
        double grossPay = employee.calculatePay();
        double tax = employee.calculateTax(grossPay);
        double netPay = grossPay - tax;
        
        return new Payslip(employee, grossPay, tax, netPay, payDate);
    }
    
    public Map<Department, Double> averageSalaryByDepartment() {
        return employees.stream()
            .collect(Collectors.groupingBy(
                Employee::dept,
                Collectors.averagingDouble(Employee::calculatePay)
            ));
    }
    
    public Map<Boolean, List<Employee>> partitionBySalaryThreshold(double threshold) {
        return employees.stream()
            .collect(Collectors.partitioningBy(
                emp -> emp.calculatePay() >= threshold
            ));
    }
    
    public void processHighEarners() {
        employees.stream()
            .filter(emp -> emp.calculatePay() > 50000)
            .sorted(Comparator.comparing(Employee::calculatePay).reversed())
            .limit(10)
            .forEach(emp -> System.out.println(
                "%s (%s): $%,.2f".formatted(
                    emp.name(), 
                    emp.dept().getDisplayName(), 
                    emp.calculatePay()
                )
            ));
    }
    
    public void initializeWithSampleData() {
        // Add sample employees
        addEmployee(Employee.createSalaried(
            "M001", 
            "John Manager", 
            Department.MANAGEMENT, 
            100000, 
            LocalDate.now().minusYears(2)
        ));
        
        addEmployee(Employee.createHourly(
            "E001",
            "Alice Developer",
            Department.IT,
            50.0,
            45,
            LocalDate.now().minusMonths(6)
        ));
        
        addEmployee(Employee.createSalaried(
            "E002",
            "Bob Sales",
            Department.SALES,
            75000,
            LocalDate.now().minusYears(1)
        ));
    }
    
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}