package sta.gestion.neucentral.acciones;

import java.util.*;

import org.hibernate.*;
import org.openxava.actions.*;

public class AccionClientesEditarPresupuesto extends EditElementInCollectionAction   {
	
private String idVentas;

	public void execute() throws Exception {
		
		 try {
     
    	Map<?, ?> key = (Map<?, ?>) getCollectionElementView().getCollectionTab().getTableModel().getObjectAt(getRow());
    	setIdVentas((String) key.get("id"));
                
        showNewView();                                        
        getView().setModelName("Ventas"); 
        getView().setValues(key);                             
        getView().findObject();                               
        getView().setKeyEditable(false);
        getView().setEditable(true);
        setControllers("editarPresupuestoCliente");                             
    }
    catch (ObjectNotFoundException ex) {
        getView().clear();
        addError("object_not_found");
    }
    catch (Exception ex) {
        ex.printStackTrace();
        addError("system_error");
    }
}

	public String getIdVentas() {
		return idVentas;
	}

	public void setIdVentas(String idVentas) {
		this.idVentas = idVentas;
	}

}
