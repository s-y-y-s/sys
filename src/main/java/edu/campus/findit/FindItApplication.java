package edu.campus.findit;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("edu.campus.findit.mapper")
public class FindItApplication {
    public static void main(String[] args) { SpringApplication.run(FindItApplication.class, args); }
}
