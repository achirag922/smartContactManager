package com.scm.services;

import com.scm.entities.Contact;
import com.scm.entities.User;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ContactService {

    Contact save(Contact contact);

    Contact update(Contact contact);

    Contact getById(String id);

    List<Contact> getAll();

    void deleteById(String id);

    Page<Contact> searchByName(String name, int page, int size, String sortBy, String direction, User user);

    Page<Contact> searchByEmail(String email, int page, int size, String sortBy, String direction, User user);

    Page<Contact> searchByPhoneNumber(String phone, int page, int size, String sortBy, String direction, User user);

    List<Contact> getByUserId(String userId);

    Page<Contact> getByUser(User user, int page, int size, String sortBy, String direction);

}
