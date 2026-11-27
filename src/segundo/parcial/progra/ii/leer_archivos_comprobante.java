/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package segundo.parcial.progra.ii;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class leer_archivos_comprobante {

    // LEER COMPROBANTES

    public HashMap<String, HashMap<String, String>> leerC(String ruta)
            throws IOException {

        File archivo = new File(ruta);

        HashMap<String, HashMap<String, String>> comprobantes =
                new HashMap<>();

        if (!archivo.exists()) {
            return comprobantes;
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            String numero = null;
            HashMap<String, String> datos = null;
            
            while ((linea = lector.readLine()) != null) {
                
                linea = linea.trim();
                
                if (linea.matches("\"\\d+\"\\s*:\\s*\\{")) {
                    
                    if (datos != null && numero != null) {
                        comprobantes.put(numero, datos);
                    }
                    
                    numero = linea.split(":")[0]
                            .replace("\"", "").trim();
                    
                    datos = new HashMap<>();
                }
                
                else if (datos != null && linea.contains(":")) {
                    
                    String[] partes = linea.split(":", 2);
                    
                    String clave = partes[0]
                            .replace("\"", "").trim();
                    
                    String valor = partes[1]
                            .replace(",", "")
                            .replace("\"", "").trim();
                    
                    datos.put(clave, valor);
                }
                
                else if (linea.equals("}") && datos != null) {
                    
                    comprobantes.put(numero, datos);
                    
                    numero = null;
                    datos = null;
                }
            }
        }

        return comprobantes;
    }


    // GUARDAR COMPROBANTES

    public void escribirC(String ruta, HashMap<String, HashMap<String, String>> comprobantes) throws IOException {

    HashMap<String, HashMap<String, String>> existentes = leerC(ruta);
    
    // Agregar los nuevos sin borrar los anteriores
    for (Map.Entry<String, HashMap<String, String>> entrada
            : comprobantes.entrySet()) {

        existentes.put(entrada.getKey(), entrada.getValue());
    }

    // Escribir todos los comprobantes
    BufferedWriter escritor = new BufferedWriter(
            new FileWriter(ruta)
    );

    escritor.write("{\n");

    int contador = 0;

    for (Map.Entry<String, HashMap<String, String>> entrada
            : existentes.entrySet()) {

        escritor.write("    \"" + entrada.getKey() + "\": {\n");

        HashMap<String, String> datos = entrada.getValue();

        int campo = 0;

        for (Map.Entry<String, String> dato : datos.entrySet()) {

            escritor.write(
                    "        \"" + dato.getKey() + "\": \""
                    + dato.getValue() + "\""
            );

            campo++;

            if (campo < datos.size()) {
                escritor.write(",");
            }

            escritor.write("\n");
        }

        escritor.write("    }");

        contador++;

        if (contador < existentes.size()) {
            escritor.write(",");
        }

        escritor.write("\n");
    }

    escritor.write("}");

    escritor.close();
}
    
    // DESCARTAR COMPROBANTE POR NÚMERO

public boolean descartarC(String ruta, int numero) throws IOException {
    return descartarC(ruta, String.valueOf(numero));
}

public boolean descartarC(String ruta, String numero) throws IOException {
    HashMap<String, HashMap<String, String>> existentes = leerC(ruta);

    if (numero == null || !existentes.containsKey(numero)) {
        return false; // No existía ese número de comprobante
    }

    existentes.remove(numero);
    descartar(ruta, existentes);
    return true;
}


private void descartar(
        String ruta,
        HashMap<String, HashMap<String, String>> comprobantes
) throws IOException {

    try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ruta))) {
        escritor.write("{\n");

        int contador = 0;

        for (Map.Entry<String, HashMap<String, String>> entrada : comprobantes.entrySet()) {
            escritor.write("    \"" + entrada.getKey() + "\": {\n");

            HashMap<String, String> datos = entrada.getValue();
            int campo = 0;

            for (Map.Entry<String, String> dato : datos.entrySet()) {
                escritor.write(
                        "        \"" + dato.getKey() + "\": \""
                        + dato.getValue() + "\""
                );

                campo++;
                if (campo < datos.size()) {
                    escritor.write(",");
                }
                escritor.write("\n");
            }

            escritor.write("    }");

            contador++;
            if (contador < comprobantes.size()) {
                escritor.write(",");
            }
            escritor.write("\n");
        }

        escritor.write("}");
    }
}
}

