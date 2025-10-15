package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionComprasBorrarOdc extends ViewBaseAction { // ViewBaseAction tiene getView(), addMessage(), etc

	public void execute() throws Exception {
	

		
		if (estaOrdenCreada() && estaAprobada() && esOrdenCompra()) {    
        	addError("¡La Orden de Compra No puede ser Eliminada! por que se encuentra APROBADA"); // El mensaje de confirmación de borrado
	               }
        else { executeAction("CRUD.delete"); // LLamamos a la acción estándar de OpenXava para borrar
				getView().clear(); // Borra la vista actual
				getView().setKeyEditable(true); // Crearemos una nueva entidad
        	}
        }
		
	  private boolean estaOrdenCreada() {
	        return getView().getValue("id") != null; // Leemos el valor de la vista
	    }
		
	  private boolean estaAprobada() {
	        Boolean aprobada = (Boolean)
	        getView().getValue("aprobado"); // Leemos el valor de la vista
	        return aprobada == null?false:aprobada;
	    }
	  
      private boolean esOrdenCompra() {
	    	return "PEDIDO DE COMPRA".equals(getView().getValueString("tipoDoc"));
	    } 
}
