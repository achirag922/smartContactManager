package com.scm.controllers;

import com.scm.Forms.ContactForm;
import com.scm.Forms.ContactSearchForm;
import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.helpers.AppConstants;
import com.scm.helpers.Helper;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.ContactService;
import com.scm.services.ImageService;
import com.scm.services.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/user/contacts")
public class ContactController {

    private Logger logger = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private ContactService contactService;

    @Autowired
    private UserService userService;

    @Autowired
    private ImageService imageService;

    @RequestMapping("/add")
    public String addContactView(Model model) {
        ContactForm contactForm = new ContactForm();
        model.addAttribute("contactForm", contactForm);
        return "user/add_contact";
    }

    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public String saveContact(@Valid @ModelAttribute ContactForm contactForm, BindingResult result, HttpSession session, Authentication authentication) {

        //Validate the data
        if(result.hasErrors()) {
            result.getAllErrors().forEach(error -> logger.info(error.toString()));
            session.setAttribute("message", Message.builder()
                            .content("Please correct the form below")
                            .type(MessageType.red)
                    .build());
            return "user/add_contact";
        }

        //get users name
        String username = Helper.getEmailOfLoggedInUser(authentication);
        User userByEmail = userService.getUserByEmail(username);

        //process the contact picture
        //image processing
        //code to upload image

        logger.info("image information : "+contactForm.getContactImage().getOriginalFilename());

        //form --> contact
        Contact contact = new Contact();
        contact.setName(contactForm.getName());
        contact.setEmail(contactForm.getEmail());
        contact.setAddress(contactForm.getAddress());
        contact.setPhoneNumber(contactForm.getPhoneNumber());
        contact.setDescription(contactForm.getDescription());
        contact.setFavourite(contactForm.isFavourite());
        contact.setWebsiteLink(contactForm.getWebsiteLink());
        contact.setLinkedInLink(contactForm.getLinkedinLink());
        contact.setUser(userByEmail);

        if(contactForm.getContactImage()!=null && !contactForm.getContactImage().isEmpty()){
            String filename = UUID.randomUUID().toString();
            String fileURL = imageService.uploadImage(contactForm.getContactImage(), filename);
            contact.setPicture(fileURL);
            contact.setCloudinaryImagePublicId(filename);
        }

        contactService.save(contact);

        //process the data form
        System.out.println("savedContact " + contactForm);


        //set message to be displayed on the view
        session.setAttribute("message", Message.builder()
                .content("You have successfully added a new contact")
                .type(MessageType.green)
                .build());
        return "redirect:/user/contacts/add";
    }

    @RequestMapping
    public String viewContact(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = AppConstants.PAGE_SIZE+ "") int  size,
            @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction, Authentication authentication, Model model) {


        //load all the user contacts
        String username = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(username);
        Page<Contact> pageContact = contactService.getByUser(user, page, size, sortBy, direction);
        model.addAttribute("contacts", pageContact);
        model.addAttribute("pageSize", AppConstants.PAGE_SIZE);
        model.addAttribute("contactSearchForm", new  ContactSearchForm());
        return "user/contacts";
    }

    //search handler
    @RequestMapping("/search")
    public String searchHandler(
            @ModelAttribute ContactSearchForm contactSearchForm,
            @RequestParam(value = "size", defaultValue = AppConstants.PAGE_SIZE+ "") int size,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction,
            Model model,
            Authentication authentication
    ){
        logger.info("searchHandler " + contactSearchForm.getField() + " " + contactSearchForm.getValue());

        var user =  Helper.getEmailOfLoggedInUser(authentication);
        User user1 = userService.getUserByEmail(user);

        Page<Contact> pageContact = null;
        if(contactSearchForm.getField().equalsIgnoreCase("name")) {
            pageContact = contactService.searchByName(contactSearchForm.getValue(), page, size, sortBy, direction, user1);
        }
        else if(contactSearchForm.getField().equalsIgnoreCase("email")) {
            pageContact = contactService.searchByEmail(contactSearchForm.getValue(), page, size, sortBy, direction, user1);
        }
        else if(contactSearchForm.getField().equalsIgnoreCase("phone")) {
            pageContact = contactService.searchByPhoneNumber(contactSearchForm.getValue(), page, size, sortBy, direction, user1);
        }
        logger.info("contacts  " + pageContact.getContent());

        model.addAttribute("contactSearchForm", contactSearchForm);

        model.addAttribute("contacts", pageContact);

        model.addAttribute("pageSize", AppConstants.PAGE_SIZE);

        return "user/search";
    }

    //delete contact
    @GetMapping("/delete/{contactId}")
    public String deleteContact(@PathVariable String contactId, HttpSession session){
        contactService.deleteById(contactId);
        logger.info("deleted contact " + contactId);
        session.setAttribute("message",
                Message.builder()
                        .content("Contact deleted successfully !!")
                        .type(MessageType.green)
                        .build()
                );
        return "redirect:/user/contacts";
    }

    //update contact
    @GetMapping("/view/{contactId}")
    public String updateContactFormView(@PathVariable String contactId, Model model){

        ContactForm contactForm = new ContactForm();

        var contact = contactService.getById(contactId);
        contactForm.setName(contact.getName());
        contactForm.setEmail(contact.getEmail());
        contactForm.setPhoneNumber(contact.getPhoneNumber());
        contactForm.setAddress(contact.getAddress());
        contactForm.setDescription(contact.getDescription());
        contactForm.setFavourite(contact.isFavourite());
        contactForm.setWebsiteLink(contact.getWebsiteLink());
        contactForm.setLinkedinLink(contact.getLinkedInLink());
        contactForm.setPicture(contact.getPicture());
        model.addAttribute("contactForm",contactForm);
        model.addAttribute("contactId", contactId);
        return "user/update_contact_view";
    }

    @RequestMapping(value = "/update/{contactId}", method = RequestMethod.POST)
    public String updateContact(@PathVariable String contactId, Model model, @Valid @ModelAttribute ContactForm contactForm, BindingResult result){

        if(result.hasErrors()){
            return "user/update_contact_view";
        }
        //update the contact
        var con = contactService.getById(contactId);
        con.setId(contactId);
        con.setName(contactForm.getName());
        con.setEmail(contactForm.getEmail());
        con.setPhoneNumber(contactForm.getPhoneNumber());
        con.setAddress(contactForm.getAddress());
        con.setDescription(contactForm.getDescription());
        con.setFavourite(contactForm.isFavourite());
        con.setWebsiteLink(contactForm.getWebsiteLink());
        con.setLinkedInLink(contactForm.getLinkedinLink());

        //process image
        if(contactForm.getContactImage()!=null && !contactForm.getContactImage().isEmpty()){
            logger.info("file is not empty");
            String filename = UUID.randomUUID().toString();
            String imageURL = imageService.uploadImage(contactForm.getContactImage(), filename);
            con.setCloudinaryImagePublicId(filename);
            con.setPicture(imageURL);
            contactForm.setPicture(imageURL);
        }
        else{
            logger.info("file is empty");
        }

        var updatedCon = contactService.update(con);
        logger.info("updated contact " + updatedCon);
        //model.addAttribute("contactForm",updatedCon);
        model.addAttribute("message", Message.builder()
                        .content("Contact updated successfully !!")
                        .type(MessageType.green)
                        .build());
        return "redirect:/user/contacts/view/"+contactId;
    }
}
