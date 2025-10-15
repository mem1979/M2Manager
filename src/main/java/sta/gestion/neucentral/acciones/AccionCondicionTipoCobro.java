package sta.gestion.neucentral.acciones;

import java.math.*;

import org.openxava.actions.*;

import lombok.*;

@Getter @Setter

public class AccionCondicionTipoCobro extends OnChangePropertyBaseAction {

@Override
	public void execute() throws Exception {
		
	System.out.println(getView().getValueString("calculaSaldo"));
		
		 switch (getView().getValueString("tipov")) {
 		
 	    case "CTACTE":
 	    	    getView().setHidden("ventasSaldo", false);
	            getView().setHidden("CUENTACORRIENTE", false);
 	    break;
 	    // Salir del switch
 	    case "EFECTIVO":
 	    	
 	    	if (tieneSaldo()) {
		    	getView().setHidden("ventasSaldo", true);
		    	getView().setHidden("CUENTACORRIENTE", true);
 	    	} else { 
 	        addError("Cuenta con Saldos pendientes");
 	        getView().refresh();
 	          	}
 	    break; }
		 // Salir del switch
		 }

private boolean tieneSaldo() {
		return getView().getValue("calculaSaldo") == BigDecimal.ZERO || getView().getValue("calculaSaldo") == null ;
		
		} 
	
}
	


