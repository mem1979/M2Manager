package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;

public class AccionComprasIngresaStock extends ViewBaseAction {

	 @Override
	  public void execute() throws Exception {
		  
	   Compras compras = XPersistence.getManager().find(Compras.class, getView().getValue("id"));
	   executeAction("Ventas.save");
	   	compras.ingresaArticulos();
	    addMessage("stock_ingresado");
	  }
}
