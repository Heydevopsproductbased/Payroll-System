// src/main/java/payroll/util/FileUtils.java
package Payroll;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class FileUtils {
    private static final Path OUTPUT_DIR = Path.of("payslips");
    
    public static void savePayslips(List<Payslip> payslips, Locale locale) throws IOException {
        if (!Files.exists(OUTPUT_DIR)) {
            Files.createDirectories(OUTPUT_DIR);
        }
        
        for (Payslip payslip : payslips) {
            String filename = String.format("payslip_%s_%s.txt", 
                payslip.employee().id(), 
                payslip.payDate().toString()
            );
            
            Path file = OUTPUT_DIR.resolve(filename);
            Files.writeString(
                file,
                payslip.toLocalizedString(locale),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
            );
        }
    }
    
    public static List<String> listPayslipFiles() throws IOException {
        if (!Files.exists(OUTPUT_DIR)) {
            return List.of();
        }
        
        try (var files = Files.list(OUTPUT_DIR)) {
            return files
                .filter(Files::isRegularFile)
                .map(Path::getFileName)
                .map(Path::toString)
                .collect(Collectors.toList());
        }
    }
}