package com.scm.config;
import com.scm.impl.SecurityCustomUserDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
//    @Bean
//    public UserDetailsService userDetailsService() {
//
//        //Create user
//        UserDetails user1 = User
//                .withDefaultPasswordEncoder()
//                .username("admin123")
//                .password("admin123")
//                .roles("USER", "ADMIN")
//                .build();
//
//        UserDetails user2 = User
//                .withDefaultPasswordEncoder()
//                .username("user123")
//                .password("password")
//                //.roles("USER", "ADMIN")
//                .build();
//
//        var inMemoryUserDetailsManager = new InMemoryUserDetailsManager(user1, user2);
//        return inMemoryUserDetailsManager;
//    }

    @Autowired
    private SecurityCustomUserDetailService userDetailService;

    @Autowired
    private OAuthAuthenticationSuccessHandler handler;

    @Autowired
    private AuthFailureHandler authFailureHandler;

    //configuration of authentication for spring security
    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userDetailService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
        return daoAuthenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{

        //url configuration to set public and private
       httpSecurity.authorizeHttpRequests(authorize->{
           //authorize.requestMatchers("/home","/register").permitAll();
           authorize.requestMatchers("/user/**").authenticated();
           authorize.anyRequest().permitAll();
       });
         //form default login
        // httpSecurity.formLogin(Customizer.withDefaults());
        //designing login form
       httpSecurity.formLogin(formLogin->{
           formLogin.loginPage("/login");
           formLogin.loginProcessingUrl("/authenticate");
           formLogin.successForwardUrl("/user/profile");
           //formLogin.failureForwardUrl("/login?error=true");
           formLogin.usernameParameter("email");
           formLogin.passwordParameter("password");

           //If authentication fails then handling failures
           formLogin.failureHandler(authFailureHandler);
       });
       httpSecurity.csrf(AbstractHttpConfigurer::disable);
       httpSecurity.logout(formLogout->{
           formLogout.logoutUrl("/logout");
           formLogout.logoutSuccessUrl("/login?logout=true");
       });
       httpSecurity.oauth2Login(auth->{
           auth.loginPage("/login");
           auth.successHandler(handler);
       });
       return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
