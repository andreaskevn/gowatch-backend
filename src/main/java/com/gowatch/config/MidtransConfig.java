package com.gowatch.config;

import com.midtrans.Config;
import com.midtrans.Midtrans;
import com.midtrans.httpclient.SnapApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
public class MidtransConfig {

    @Value("${midtrans.server.key}")
    private String serverKey;


    @PostConstruct
    public void init() {
        Midtrans.serverKey = serverKey;
        System.out.println("server key" + serverKey);
        Midtrans.isProduction = false; // false untuk Sandbox
    }

    @Bean
    public SnapApi midtransSnapApi() {
        return new SnapApi();
    }
}
