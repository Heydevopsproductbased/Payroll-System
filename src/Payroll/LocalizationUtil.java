package payroll;

import java.text.NumberFormat;
import java.util.Locale;

public class LocalizationUtil {

    private final Locale locale;

    public LocalizationUtil(Locale locale) {
        this.locale = locale;
    }

    public String formatCurrency(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(locale);
        return nf.format(amount);
    }
}
