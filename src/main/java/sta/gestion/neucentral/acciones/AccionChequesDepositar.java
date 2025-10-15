package sta.gestion.neucentral.acciones;

import java.time.*;

import org.openxava.actions.*;
import org.openxava.util.*;

public class AccionChequesDepositar extends ViewBaseAction { // ViewBaseAction tiene getView(), addMessage(), etc

	public void execute() throws Exception {
	
				
		if (!"CARTERA".equalsIgnoreCase(getView().getValueString("condicion"))) {    
        	addError(XavaResources.getString("no_puede_depositar_cheque", getView().getValueString("condicion"))); 
	             return;}
		
	        getView().setValueNotifying("condicion", "DEPOSITADO"); 
	        getView().setHidden("numeroCuenta", false);
	    	getView().setHidden("bancoNombreDeposito", false);
	    	getView().setHidden("fechaDeposito", false);
	    	getView().setEditable("numeroCuenta", true);
	    	getView().setEditable("bancoNombreDeposito", true);
	    	getView().setEditable("fechaDeposito", true);
	    	getView().setValue("fechaDeposito", LocalDate.now());
	    	
	    if(getView().getValueInt("numeroCuenta") == 0 || getView().getValueString("bancoNombreDeposito").isEmpty()) {
	               addError("cheque_depositado_nota");
	               getView().setValueNotifying("condicion", "CARTERA");
	               removeActions("McajaCheques.delete");
	               removeActions("McajaCheques.AnularCheque");
	            return;}
	            
	    executeAction("TypicalNotResetOnSave.save"); // LLamamos a la acción estándar de OpenXava para grabar
	    getView().setEditable("numeroCuenta", false);
    	getView().setEditable("bancoNombreDeposito", false);
    	getView().setEditable("fechaDeposito", false);
    	removeActions("McajaCheques.AnularCheque");
	    removeActions("McajaCheques.DepositarCheque");
	    removeActions("McajaCheques.delete");
	   	addWarning("el Cheque fue DEPOSITADO ");
		}
}
