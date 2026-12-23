package campuslibrary;

public interface LoanRuleStrategy {
    String getPolicyName();
    int getMaxActiveLoans();
    int getLoanDurationDays();
    boolean isEligible(int currentActiveLoans);
}
