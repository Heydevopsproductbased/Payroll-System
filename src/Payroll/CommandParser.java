package payroll;

public class CommandParser {

    public static class PayrollCommand {
        private final String action;
        private final String period;

        public PayrollCommand(String action, String period) {
            this.action = action;
            this.period = period;
        }

        public String getAction() { return action; }
        public String getPeriod() { return period; }
    }

    public PayrollCommand parse(String input) throws InvalidCommandException {
        String[] parts = input.split(";");
        if (parts.length < 2) {
            throw new InvalidCommandException("Not enough parts in command: " + input);
        }
        String action = parts[0].trim();
        String period = parts[1].trim();
        return new PayrollCommand(action, period);
    }
}
