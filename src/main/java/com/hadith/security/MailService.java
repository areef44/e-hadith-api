package com.hadith.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {
    
    private final JavaMailSender mailSender;

    @Value("${app.main.from}")
    private String from;

    @Value("${app.otp.ttl-minutes:10}")
    private long ttlMinutes;

    @Value("${app.otp.log-code:false}")
    private boolean logCode;

    @Async
    public void sendOtp(String to, String code){
        if(logCode){
            log.info("OTP untuk {}: {}", to, code);
        }
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setFrom(from);
            m.setTo(to);
            m.setSubject("Kode verifikasi E-Hadith");
            m.setText("Kode verifikasi Anda: " + code + "\nBerlaku " + ttlMinutes + "menit. Jangan bagikan kode ini kepada siapa pun.");
            mailSender.send(m);
        } catch (Exception e) {
            log.error("Gagal mengirim email ke {}", to, e);
        }
    }
}
