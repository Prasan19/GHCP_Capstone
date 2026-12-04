package com.example.leave.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${APP_EMPLOYEE_1_USERNAME}")
    private String employeeOneUsername;

    @Value("${APP_EMPLOYEE_1_PASSWORD}")
    private String employeeOnePassword;

    @Value("${APP_EMPLOYEE_2_USERNAME}")
    private String employeeTwoUsername;

    @Value("${APP_EMPLOYEE_2_PASSWORD}")
    private String employeeTwoPassword;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        var employeeOne = User.withUsername(employeeOneUsername)
                .password(passwordEncoder.encode(employeeOnePassword))
                .roles("EMPLOYEE")
                .build();
        var employeeTwo = User.withUsername(employeeTwoUsername)
                .password(passwordEncoder.encode(employeeTwoPassword))
                .roles("EMPLOYEE")
                .build();
        return new InMemoryUserDetailsManager(employeeOne, employeeTwo);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/css/**", "/login").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                        .defaultSuccessUrl("/", true));
        return http.build();
    }
}
