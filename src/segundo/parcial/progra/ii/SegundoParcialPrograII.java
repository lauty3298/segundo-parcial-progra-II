/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package segundo.parcial.progra.ii;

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

        while (true) {
            System.out.println("\n--- BIENVENIDO AL CINE ---");
            System.out.println("1. Registrar cuenta");
            System.out.println("2. Iniciar sesión");
            System.out.println("3. Salir");
            System.out.print("Seleccione una opción: ");
            
            int opcion = in.nextInt();
            in.nextLine();

            switch (opcion) {
                case 1:
                    usu.setRegistrar("");
                    break;
                case 2:
                    usu.setLogear("");
                    break;
                case 3:
                    System.out.println("¡Gracias por usar el sistema!");
                    System.exit(0);
                default:
                    System.out.println("Opción no válida.");
            }
        }
        
    }
    
}
