package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionProveedoresNuevo extends NewAction {
	
    public void execute() throws Exception {
        getView().setViewName("nuevo");
         super.execute();
    }
}