package sta.gestion.neucentral.acciones;

import java.util.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;

public class AccionVentasBuscar extends SearchByViewKeyAction {
    
	@Override
	public void execute() throws Exception {
		
		 super.execute(); //Busca el registro 
		 
    	// Busca la Clave selecionada y la mapea
    	Map<?, ?> id = getView().getKeyValuesWithValue();
    	
     	
    	//busca la entidad segun la clave selecionada
    	Ventas ventas = XPersistence.getManager().find(Ventas.class, getView().getValueString("id"));
    	
    	if ("EFECTIVO".equalsIgnoreCase(ventas.getClientes().getTipov().toString())) {
    		getView().setLabelId("calculaSaldo", "VUELTO");
    		}
    	else { 
    		getView().setLabelId("calculaSaldo", "SALDO");} 
    	    	
        if ("PRESUPUESTO".equals(ventas.getTipoDoc()))
     			if (ventas.getAprobado() != true) {
     				
     			System.out.println("es Presupuesto y no esta aprobado");
     				
		    		removeActions("Ventas.Registro_de_Cobros");
		    		removeActions("Ventas.ImprimirComprobante");}
		    	
			    		else {
			    			
			    		System.out.println("es Presupuesto y esta aprobado");
			    		
						addActions("Ventas.ImprimirPresupuesto");
						removeActions("Ventas.ImprimirComprobante");
						}
        
	    else if (ventas.getCalculaCobroTotal().compareTo(ventas.getImporteTotal()) >= 0){
	    	
	    		System.out.println("no es presupuesto,  y el cobro es = a factura ");
	    		
		    		getView().setViewName("cobrada"); 
		        	getView().setValues(id); 
		        	getView().setKeyEditable(false);
		            getView().setEditable(false);
		           	removeActions("Ventas.ImprimirPresupuesto");
		        	removeActions("Ventas.delete");
		        	removeActions("Ventas.save");
		        	addActions("Ventas.ImprimirComprobante");
		        	removeActions("Ventas.Registro_de_Cobros");
		        	getView().refresh();
		        	}
	    	else {	
	    		
	    		System.out.println(" no se cumplen comprobaciones ");
	    		
	    		getView().setViewName("conCobros"); 
	        	getView().setValues(id); 
	        	getView().setKeyEditable(false);
	           	getView().refresh();
	        	removeActions("Ventas.ImprimirPresupuesto");
	        	removeActions("Ventas.delete");
	        	addActions("Ventas.ImprimirComprobante");
	        	}
	}
}
