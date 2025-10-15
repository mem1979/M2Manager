package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionArticuloMontoDolarenPesos extends OnChangePropertyBaseAction {
	
	@Override
	public void execute() throws Exception {
	
		if (esDolar()) { // (2)
			getView().setHidden("costoEnPesos", false);
		}else {
			getView().setHidden("costoEnPesos", true);
        }
				 
    }
	
	  private boolean esDolar() {
	        Boolean dolar = (Boolean)
	            getView().getValue("dolar"); // Leemos el valor de la vista
	        return dolar == null?false:dolar;
	    }
}
