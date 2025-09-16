package com.scm.controllers;

import com.scm.entities.User;
import com.scm.helpers.Helper;
import com.scm.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class RootController {

    private Logger logger = LoggerFactory.getLogger(RootController.class);
    @Autowired
    private UserService userService;

    @ModelAttribute
    public void getLoggedInUserInformation(Model model, Authentication authentication) {
        if (authentication == null) {
            return;
        }
        String username = Helper.getEmailOfLoggedInUser(authentication);
        //get user data from database
        User user = userService.getUserByEmail(username);
        System.out.println(user.toString());
        logger.info("user logged in name: " + user.getName().toString());
        logger.info("user logged in email: " + user.getEmail().toString());
        model.addAttribute("loggedInUser", user);
    }
}
