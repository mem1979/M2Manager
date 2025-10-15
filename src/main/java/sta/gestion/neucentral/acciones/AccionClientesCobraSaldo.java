package sta.gestion.neucentral.acciones;

import java.util.*;

import org.hibernate.*;
import org.openxava.actions.*;

public class AccionClientesCobraSaldo extends ViewElementInCollectionAction  {
	
private String idVentas;

	public void execute() throws Exception {
		
		 try {
     
    	Map<?, ?> key = (Map<?, ?>) getCollectionElementView().getCollectionTab().getTableModel().getObjectAt(getRow());
    	setIdVentas((String) key.get("id"));
                
        showNewView();                                        
        getView().setModelName("Ventas"); 
        getView().setViewName("cobrada");
        getView().setValues(key);                             
        getView().findObject();                               
        getView().setKeyEditable(false);
        getView().setEditable(false);
        setControllers("VentasCobrosCliente");                             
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
 