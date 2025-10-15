package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;


public class AccionArticuloDetalleAnchocondicion extends OnChangePropertyBaseAction {
	
	@Override
	public void execute() throws Exception {
		
		
		
    	Articulos articulo = XPersistence.getManager().find(Articulos.class, getView().getSubview("articulos").getValueInt("numero"));
    	
    	if( articulo == null) return;
    
    	
	      if ("M2".equalsIgnoreCase(articulo.getUnd().toString())) {
	    	  
	    	getView().setEditable("ancho", true);
	     	    	 
	      }else 	 
	    	 getView().setEditable("ancho", false);
	 
	     
	}
	      
}
