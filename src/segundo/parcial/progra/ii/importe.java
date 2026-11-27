/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package segundo.parcial.progra.ii;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 *
 * @author jackspock
 */
public class importe {
    
    public int pago(int dia) {

        switch (dia) {

            case 1: // Lunes
                return 4000;

            case 2: // Martes
                return 4000;

            case 3: // Miércoles
                return 4000;

            case 4: // Jueves
                return 2500;

            case 5: // Viernes
                return 5000;

            case 6: // Sábado
                return 6000;

            case 7: // Domingo
                return 6000;

            default:
                throw new IllegalArgumentException("Día incorrecto.");
        }
    }

    
    
    public void guardar_importe(int reserva, String usuario) throws IOException {

    leer_archivos_usuario usu = new leer_archivos_usuario();

    String ruta = "src/segundo/parcial/progra/ii/usuarios.json";

    // Leer los usuarios
    HashMap<String, HashMap<String, Object>> usuarios =
            usu.leerU(ruta);

    // Buscar el perfil correspondiente
    HashMap<String, Object> perfil = usuarios.get(usuario);

    if (perfil == null) {
        System.out.println("Usuario inexistente.");
        return;
    }

    // Obtener las reservas del usuario
    ArrayList<Integer> reservas =
            (ArrayList<Integer>) perfil.get("reservas");

    // Agregar el nuevo número de comprobante
    reservas.add(reserva);
    
        System.out.println(perfil);

    // Guardar los cambios
    usu.escribirU(ruta, perfil);
}
    
}
