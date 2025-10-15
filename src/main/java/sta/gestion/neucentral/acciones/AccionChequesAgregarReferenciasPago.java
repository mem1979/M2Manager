package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionChequesAgregarReferenciasPago extends GoAddElementsToCollectionAction { // Lógica estándar para ir a la lista que
    // permite añadir elementos a la colección
	public void execute() throws Exception {
	super.execute(); // Ejecuta la lógica estándar, la cual muestra un diálogo
	
	getTab().setBaseCondition( "${condicion} = 'CARTERA'"); // en la lista de pedidos a añadir
	}
	 public String getNextController() { // Añadimos este método
		   return "AccionChequesAgregar"; // El controlador con las acciones disponibles
		    } 
}