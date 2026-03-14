package com.project.softwarearchi;

import com.project.softwarearchi.entity.credential.AdminCredential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.authority.PasswordAuthority;
import com.project.softwarearchi.repository.IdentityRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SoftwareArchiProjectApplication {

	private static final Logger logger = LoggerFactory.getLogger(SoftwareArchiProjectApplication.class);

	@Bean
	public CommandLineRunner initAdmin(IdentityRepository identityRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			if (identityRepository.findByUsername("admin").isEmpty()) {
				Identity admin = new Identity("admin");
				admin.setEmail("admin@softwarearchi.com");
				admin.setVerified(true);
                new PasswordAuthority(admin, passwordEncoder.encode("admin"));
				new AdminCredential(admin);
				identityRepository.save(admin);
				logger.info("Admin identity created: username=admin, password=admin");
			}
		};
	}

	public static void main(String[] args) {
		SpringApplication.run(SoftwareArchiProjectApplication.class, args);
	}
}
