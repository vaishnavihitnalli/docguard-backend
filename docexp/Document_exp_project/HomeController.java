
package com.docexp.Document_exp_project;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DocumentService documentService;

    public HomeController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("documents", documentService.getAllDocuments());
        model.addAttribute("expiredDocuments",
                documentService.getExpiredDocuments());
        model.addAttribute("expiringDocuments",
                documentService.getExpiringDocuments());

        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
