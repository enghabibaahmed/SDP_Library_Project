package campuslibrary.strategy;

public interface LoanRuleStrategy {
    String getPolicyName();
    int getMaxActiveLoans();
    int getLoanDurationDays();
    boolean isEligible(int currentActiveLoans);
}
