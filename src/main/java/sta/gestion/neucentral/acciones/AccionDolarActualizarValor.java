package sta.gestion.neucentral.acciones;

import java.io.*;
import java.util.*;

import org.openxava.actions.*;

public class AccionDolarActualizarValor  extends ViewBaseAction { // ViewBaseAction has getView(), addMessage(), etc

	
 
    public void execute() throws Exception { // The logic of the action
      		
		
		Properties prop = new Properties();
		
		try {
			// set the properties value
			prop.setProperty("fecha", getView().getValue("fecha").toString());
			prop.setProperty("valorDolar", getView().getValue("valorDolar").toString());
			
			// save properties to project root folder
			FileOutputStream out = new FileOutputStream(new File(this.getClass().getResource("/neucentral.properties").getFile()));
			
			prop.store(out, null);
		
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		 addMessage("El nuevo valor de u$s, se Actualizo correctamente");
	}

}