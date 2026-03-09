package com.project.softwarearchi;

import com.project.softwarearchi.entity.credential.AdminCredential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.authority.PasswordAuthority;
import com.project.softwarearchi.repository.IdentityRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SoftwareArchiProjectApplication {

	@Bean
	public CommandLineRunner initAdmin(IdentityRepository identityRepository) {
		return args -> {
			if (identityRepository.findByUsername("admin").isEmpty()) {
				Identity admin = new Identity("admin");
                new PasswordAuthority(admin, "admin");
				new AdminCredential(admin);
				identityRepository.save(admin);
				System.out.println("Admin identity created: username=admin, password=admin");
			}
		};
	}

	public static void main(String[] args) {
		SpringApplication.run(SoftwareArchiProjectApplication.class, args);
	}
}
