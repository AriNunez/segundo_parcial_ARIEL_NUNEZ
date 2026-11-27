/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.ItemCarrito;
import modelo.Producto;
import persistence.GestorArchivos;

/**
 *
 * @author ariel
 */
public class VistaPrincipalController {
    
    @FXML
    private TableView tblProductos;
    
    @FXML
    private TableColumn colNombre;
    @FXML
    private TableColumn colPrecio;
    @FXML
    private TableColumn colStock;
    
    @FXML
    private TextField txtCantidad;
    
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnConfirmarCompra;
    
    @FXML
    private ListView lstCarrito;
    
    
    private GestorArchivos<Producto> gestorProductos = new GestorArchivos<>();
    private ObservableList<Producto> productos = FXCollections.observableArrayList();
    private ObservableList<ItemCarrito> carrito = FXCollections.observableArrayList();
    
    @FXML
    public void initialize(){
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        
        try{
            List<Producto> listaCargada = gestorProductos.leerBinario("data/productos.dat");
            productos.addAll(listaCargada);
            tblProductos.setItems(productos);
            
        }catch(Exception e){
            mostrarAlerta(Alert.AlertType.ERROR, "Error de lectura de archivo", "No se pudo cargar el archivo de productos: " + e.getMessage());
        }
        
        lstCarrito.setItems(carrito);
    }
    
    @FXML
    public void agregarProducto(){
        Producto seleccionado = (Producto) tblProductos.getSelectionModel().getSelectedItem();
        int cantidad;
        int cantidadTotal;
        ItemCarrito itemExistente = null;
        
        if(seleccionado != null){
            
            try{
                cantidad = Integer.parseInt(txtCantidad.getText().trim());
                if(cantidad > 0 ){
                    
                    for(ItemCarrito item : carrito){
                        if(item.getProducto().equals(seleccionado)){
                            itemExistente = item;
                            break;
                        }
                    }
                    
                    if(itemExistente != null){
                        cantidadTotal = cantidad + itemExistente.getCantidad();
                    }else{
                        cantidadTotal = cantidad;
                    }
                    
                    if(cantidadTotal <= seleccionado.getStock()){
                        if(itemExistente != null){
                            itemExistente.setCantidad(cantidadTotal);
                            lstCarrito.refresh();
                        }else{
                            carrito.add(new ItemCarrito(seleccionado,cantidad));
                        }
                        txtCantidad.clear();
                        
                    }else{
                        mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente", "No hay stock suficiente. Stock disponible: " + seleccionado.getStock());
                    }
                    
                    
                }else{
                    mostrarAlerta(Alert.AlertType.WARNING, "Cantidad invalida", "La cantidad debe ser mayor a 0");
                }
            }catch(Exception e){
                mostrarAlerta(Alert.AlertType.WARNING, "Cantidad invalida", "Ingrese un numero entero valido");
            }
        }else{
            mostrarAlerta(Alert.AlertType.WARNING, "Atencion", "Debe seleccionar un producto de la tabla");
        }
    }
    
    @FXML
    public void confirmarCompra(){
        StringBuilder ticket = new StringBuilder();
        double total = 0;
        Producto producto = null;
        
        if(!carrito.isEmpty()){
            ticket.append("Nombre producto\t\tCantidad\tSubtotal\n");
            ticket.append("-------------------------------------\n");
            
            for(ItemCarrito item : carrito){
                producto = item.getProducto();
                double subtotal = item.getSubtotal();
                total = total + subtotal;
                
                ticket.append(producto.getNombre()).append("\t\t")
                        .append(item.getCantidad()).append("\t\t$")
                        .append(subtotal).append("\n");
                
                producto.setStock(producto.getStock() - item.getCantidad());
            }
            
            ticket.append("-------------------------------------\n");
            ticket.append("TOTAL A PAGAR: $").append(total);
            
            try{
                gestorProductos.guardarTexto(ticket.toString(), "data/ticket.txt");
                gestorProductos.guardarBinario(new ArrayList<>(productos), "data/productos.dat");
                
                carrito.clear();
                tblProductos.refresh();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Compra confirmada", "Compra realizada con exito. Total: $" + total);
            }catch(Exception e){
                mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", "No se pudo actualizar el stock o generar el ticket: " + e.getMessage());
            }
        }else{
            mostrarAlerta(Alert.AlertType.WARNING, "Carrito vacio", "Debe agregar al menos un producto al carrito para confirmar compra");
        }
    }
    
    private void mostrarAlerta(Alert.AlertType tipo,String titulo,String mensaje){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
    
}
