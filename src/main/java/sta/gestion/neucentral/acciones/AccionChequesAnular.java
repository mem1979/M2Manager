package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;
import org.openxava.jpa.*;
import org.openxava.util.*;

import sta.gestion.neucentral.modelo.*;

public class AccionChequesAnular   extends ViewBaseAction { // ViewBaseAction tiene getView(), addMessage(), etc

	public void execute() throws Exception {
	
	String id = getView().getSubview("movimientoCajaCobro").getValueString("id");
			
		if ("ANULADO".equalsIgnoreCase(getView().getValueString("condicion")) || "DEPOSITADO".equalsIgnoreCase(getView().getValueString("condicion"))) {    
        	addError(XavaResources.getString("no_puede_anular_cheque", getView().getValueString("condicion"))); 
	             return;}
		
	        getView().setValue("condicion", "ANULADO");  	
	    
	        if(getView().getValueString("notas").isEmpty()) {
	               addError("cheque_anular_nota");
	               getView().setValue("condicion", "CARTERA");
	            return;}
	            
	    executeAction("TypicalNotResetOnSave.save"); // LLamamos a la acción estándar de OpenXava para grabar
	    getView().setEditable(false);
	    removeActions("McajaCheques.AnularCheque");
	    removeActions("McajaCheques.DepositarCheque");
	    MovimientoCaja caja = XPersistence.getManager().find(MovimientoCaja.class, id);
		caja.actualizarCobroSaldo();
		getView().refresh();
		addWarning("El Cheque fue ANULADO y se registro el Saldo Deudor.");
		}
}
