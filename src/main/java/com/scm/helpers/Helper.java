package com.scm.helpers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
public class Helper {

    @Value("${server.baseUrl}")
    private String baseUrl;

    public static String getEmailOfLoggedInUser(Authentication authentication) {

//        Principal principal = (Principal) authentication.getPrincipal();

        if(authentication instanceof OAuth2AuthenticationToken){

            var oAuth2AuthenticationToken=(OAuth2AuthenticationToken)authentication;
            var registrationId=oAuth2AuthenticationToken.getAuthorizedClientRegistrationId();
            var oAuth2User = (OAuth2User)authentication.getPrincipal();
            String username = "";

            if(registrationId.equalsIgnoreCase("google")) {
                //sign in with google
                System.out.println("Getting email from google");
                username = oAuth2User.getAttribute("email").toString();

            }
            else if(registrationId.equalsIgnoreCase("github")) {
                //sign in with github
                System.out.println("Getting email from github");
                username = oAuth2User.getAttribute("email")!=null
                        ?oAuth2User.
                        getAttribute("email").toString():oAuth2User.getAttribute("login").toString()+"@gmail.com";
            }
            return username;
        }
        else {
            System.out.println("Getting data from local database");
            return authentication.getName();
        }
    }

    public String getLinkForEmailVerification(String emailToken) {

        return this.baseUrl + "/auth/verify-email?token=" + emailToken;
    }

}
