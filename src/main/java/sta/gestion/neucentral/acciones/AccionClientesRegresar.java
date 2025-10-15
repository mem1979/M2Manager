package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionClientesRegresar extends ViewBaseAction implements INavigationAction {

	public void execute() throws Exception {
		getPreviousView().refresh();
		returnToPreviousView();
		
	}	
	
	public String [] getNextControllers() {
		return PREVIOUS_CONTROLLERS;		
	}
	
	public String getCustomView() {
		return PREVIOUS_VIEW; 
	}

}