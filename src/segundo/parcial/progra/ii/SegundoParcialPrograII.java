/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package segundo.parcial.progra.ii;

import java.util.HashMap;
import java.util.Scanner;

/**
 *
 * @author jackspock
 */
public class SegundoParcialPrograII {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        loguear_registrar usu = new loguear_registrar("", "");
        Scanner in = new Scanner(System.in);
        int opcion;
        
        HashMap<String, Object> perfil_activo = null;
        boolean bandera = true;
        boolean bandera2 = true;
        
        while (bandera == true) {
            System.out.println("\n--- BIENVENIDO AL CINE ---\n"
                    + "1- Registrar cuenta\n"
                    + "2- Iniciar sesión\n"
                    + "3- Salir\n"
                    + "Seleccione una opción: ");
            
            try {
                
                opcion = in.nextInt();
            
                switch (opcion) {
                    case 1:
                        usu.setRegistrar("");
                        break;
                   case 2:

                       perfil_activo = usu.setLogear();

                        if (perfil_activo != null) {
                            bandera = false;
                        } else {
                            System.out.println("No se pudo iniciar sesión."); // si perfil_activo sigue vacio no encontro nada y no inicia el segundo menu
                        }

                        break;
                    case 3:
                        System.out.println("¡Gracias por usar el sistema!");
                        bandera = false;
                        bandera2 = false;
                    default:
                        System.out.println("Opción no válida.");
                }

                } catch (Exception e) {
                    System.out.println("seleccion invalida.\n ---");
                    in.nextLine();
                    
                }
            
            
        }
        
        // aca se entra si es que el usuario inicio sesion

        System.out.println("bienvenido/a " + perfil_activo.get("usuario"));
        
        cartelera cartelera = new cartelera();
        ver_reservas reservas = new ver_reservas("", "");
        
        while (bandera2) { 
            
            System.out.println("MENU PRINCIPAL---");
                System.out.println(
                      "1- ver cartelera\n"
                    + "2- ver reservas\n"
                    + "3- salir");
            try {
                opcion = in.nextInt();
            
                switch (opcion) {
                    case 1:
                        cartelera.peliculas(perfil_activo);
                        break;
                   case 2:
                       String anuncio = reservas.reservas(perfil_activo);
                       
                       System.out.println(anuncio);
                        break;
                    case 3:
                        System.out.println("¡Gracias por usar el sistema!");
                        bandera2 = false;
                    default:
                        System.out.println("Opción no válida.");
                }

                } catch (Exception e) {
                    System.out.println("seleccion invalida.\n ---");
                    in.nextLine();
                    
                }
            
        }
        
    }
    
}
