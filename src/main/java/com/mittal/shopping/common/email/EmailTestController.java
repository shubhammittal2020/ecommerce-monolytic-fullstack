package com.mittal.shopping.common.email;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test/email")
@RequiredArgsConstructor
public class EmailTestController {

    private final EmailService emailService;

    @PostMapping
    public String SendTestEmail(@RequestParam String to) {

        emailService.sendEmail(
                to,
                "Shopping App: test email",
                "Congrats!!"
        );

        return "Test email sent successfully";
    }

}
