package sta.gestion.neucentral.acciones;

import java.util.*;

import org.hibernate.*;
import org.openxava.actions.*;

public class AccionProveedoresEditaOdc  extends EditElementInCollectionAction   {

	private String idCompras;

	public void execute() throws Exception {
		
		 try {
     
    	Map<?, ?> key = (Map<?, ?>) getCollectionElementView().getCollectionTab().getTableModel().getObjectAt(getRow());
    	setIdCompras((String) key.get("id"));
                
        showNewView();                                        
        getView().setModelName("Compras"); 
        getView().setValues(key);                             
        getView().findObject();                               
        getView().setKeyEditable(false);
        getView().setEditable(true);
        setControllers("editarOdcProveedor");                             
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

	public String getIdCompras() {
		return idCompras;
	}

	public void setIdCompras(String idVentas) {
		this.idCompras = idVentas;
	}

}
 