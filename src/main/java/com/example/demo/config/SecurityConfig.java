package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Tắt để test Form POST không bị lỗi 403
            .authorizeHttpRequests(auth -> auth
                // 1. Mở cửa hoàn toàn cho các trang công cộng và tài nguyên tĩnh
                .requestMatchers("/", "/home", "/login", "/register", "/css/**", "/js/**", "/images/**").permitAll()

                // 2. Phân quyền theo yêu cầu CÂU 4
                .requestMatchers("/admin/**").hasRole("ADMIN")    // Chỉ ADMIN mới được vào
                .requestMatchers("/enroll/**", "/unenroll/**").hasRole("STUDENT")
                .requestMatchers("/courses").permitAll()          // Tất cả mọi người xem danh sách học phần

                // 3. Các yêu cầu còn lại phải đăng nhập
                .anyRequest().authenticated()
            )
            // Cấu hình Login bằng Username/Password (CÂU 5)
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/home", true)
                .permitAll()
            )
            // Cấu hình Login bằng GOOGLE (CÂU 9)
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/home", true)
            )
            // Cấu hình Đăng xuất
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Mã hóa mật khẩu
    }
}