package com.daw.cosmoexplorer;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class CosmoexplorerApplication {

	public static void main(String[] args) {
		if(!Files.exists(Path.of("src", "main", "resources","application.properties"))){
			if(!PropertiesGenerator.GenerateProperties()) return;
		}
		SpringApplication.run(CosmoexplorerApplication.class, args);
	}

}
