// src/main/java/Payroll/Department.java
package Payroll;

import java.util.Comparator;

public enum Department {
    HR("Human Resources"),
    IT("Information Technology"),
    SALES("Sales"),
    FINANCE("Finance"),
    MANAGEMENT("Management");
    
    private final String displayName;
    
    Department(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public static final Comparator<Department> BY_NAME = 
        Comparator.comparing(Department::name);
    
    public static final Comparator<Department> BY_DISPLAY_NAME = 
        Comparator.comparing(Department::getDisplayName);
}