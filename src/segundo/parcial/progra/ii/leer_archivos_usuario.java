
package segundo.parcial.progra.ii;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class leer_archivos_usuario {

    // LEER
    

public HashMap<String, HashMap<String, String>> leer(String ruta) throws IOException {

    File archivo = new File(ruta);

    HashMap<String, HashMap<String, String>> usuarios = new HashMap<>();

    if (!archivo.exists()) {
        return usuarios;
    }

    BufferedReader lector = new BufferedReader(new FileReader(archivo));

    String linea;
    String usuarioActual = null;

    while ((linea = lector.readLine()) != null) {

        linea = linea.trim();

        if (linea.isEmpty() || linea.equals("{") || linea.equals("}")) {
            continue;
        }

        // Detectar el inicio de un usuario
        if (linea.endsWith("{")) {

            usuarioActual = linea.replace("\"", "")
                                  .replace("{", "")
                                  .replace(":", "")
                                  .trim();

            usuarios.put(usuarioActual, new HashMap<>());

        } 
        // Detectar los datos del usuario
        else if (usuarioActual != null && linea.contains(":")) {

            linea = linea.replace(",", "").replace("\"", "");

            String[] partes = linea.split(":", 2);

            if (partes.length == 2) {

                usuarios.get(usuarioActual).put(
                    partes[0].trim(),
                    partes[1].trim()
                );
            }

        } 
        // Detectar el cierre del usuario
        else if (linea.startsWith("}")) {

            usuarioActual = null;
        }
    }

    lector.close();

    return usuarios;
}



    // ESCRIBIR
    
    

    public void escribir(String ruta, Map<String, String> guardar) {

        try {
            File archivo = new File(ruta);
            archivo.getParentFile().mkdirs();

            // Leer usuarios existentes
            HashMap<String, HashMap<String, String>> usuarios = leer(ruta);

            // Obtener nombre del nuevo usuario
            String usuario = guardar.get("usuario");

            // Crear sus datos
            HashMap<String, String> datos = new HashMap<>();

            datos.put("contraseña", guardar.get("contraseña"));
            datos.put("condicion", guardar.get("condicion"));

            // Agregar al diccionario principal
            usuarios.put(usuario, datos);

            // Escribir archivo
            FileWriter escritor = new FileWriter(archivo);

            escritor.write("{\n");

            int contadorUsuarios = 0;

            for (String nombre : usuarios.keySet()) {

                escritor.write("    \"" + nombre + "\": {\n");

                HashMap<String, String> perfil = usuarios.get(nombre);

                int contadorDatos = 0;

                for (String clave : perfil.keySet()) {

                    escritor.write("        \"" + clave + "\": \""
                            + perfil.get(clave) + "\"");

                    contadorDatos++;

                    if (contadorDatos < perfil.size()) {
                        escritor.write(",");
                    }

                    escritor.write("\n");
                }

                escritor.write("    }");

                contadorUsuarios++;

                if (contadorUsuarios < usuarios.size()) {
                    escritor.write(",");
                }

                escritor.write("\n");
            }

            escritor.write("}");
            escritor.close();

        } catch (IOException e) {
            System.out.println("Error al escribir: " + e);
        }
    }
}
