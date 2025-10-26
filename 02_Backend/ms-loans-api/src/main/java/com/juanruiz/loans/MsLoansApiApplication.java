package com.juanruiz.loans;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableR2dbcRepositories // apunta a tus paquetes si hace falta
@EnableTransactionManagement
@SpringBootApplication
public class MsLoansApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsLoansApiApplication.class, args);
	}

}
