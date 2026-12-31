
package com.docexp.Document_exp_project;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ExpiryReminderTestController {

    private final ExpiryReminderScheduler expiryReminderScheduler;

    public ExpiryReminderTestController(
            ExpiryReminderScheduler expiryReminderScheduler) {
        this.expiryReminderScheduler = expiryReminderScheduler;
    }

    @GetMapping("/test-expiry")
    @ResponseBody
    public String testExpiry() {

        expiryReminderScheduler.checkDocumentExpiry();

        return "Document expiry check completed. "
                + "Please check the Eclipse Console for results.";
    }
}
