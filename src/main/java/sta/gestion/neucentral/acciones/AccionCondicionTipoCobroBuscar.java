package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionCondicionTipoCobroBuscar extends SearchByViewKeyAction {
	
	@Override
	public void execute() throws Exception {
	
	super.execute(); //Busca el registro 	
	
		switch (getView().getValueString("tipov")) {
 		
 	    case "CTACTE":
 	        getView().setHidden("ventasSaldo", false);
	        getView().setHidden("CUENTACORRIENTE", false);
	    break; // Salir del switch
 	    case "EFECTIVO":
 	    	getView().setHidden("ventasSaldo", true);
		    getView().setHidden("CUENTACORRIENTE", true);
		break; }// Salir del switch
	}
	
}