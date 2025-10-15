package sta.gestion.neucentral.acciones;

import java.util.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;

public class AccionComprasBuscar extends SearchByViewKeyAction {
    
	@Override
	public void execute() throws Exception {
		
		 super.execute(); //Busca el registro 
		 
    	// Busca la Clave selecionada y la mapea
    	Map<?, ?> id = getView().getKeyValuesWithValue();
    	  	
    	//busca la entidad segun la clave selecionada
    	Compras compras = XPersistence.getManager().find(Compras.class, getView().getValueString("id"));
    	   	
    	
    	
    	if ("PEDIDO DE COMPRA".equals(compras.getTipoDoc()))
    		addActions("Compras.ImprimirComprobante");    	
    		addActions("Compras.Registro_de_Pagos");
    		removeActions("Compras.INGRESAR STOCK");
    		
        	if (compras.getAprobado() != true) {
        		addActions("Compras.ImprimirComprobante");    	
            	removeActions("Compras.INGRESAR STOCK");
            	removeActions("Compras.Registro_de_Pagos");
            	}
            	
	    else if (compras.getMovimientoCaja().getCalculaCobroTotal().compareTo(compras.getImporteTotal()) >= 0){
	    	
	    	   		getView().setViewName("Pagada"); 
		        	getView().setValues(id); 
		        	getView().setKeyEditable(false);
		            getView().setEditable(false);
		           	removeActions("Compras.delete");
		        	removeActions("Compras.save");
		        	addActions("Compras.ImprimirComprobante");
		        	removeActions("Compras.ImprimirComprobante");
		        	removeActions("Compras.INGRESAR STOCK");
		        	getView().refresh();
		        	}
	    	else {	
	    					    		
	    		getView().setViewName("conPagos"); 
	        	getView().setValues(id); 
	        	getView().setKeyEditable(false);
	           	getView().refresh();
	        	removeActions("Compras.delete");
	        	addActions("Compras.Registro_de_Pagos");
	        	addActions("Compras.INGRESAR STOCK");
	        	}
	}
}

