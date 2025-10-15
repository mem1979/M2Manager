package sta.gestion.neucentral.acciones;

import java.util.*;

import org.openxava.actions.*;
import org.openxava.model.*;

import sta.gestion.neucentral.modelo.*;

public class BuscarArticuloProveedorAlCambiar  extends OnChangeSearchAction { 
	 	
	 public void execute() throws Exception {
		
	 if("PEDIDO DE COMPRA".equals(getView().getRoot().getValueString("tipoDoc"))) {
		 super.execute();
			 Map<?, ?> clave = getView().getKeyValuesWithValue(); // getView() aquí es la de la referencia, no la principal(3)
			 if (clave.isEmpty()) return;  // Si la clave está vacía no se ejecuta más lógica   
			
			 Articulos articulos = (Articulos) MapFacade.findEntity(getView().getModelName(), clave); // Buscamos la factura usando la clave tecleada (4)
			 int numeroProveedor = getView().getRoot().getValueInt("proveedores.numero");
				 if (numeroProveedor == 0) { // Si no hay cliente lo llenamos (6)
					 getView().setValue("numero", articulos.getProveedores().getNumero());
					 getView().refresh();
			        } 
				 else { // Si ya hay un cliente verificamos que coincida con el cliente de la factura (7)
			            if (numeroProveedor != articulos.getProveedores().getNumero()) {
			                addError("El codigo del Articulo no Pertenece al Proveedor "); 
			             //       factura.getCliente().getNumero(), factura, numeroCliente);
			                getView().clear();
			            }
				 	}
		}else {
			 
			 super.execute();
		 
		}
	 }
}	 