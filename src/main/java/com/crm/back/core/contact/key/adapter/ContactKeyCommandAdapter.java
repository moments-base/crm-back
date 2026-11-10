package com.crm.back.core.contact.key.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.data.entity.contact.ContactKey;
import com.crm.back.data.repository.contact.ContactKeyRepository;
import lombok.RequiredArgsConstructor;

@CommandAdapter
@RequiredArgsConstructor
public class ContactKeyCommandAdapter {

    private final ContactKeyRepository contactKeyRepository;

    public ContactKey save(ContactKey contactKey) {
        return contactKeyRepository.save(contactKey);
    }

    public void delete(ContactKey contactKey) {
        contactKeyRepository.delete(contactKey);
    }
}
