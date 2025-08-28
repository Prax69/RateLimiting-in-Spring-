package com.ratelimiting.rlDemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RlDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(RlDemoApplication.class, args);
	}

	@Bean
	public FilterRegistrationBean<RateLimitingFilter>  myRateFilter() {
		FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();
		registrationBean.setFilter(new RateLimitingFilter());
		registrationBean.addUrlPatterns("/api/*"); // Register filter for API endpoints
		return registrationBean;
	}
}


