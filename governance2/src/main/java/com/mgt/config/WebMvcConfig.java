package com.mgt.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
	    Path uploadPath = Paths.get("src/main/resources/uploads").toAbsolutePath().normalize();
	    String uploadLocation = "file:" + uploadPath.toString().replace("\\", "/") + "/";

	    System.out.println("✅ Upload serve path: " + uploadLocation);

	    registry.addResourceHandler("/uploads/**")
	            .addResourceLocations(uploadLocation)
	            .setCachePeriod(0);
	}

//	    @Override
//	    public void addCorsMappings(CorsRegistry registry) {
//	        registry.addMapping("/**")
//	                .allowedOrigins("http://localhost:4200")
//	                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//	                .allowedHeaders("Content-Type", "Authorization", "X-Requested-With")
//	                .exposedHeaders("Authorization")
//	                .allowCredentials(false);
//	}
}
