package campuslibrary.strategy;

import campuslibrary.mvc.model.Patron;

import java.time.LocalDate;

public class LoanPolicyEngine {
    private LoanRuleStrategy loanRuleStrategy;

    public void setLoanRuleStrategy(LoanRuleStrategy loanRuleStrategy) {
        if (loanRuleStrategy == null) {
            throw new IllegalArgumentException("Loan rule strategy must not be null.");
        }
        this.loanRuleStrategy = loanRuleStrategy;
    }

    private void requireStrategyConfigured() {
        if (loanRuleStrategy == null) {
            throw new IllegalStateException("No loan rule strategy has been configured in LoanPolicyEngine.");
        }
    }

    public void validateLoanEligibility(Patron patron, int currentActiveLoans) {
        requireStrategyConfigured();
        if (!loanRuleStrategy.isEligible(currentActiveLoans)) {
            throw new IllegalStateException(
                    "Patron " + patron.getFullName() + " (" + patron.getPatronId()
                            + ") reached the max active loan limit of " + loanRuleStrategy.getMaxActiveLoans()
                            + " under " + loanRuleStrategy.getPolicyName() + ".");
        }
    }

    public LocalDate calculateDueDate(LocalDate checkoutDate) {
        requireStrategyConfigured();
        if (checkoutDate == null) {
            throw new IllegalArgumentException("Checkout date must not be null.");
        }
        return checkoutDate.plusDays(loanRuleStrategy.getLoanDurationDays());
    }

    public String getAppliedPolicyName() {
        requireStrategyConfigured();
        return loanRuleStrategy.getPolicyName();
    }
}
