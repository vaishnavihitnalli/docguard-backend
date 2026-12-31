
package com.docexp.Document_exp_project;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class HomeController {

    private final DocumentService documentService;

    public HomeController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("documents", documentService.getAllDocuments());
        model.addAttribute("expiredDocuments", documentService.getExpiredDocuments());
        model.addAttribute("expiringDocuments", documentService.getExpiringDocuments());
        model.addAttribute("today", LocalDate.now());

        return "index";
    }

    @GetMapping("/calendar")
    public String calendar(Model model) {
        model.addAttribute("documents", documentService.getAllDocuments());
        model.addAttribute("today", LocalDate.now());

        return "calendar";
    }

    @PostMapping("/documents/delete")
    public String deleteDocument(
            @RequestParam("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            documentService.deleteDocument(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Document deleted successfully."
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to delete the document."
            );
        }

        return "redirect:/";
    }
}
