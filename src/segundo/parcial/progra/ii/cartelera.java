/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package segundo.parcial.progra.ii;

import java.util.Scanner;

/**
 *
 * @author jackspock
 */
public class cartelera {
    
    public String peliculas() {
        
        int opcion;
        boolean bandera = true; 
        Scanner in = new Scanner(System.in);
        
        while (bandera == true) { 
            
            //aca los nombres son una referencia para evitar infracciones por derecho de autor
            
            System.out.println("elija una pelicula disponible: \n1-jarrys popote \n2- super mariano\n3- la pasion del crisol \n3- the true show \n4- lo que el aire se volo");
            opcion = in.nextInt();
            
            switch (opcion) { 
            case 1:
                
                break;
            default:
                throw new AssertionError();
        }
            
        }
    
        return null;
    }
    
}
