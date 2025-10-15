package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionClientesNuevo extends NewAction {
	
    public void execute() throws Exception {
        getView().setViewName("nuevo");
         super.execute();
    }
}