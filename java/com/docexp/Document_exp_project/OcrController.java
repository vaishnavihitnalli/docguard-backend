
package com.docexp.Document_exp_project;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class OcrController {

    private final OcrService ocrService;

    public OcrController(OcrService ocrService) {
        this.ocrService = ocrService;
    }

    @GetMapping("/ocr-test")
    public String showOcrTestPage() {
        return "ocr-test";
    }

    @PostMapping("/ocr-test")
    public String testOcr(
            @RequestParam("file") MultipartFile file,
            Model model) {

        try {
            String text = ocrService.extractText(file);
            model.addAttribute("extractedText", text);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return "ocr-test";
    }

    @PostMapping("/documents/extract-text")
    @ResponseBody
    public Map<String, Object> extractDocumentText(
            @RequestParam("file") MultipartFile file) {

        Map<String, Object> result = new HashMap<>();

        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please select an image file.");
            }

            String text = ocrService.extractText(file);

            result.put("success", true);
            result.put("text", text);
            result.put("detectedDates", findDates(text));

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    private List<String> findDates(String text) {
        List<String> dates = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return dates;
        }

        Pattern pattern = Pattern.compile(
                "\\b(?:\\d{1,2}[-/]\\d{1,2}[-/]\\d{4}"
                + "|\\d{4}-\\d{2}-\\d{2})\\b");

        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            String date = matcher.group();

            if (!dates.contains(date)) {
                dates.add(date);
            }
        }

        return dates;
    }
}
