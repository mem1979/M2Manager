package sta.gestion.neucentral.acciones;

import java.util.*;

import org.openxava.actions.*;
import org.openxava.model.*;

import sta.gestion.neucentral.modelo.*;

public class AccionChequesQuitarReferenciasPago extends RemoveSelectedInCollectionAction { // 1
	
	@SuppressWarnings("unchecked")
	protected void removeElement(@SuppressWarnings("rawtypes") Map values) throws Exception {
	
		    Map<String, Object>[] clavesSeleccionadas = getSelectedKeys(); // Obtenemos las filas seleccionadas
		    if (clavesSeleccionadas != null) {
		        for (int i = 0; i < clavesSeleccionadas.length; i++) { // Iteramos sobre las filas seleccionadas
		            Map<String, Object> clave = clavesSeleccionadas[i]; // Obteniendo la clave de cada entidad
		           	McajaCheques cheques = (McajaCheques) MapFacade.findEntity(getCollectionElementView().getModelName(), clave); // Buscamos la factura usando la clave tecleada (4)
		           	cheques.setCondicion("CARTERA");
		           	getCollectionElementView().refresh();
		               
		            }
		           
		        }
		   	super.removeElement(values);
		    }
		
}   
	
	
	 
		 
		