package com.example.session14_ex4;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Session14Ex4Application {

    public static void main(String[] args) {
        SpringApplication.run(Session14Ex4Application.class, args);
    }

    @Bean
    public CommandLineRunner runTest(CartJDBCService cartService) {
        return args -> {
            System.out.println("\n============= KỊCH BẢN 1: KHÁCH MUA VÀ THANH TOÁN NGAY =============");
            Long order1 = cartService.reserveProduct(1L, 2); // Khách 1 giữ 2 laptop
            cartService.confirmPayment(order1); // Khách 1 thanh toán thành công

            System.out.println("\n============= KỊCH BẢN 2: KHÁCH GIỮ HÀNG NHƯNG BỎ QUÊN =============");
            Long order2 = cartService.reserveProduct(1L, 5); // Khách 2 giữ 5 laptop
            System.out.println("Khách hàng 2 đi pha mì tôm, quên thanh toán...");


        };
    }
}