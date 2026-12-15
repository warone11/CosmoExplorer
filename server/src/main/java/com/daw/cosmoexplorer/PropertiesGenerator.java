package com.daw.cosmoexplorer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class PropertiesGenerator {
    public static boolean GenerateProperties() {
            System.out.println("No existen las propiedades de la aplicacion, generando");
            StringBuilder sb = new StringBuilder("spring.application.name=cosmoexplorer\n");
            Scanner sc = new Scanner(System.in);
            System.out.print("Introduce el nombre de la base de datos: ");
            String nombreBaseDeDatos = sc.nextLine();
            System.out.print("Introduce el usuario de la base de datos: ");
            String usuario = sc.nextLine();
            System.out.print("Introduce la contraseña de la base de datos: ");
            String contraseña = sc.nextLine();

            sb.append("spring.datasource.url=jdbc:mysql://localhost:3306/" + nombreBaseDeDatos + "\n");
            sb.append("spring.datasource.username=" + usuario + "\n");
            sb.append("spring.datasource.password=" + contraseña + "\n");
            sb.append("spring.jpa.hibernate.ddl-auto=update\n");
            System.out.println("Mostrar sql? (si/no)");
            if(sc.nextLine().equalsIgnoreCase("si")) {
                sb.append("spring.jpa.show-sql=true\n");
            }
            System.out.println("Introduce la api de la NASA");
            sb.append("nasa.api.key="+sc.nextLine()+"\n");
            sb.append("spring.security.oauth2.client.registration.google.client-id=");
            System.out.println("Introduce id de google");
            sb.append(sc.nextLine());
            sb.append("\n");
            System.out.print("Introduce el secreto de google: ");
            sb.append("spring.security.oauth2.client.registration.google.client-secret=");
            sb.append(sc.nextLine());
            sb.append("\n");
            sb.append("spring.security.oauth2.client.registration.google.scope=email,profile\n");
            sb.append("spring.security.oauth2.client.registration.github.client-id=");
            System.out.println("Introduce id de github");
            sb.append(sc.nextLine());
            sb.append("\n");
            System.out.print("Introduce el secreto de github: ");
            sb.append("spring.security.oauth2.client.registration.github.client-secret=");
            sb.append(sc.nextLine());
            sb.append("\n");
            sb.append("spring.security.oauth2.client.registration.github.scope=read:user,user:email\n");
            sb.append("app.frontend.redirect-url=http://localhost:5173/oauth2/callback\n");
            System.out.println("Introduzca usuario del email");
            sb.append("spring.mail.host=smtp.gmail.com\nspring.mail.port=587\nspring.mail.username=");
            sb.append(sc.nextLine());
            sb.append("\n");
            System.out.println("Introduzca contraseña del email");
            sb.append("spring.mail.password=");
            sb.append(sc.nextLine());
            sb.append("\nspring.mail.properties.mail.smtp.auth=true\nspring.mail.properties.mail.smtp.starttls.enable=true\n");
            System.out.println("Introduzca secreto del jwt:\n");
            sb.append("app.jwt.secret=");
            sb.append(sc.nextLine());
            try{
                Files.createDirectory(Path.of("src","main","resources"));
            } catch(IOException e){
                
            }
            
            try {
                
                
                Files.writeString(Path.of("src", "main", "resources","application.properties"),sb.toString());
                System.out.println("Propiedades generadas correctamente");
                return true;
            } catch (Exception e) {
                System.out.println("No se ha podido crear el archivo de propiedades\n Error: "+e.toString());
                return false;

            }
            
    }
}
