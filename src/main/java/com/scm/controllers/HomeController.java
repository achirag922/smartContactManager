package com.scm.controllers;

import com.scm.Forms.UserForm;
import com.scm.entities.User;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String indexPage(){
        return "redirect:/home";
    }

    @RequestMapping("/home")
    public String home(Model model) {
        model.addAttribute("name", "Substring Technologies");
        model.addAttribute("Address", "Vijayawada");
        model.addAttribute("GitHub", "https://github.com/achirag922/");
        System.out.println("home page handler");
        return "home";
    }

    @RequestMapping("/about")
    public String aboutPage(){
        System.out.println("About page loading");
        return "about";
    }

    @RequestMapping("/services")
    public String servicePage(){
        System.out.println("Service page loading");
        return "services";
    }

    @GetMapping("/login")
    public String loginPage(){
       return new String("login");
    }

    @GetMapping("/register")
    public String registerPage(Model model){
        UserForm userForm = new UserForm();
//        userForm.setName("Chirag");
//        userForm.setAbout("Hi! I am a software developer....");
        model.addAttribute("userForm", userForm);

        return new String("register");
    }

    @GetMapping("/contact")
    public String contactPage(){
        System.out.println("Contact page loading");
        return "contact";
    }

    @RequestMapping(value = "/do-register", method=RequestMethod.POST)
    public String processRegister(@Valid @ModelAttribute UserForm userForm, BindingResult result, HttpSession session){
        System.out.println(userForm);

        //fetch form data
        //validate
        if(result.hasErrors()){
            return "register";
        }

        //save to database
        //userService
//        User user = User.builder()
//                .name(userForm.getName())
//                .email(userForm.getEmail())
//                .password(userForm.getPassword())
//                .phoneNumber(userForm.getPhoneNumber())
//                .about(userForm.getAbout())
//                .build();

        User user = new User();
        user.setName(userForm.getName());
        user.setEmail(userForm.getEmail());
        user.setPassword(userForm.getPassword());
        user.setPhoneNumber(userForm.getPhoneNumber());
        user.setAbout(userForm.getAbout());
        user.setEnabled(false);
        userService.saveUser(user);

        //message
        //add message
        Message message = Message.builder().content("Register successful").type(MessageType.green).build();
        session.setAttribute("message", message);
        //redirect to page
        return "redirect:/register";
    }
}
