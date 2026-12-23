package com.kiwoombank.web.business.sample.web;

import com.kiwoombank.web.business.sample.code.SampleResponseCode;
import com.kiwoombank.web.business.sample.service.SampleService;
import com.togate.framework.core.exception.TogateException;
import com.togate.framework.core.response.ApiResponse;
import com.togate.framework.core.response.ApiResponses;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

/** Thymeleaf 화면과 메서드 단위 JSON API를 혼용하는 예제입니다. /api/sample의 RestController도 함께 생성됩니다. */
@Controller
public class SamplePageController {
    private final SampleService service;
    private final ApiResponses responses;

    public SamplePageController(SampleService service, ApiResponses responses) {
        this.service = service;
        this.responses = responses;
    }

    @GetMapping({ "/", "/sample"})
    public String index(@ModelAttribute("sampleForm") SampleForm form, Model model) {
        if (!model.containsAttribute("message")) model.addAttribute("message", service.greeting(null).get("message"));
        return "sample/index";
    }

    @PostMapping("/sample/create")
    public String create(@Valid @ModelAttribute("sampleForm") SampleForm form,
            BindingResult errors, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            model.addAttribute("message", "Please check the form.");
            System.out.println("ERRR");
            System.out.println(errors.toString());

            return "sample/index";
        }
        redirect.addFlashAttribute("message", service.greeting(form.getName()).get("message"));
        System.out.println("NO ERRR");
        return "redirect:/sample";
    }

    @GetMapping("/sample/error")
    public String businessError() { throw new TogateException(SampleResponseCode.SAMPLE_NOT_FOUND); }

    @GetMapping("/sample/failure")
    public String internalError() { throw new IllegalStateException("INTERNAL_SENTINEL_MUST_NOT_BE_EXPOSED"); }

    @ResponseBody
    @GetMapping("/sample/body")
    public ApiResponse<Map<String, String>> body() { return responses.success(service.greeting(null)); }

    @ResponseBody
    @GetMapping("/sample/body/error")
    public ApiResponse<Void> bodyError() { throw new TogateException(SampleResponseCode.SAMPLE_NOT_FOUND); }
}
