package com.scm.config;

import com.scm.entities.Providers;
import com.scm.entities.User;
import com.scm.helpers.AppConstants;
import com.scm.repositories.UserRepo;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class OAuthAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final Logger logger = LoggerFactory.getLogger(OAuthAuthenticationSuccessHandler.class);

    @Autowired
    private UserRepo userRepo;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        logger.info("OAuthAuthenticationSuccessHandler onAuthenticationSuccess");

        //Identify the provider
        var oAuth2AuthenticationToken=(OAuth2AuthenticationToken)authentication;
        String authorizedClientRegistrationId = oAuth2AuthenticationToken.getAuthorizedClientRegistrationId();
        logger.info("authorizedClientRegistrationId: " + authorizedClientRegistrationId);

        var oauthUser=(DefaultOAuth2User)authentication.getPrincipal();
        oauthUser.getAttributes().forEach((key,value)->{
            logger.info(key +  " : " + value);
        });

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setRoleList(List.of(AppConstants.ROLE_USER));
        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setPassword("dummy");

        if(authorizedClientRegistrationId.equalsIgnoreCase("google")){
            //google
            //google attributes
            user.setEmail(oauthUser.getAttribute("email").toString());
            user.setName(oauthUser.getAttribute("name").toString());
            user.setProviderUserId(oauthUser.getName());
            user.setProvider(Providers.GOOGLE);
            user.setAbout("This user is created by google");

        }
        else if(authorizedClientRegistrationId.equalsIgnoreCase("github")){
            //github
            //github attributes
            String email = oauthUser.getAttribute("email")!=null
                    ?oauthUser.
                    getAttribute("email").toString():oauthUser.getAttribute("login").toString()+"@gmail.com";
            String picture = oauthUser.getAttribute("avatar_url").toString();
            String name = oauthUser.getAttribute("login").toString();
            String providerUserId = oauthUser.getName();

            user.setEmail(email);
            user.setName(name);
            user.setProviderUserId(providerUserId);
            user.setProfilePic(picture);
            user.setProvider(Providers.GITHUB);
            user.setAbout("This user is created by github");

        }
        else {
            logger.info("OAuthAuthenticationSuccessHandler : Unknown provider");
        }
        //save the user
        User user2 = userRepo.findByEmail(user.getEmail()).orElse(null);
        if(user2 == null){
            userRepo.save(user);
            logger.info("user Saved : "+user.getEmail());
        }

//        DefaultOAuth2User user = (DefaultOAuth2User)authentication.getPrincipal();
//        logger.info(user.getName());
//        user.getAttributes().forEach((k,v)->{
//            logger.info("{} => {}", k, v);
//        });
//        logger.info(user.getAuthorities().toString());

        //save data to database
//        String email = user.getAttribute("email").toString();
//        String name = user.getAttribute("name").toString();
//
//        //Create user and save in database
//        User user1 = new User();
//        user1.setEmail(email);
//        user1.setName(name);
//        user1.setPassword("password");
//        user1.setUserId(UUID.randomUUID().toString());
//        user1.setProvider(Providers.GOOGLE);
//        user1.setEnabled(true);
//        user1.setEmailVerified(true);
//        user1.setProviderUserId(user.getName());
//        user1.setRoleList(List.of(AppConstants.ROLE_USER));
//        user1.setAbout("This account is created using google");
//
//        User user2 = userRepo.findByEmail(email).orElse(null);
//        if(user2 == null){
//            userRepo.save(user1);
//            logger.info("user Saved : "+email);
//        }


        new DefaultRedirectStrategy().sendRedirect(request,response,"/user/profile");
    }
}
