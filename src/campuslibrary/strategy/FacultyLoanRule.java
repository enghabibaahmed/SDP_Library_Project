package campuslibrary.strategy;

public class FacultyLoanRule implements LoanRuleStrategy {
    private static final int MAX_ACTIVE_LOANS = 5;
    private static final int LOAN_DURATION_DAYS = 30;

    @Override
    public String getPolicyName() {
        return "Faculty Extended Policy";
    }

    @Override
    public int getMaxActiveLoans() {
        return MAX_ACTIVE_LOANS;
    }

    @Override
    public int getLoanDurationDays() {
        return LOAN_DURATION_DAYS;
    }

    @Override
    public boolean isEligible(int currentActiveLoans) {
        return currentActiveLoans < MAX_ACTIVE_LOANS;
    }
}
