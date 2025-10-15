package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionVentasBorrarPresupuesto extends ViewBaseAction { // ViewBaseAction tiene getView(), addMessage(), etc

	public void execute() throws Exception {
	

		
		if (estaPresupuestoCreado() && estaAprobado() && esPresupuesto()) {    
        	addError("!El Documento Comercial No puede ser Eliminado por que se encuentra APROBADO"); // El mensaje de confirmación de borrado
	               }
        else { executeAction("CRUD.delete"); // LLamamos a la acción estándar de OpenXava para borrar
				getView().clear(); // Borra la vista actual
				getView().setKeyEditable(true); // Crearemos una nueva entidad
        	}
        }
		
		private boolean estaPresupuestoCreado() {
		    return getView().getValue("id") != null; // Leemos el valor de la vista
		}

		private boolean estaAprobado() {
		    Boolean aprobado = (Boolean)getView().getValue("aprobado"); // Leemos el valor de la vista
		    return aprobado == null?false:aprobado;
		}


		private boolean esPresupuesto() {
		return "PRESUPUESTO".equalsIgnoreCase(getView().getValueString("tipoDoc"));
			
			} 
		  
		

}