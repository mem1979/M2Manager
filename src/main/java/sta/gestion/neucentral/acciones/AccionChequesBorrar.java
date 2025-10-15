package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;
import org.openxava.jpa.*;
import org.openxava.util.*;

import sta.gestion.neucentral.modelo.*;

public class AccionChequesBorrar extends ViewBaseAction { // ViewBaseAction tiene getView(), addMessage(), etc

	public void execute() throws Exception {
	
	String id = getView().getSubview("movimientoCajaCobro").getValueString("id");
			
		if (!"CARTERA".equalsIgnoreCase(getView().getValueString("condicion"))) {    
        	addError(XavaResources.getString("no_puede_borrar_cheque", getView().getValueString("condicion"))); 
	             return;}
              	
        	executeAction("CRUD.delete"); // LLamamos a la acción estándar de OpenXava para borrar
            getView().clear();
            getView().setEditable(false);
            removeActions("McajaCheques.AnularCheque");
    	    removeActions("McajaCheques.DepositarCheque");
    	    removeActions("McajaCheques.delete");
    	   	MovimientoCaja caja = XPersistence.getManager().find(MovimientoCaja.class, id);
			caja.actualizarCobroSaldo();
			}
}
