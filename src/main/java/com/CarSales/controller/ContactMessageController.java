package com.CarSales.controller;

import com.CarSales.dto.ApiResponse;
import com.CarSales.dto.ContactFormDto;
import com.CarSales.entity.ContactMessage;
import com.CarSales.service.ContactMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ContactMessageController {
    @Autowired
    private ContactMessageService contactMessageService;

    @PostMapping("/contact")
    public ResponseEntity<ApiResponse<?>> handleContactForm(@RequestBody ContactFormDto contactDto) {
        ContactMessage message = new ContactMessage();
        message.setName(contactDto.getName());
        message.setEmail(contactDto.getEmail());
        message.setMessage(contactDto.getMessage());

        contactMessageService.saveMessage(message);

        return ResponseEntity.ok(ApiResponse.success(null, "Your message has been sent successfully!"));
    }

    @GetMapping("/contact-messages")
    public ResponseEntity<ApiResponse<Page<ContactMessage>>> getContactMessages(Pageable pageable) {
        Page<ContactMessage> messages = contactMessageService.getAllMessages(pageable);
        return ResponseEntity.ok(ApiResponse.success(messages, "Messages fetched successfully."));
    }
}
