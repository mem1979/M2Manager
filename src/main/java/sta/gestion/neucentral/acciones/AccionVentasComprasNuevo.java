package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionVentasComprasNuevo extends NewAction {
    public void execute() throws Exception {
    	
    	getView().setViewName(getDefaultValues());
    	super.execute();
    	getView().setEditable("aprobado", false);
       
    }

}
