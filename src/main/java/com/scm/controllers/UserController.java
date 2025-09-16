package com.scm.controllers;

import com.scm.entities.User;
import com.scm.helpers.Helper;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    private Logger logger = LoggerFactory.getLogger(UserController.class);

    //User dashboard page
    @RequestMapping("/dashboard")
    public String userDashboard(){
        return "user/dashboard";
    }

    //User profile page
    @RequestMapping("/profile")
    public String userProfile(Model model, Authentication authentication){

        return "user/profile";
    }

    @GetMapping("/direct-message")
    public String directMessage() {
        return "user/direct-message";
    }

    @GetMapping("/feedback")
    public String feedbackForm() {
        return "user/feedback";
    }

    @PostMapping("/feedback")
    public String submitFeedback(@RequestParam("feedback") String feedback, HttpSession session) {
        // Handle feedback (save to DB, send email, etc.)
        session.setAttribute("message",
                Message.builder()
                        .content("Your feedback submitted successfully !!")
                        .type(MessageType.green)
                        .build()
        );
        return "redirect:/user/feedback?success";
    }

    //user add contacts page

    //user view contact page

    //user edit contact

    //user delete contact




}
