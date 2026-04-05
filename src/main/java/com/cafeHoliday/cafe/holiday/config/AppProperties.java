package com.cafeHoliday.cafe.holiday.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

	private Jwt jwt = new Jwt();
	private Invoice invoice = new Invoice();
	private Admin admin = new Admin();

	@Getter
	@Setter
	public static class Jwt {
		private String secret;
		private long expirationMs;
	}

	@Getter
	@Setter
	public static class Invoice {
		private BigDecimal taxRate;
	}

	@Getter
	@Setter
	public static class Admin {
		private String name;
		private String email;
		private String password;
	}
}
