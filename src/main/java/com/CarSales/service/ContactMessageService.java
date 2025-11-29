package com.CarSales.service;

import com.CarSales.entity.ContactMessage;
import com.CarSales.repository.ContactMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ContactMessageService {

    @Autowired
    private ContactMessageRepository repository;

    public ContactMessage saveMessage(ContactMessage message) {
        return repository.save(message);
    }

    public Page<ContactMessage> getAllMessages(Pageable pageable) {
        return repository.findAll(pageable);
    }
}