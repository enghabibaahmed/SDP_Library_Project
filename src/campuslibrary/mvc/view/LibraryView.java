package campuslibrary.mvc.view;

import campuslibrary.mvc.model.CheckoutRecord;
import campuslibrary.mvc.model.HoldRequest;
import campuslibrary.mvc.model.Patron;
import campuslibrary.state.LibraryResource;

import java.util.List;

public class LibraryView {
    public void renderBanner(String title, String subtitle) {
        System.out.println("==========================================================================");
        System.out.println("  " + title);
        System.out.println("  " + subtitle);
        System.out.println("==========================================================================");
    }

    public void renderSectionHeader(String stepTitle) {
        System.out.println();
        System.out.println("--------------------------------------------------------------------------");
        System.out.println(">> " + stepTitle);
        System.out.println("--------------------------------------------------------------------------");
    }

    public void renderSuccess(String message) {
        System.out.println("[OK]    " + message);
    }

    public void renderInfo(String message) {
        System.out.println("[INFO]  " + message);
    }

    public void renderError(String actionLabel, String reason) {
        System.out.println("[DENIED] " + actionLabel + " -> " + reason);
    }

    public void renderPatrons(List<Patron> patrons) {
        System.out.println("Registered Patrons (" + patrons.size() + "):");
        for (Patron p : patrons) {
            System.out.printf("  %-8s | %-20s | %-8s%n",
                    p.getPatronId(), p.getFullName(), p.getRole());
        }
    }

    public void renderCatalog(String heading, List<LibraryResource> resources) {
        System.out.println(heading + " (" + resources.size() + " items):");
        if (resources.isEmpty()) {
            System.out.println("  (no matching resources)");
            return;
        }
        System.out.printf("  %-8s | %-32s | %-18s | %-8s | %-12s | %s%n",
                "CODE", "TITLE", "AUTHOR", "CATEGORY", "STATUS", "HOLDER / QUEUE");
        System.out.println("  ---------+----------------------------------+--------------------+----------+--------------+----------------------");
        for (LibraryResource r : resources) {
            String detail = "-";
            if (r.getCurrentBorrowerId() != null) {
                detail = "Borrower=" + r.getCurrentBorrowerId();
            } else if (r.getReservedForPatronId() != null) {
                detail = "HoldShelf=" + r.getReservedForPatronId();
            }
            int queueSize = r.getHoldQueueSnapshot().size();
            if (queueSize > 0) {
                detail = detail + " (queue=" + queueSize + ")";
            }
            System.out.printf("  %-8s | %-32s | %-18s | %-8s | %-12s | %s%n",
                    r.getResourceCode(),
                    truncate(r.getTitle(), 32),
                    truncate(r.getAuthor(), 18),
                    r.getCategory(),
                    r.getStatusLabel(),
                    detail);
        }
    }

    public void renderCheckoutReceipt(CheckoutRecord record) {
        System.out.printf("[LOAN]  %s | Patron=%s | Resource=%s | Out=%s | Due=%s | Policy=%s%n",
                record.getRecordId(),
                record.getPatronId(),
                record.getResourceCode(),
                record.getCheckoutDate(),
                record.getDueDate(),
                record.getAppliedPolicyName());
    }

    public void renderActiveLoans(List<CheckoutRecord> loans) {
        System.out.println("Active Loans (" + loans.size() + "):");
        if (loans.isEmpty()) {
            System.out.println("  (no active loans)");
            return;
        }
        for (CheckoutRecord r : loans) {
            System.out.printf("  %-8s | Patron=%-7s | Resource=%-7s | Out=%s | Due=%s | %s%n",
                    r.getRecordId(),
                    r.getPatronId(),
                    r.getResourceCode(),
                    r.getCheckoutDate(),
                    r.getDueDate(),
                    r.getAppliedPolicyName());
        }
    }

    public void renderActiveHolds(List<HoldRequest> holds) {
        System.out.println("Active Holds (" + holds.size() + "):");
        if (holds.isEmpty()) {
            System.out.println("  (no active holds)");
            return;
        }
        for (HoldRequest h : holds) {
            System.out.printf("  %-8s | Patron=%-7s | Resource=%-7s | Requested=%s%n",
                    h.getHoldId(), h.getPatronId(), h.getResourceCode(), h.getRequestedDate());
        }
    }

    public void renderAlerts(List<String> alerts) {
        for (String alert : alerts) {
            System.out.println("  [ALERT] " + alert);
        }
    }

    public void renderActivityLog(List<String> entries) {
        System.out.println("Activity History Audit Log (" + entries.size() + " entries):");
        int number = 1;
        for (String entry : entries) {
            System.out.println("  " + String.format("%02d. ", number) + entry);
            number++;
        }
    }

    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
