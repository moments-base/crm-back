package com.crm.back.core.contact.contant.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.data.entity.contact.Contact;
import com.crm.back.data.repository.contact.ContactRepository;
import lombok.RequiredArgsConstructor;

@CommandAdapter
@RequiredArgsConstructor
public class ContactCommandAdapter {

    private final ContactRepository contactRepository;

    public void save(Contact contact) {
        contactRepository.save(contact);
    }

}
