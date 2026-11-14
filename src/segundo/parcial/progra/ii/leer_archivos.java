
package segundo.parcial.progra.ii;

import java.io.*;

public class leer_archivos {

    // Escribir agregando contenido sin borrar lo anterior
    public void escribir(String ruta, String contenido) {

    try (FileWriter escribir = new FileWriter(ruta, true)) {

        escribir.write(contenido + System.lineSeparator());

        System.out.println("Datos guardados correctamente.");

    } catch (IOException e) {
        System.out.println("No se pudo escribir el archivo: " + e);
    }
}

    // Leer contenido completo
    
    public String leer(String ruta) throws IOException {

    File archivo = new File(ruta);

    // Crear archivo si no existe
    if (!archivo.exists()) {
        archivo.createNewFile();
    }

    StringBuilder contenido = new StringBuilder();

    try (BufferedReader leer_archivo =
            new BufferedReader(new FileReader(archivo))) {

        String linea;

        while ((linea = leer_archivo.readLine()) != null) {
            contenido.append(linea).append("\n");
        }

    }

    return contenido.toString();
}
}
