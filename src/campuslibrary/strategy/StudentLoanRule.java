package campuslibrary.strategy;

public class StudentLoanRule implements LoanRuleStrategy {
    private static final int MAX_ACTIVE_LOANS = 2;
    private static final int LOAN_DURATION_DAYS = 14;

    @Override
    public String getPolicyName() {
        return "Student Standard Policy";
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
