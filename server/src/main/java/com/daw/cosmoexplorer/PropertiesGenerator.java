package com.daw.cosmoexplorer;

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
            try {
                Files.createDirectory(Path.of("src", "main", "resources"));
                Files.writeString(Path.of("src", "main", "resources","application.properties"),sb.toString());
                System.out.println("Propiedades generadas correctamente");
                return true;
            } catch (Exception e) {
                System.out.println("No se ha podido crear el archivo de propiedades\n Error: "+e.toString());
                return false;

            }
            
    }
}
