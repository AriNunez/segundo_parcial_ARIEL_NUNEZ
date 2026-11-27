/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistence;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

/**
 *
 * @author ariel
 */
public class GestorArchivos<T> {
    
    public List<T> leerBinario(String ruta) throws FileNotFoundException, IOException, ClassNotFoundException{
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ruta))){
            return (List<T>) ois.readObject();
        }
    }
    
    public void guardarBinario(List<T> lista,String ruta) throws FileNotFoundException, IOException{
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ruta))){
            oos.writeObject(lista);
        }
    }
    
    public void guardarTexto(String contenido,String ruta) throws IOException{
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(ruta,false))){
            bw.write(contenido)
;        }
    }
}
