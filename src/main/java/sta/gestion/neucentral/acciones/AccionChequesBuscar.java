package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionChequesBuscar extends SearchByViewKeyAction {
    
	@Override
	public void execute() throws Exception {
		
		 super.execute(); //Busca el registro
		 
		 if ("VENCIDO".equalsIgnoreCase(getView().getValueString("alertaVencimiento"))) {
				getView().setValueNotifying("condicion", "ANULADO");
		 		getView().setValueNotifying("notas","CHEQUE VENCIDO");
		 		executeAction("TypicalNotResetOnSaveNoNavegacion.save");
		 }
		 
		 			 
				 	//por defecto no se edita
				 getView().setEditable("bancoNombre", false);
				 getView().setEditable("numeroCheque", false);
				 getView().setEditable("fecha", false);
				 getView().setEditable("monto", false);
				 getView().setEditable("numeroCuenta", false);
			     getView().setEditable("bancoNombreDeposito", false);
			     getView().setEditable("fechaDeposito", false);
			     getView().setEditable("notas", false);
			     
			     	//por defecto no se visualiza
				 getView().setHidden("numeroCuenta", true);
			     getView().setHidden("bancoNombreDeposito", true);
			     getView().setHidden("fechaDeposito", true);
			     getView().setHidden("movimientoCajaPago", true);
			     getView().setHidden("movimientoCajaPago", false);
				 getView().setHidden("movimientoCajaCobro", false);
			     removeActions("McajaCheques.AnularCheque");
			     removeActions("McajaCheques.DepositarCheque");
			     removeActions("McajaCheques.delete");
			     
		     
	     	// Evalua la condicion de Cheque y presenta la entidad segun corresponda
	     switch (getView().getValueString("condicion")) {
			
		    case "CARTERA":
		    	addActions("McajaCheques.AnularCheque");
			    addActions("McajaCheques.DepositarCheque");
			    addActions("McajaCheques.delete");
			    getView().setEditable("notas", true);
			    getView().setHidden("movimientoCajaPago", true);
		    	break; // Salir del switch
		        
		    case "ENTREGADO":
		    	getView().setEditable("notas", true);
		    	addActions("McajaCheques.AnularCheque");
		    	addInfo("Cheque ENTREGADO");
		    	break; // Salir del switch
		        
		    case "DEPOSITADO":
		       	getView().setHidden("numeroCuenta", false);
		    	getView().setHidden("bancoNombreDeposito", false);
		    	getView().setHidden("fechaDeposito", false);
		    	getView().setHidden("movimientoCajaPago", true);
		    	addInfo("Cheque DEPOSITADO");
		    	break; // Salir del switch
		        
		    case "ANULADO":
		    	addError("Cheque ANULADO");
		    	addActions("CRUD.delete");
		    	getView().setHidden("movimientoCajaPago", true);
		    	break; // Salir del switch
		        
		    case "PROPIO":
		    	getView().setHidden("movimientoCajaCobro", true);
		    	if(getView().getValue("notas").equals("")) {
		    		getView().setValueNotifying("notas","CHEQUE PROPIO");
		    	}
		    	addInfo("Cheque PROPIO");
		    	break; // Salir del switch
			}
	}
}	 
		 
	
