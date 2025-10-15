package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionVentasComprasGuardar extends SaveAction { 
	   
		public void execute() throws Exception {
			
		super.execute(); // La lógica estándar de grabación 
		getView().setEditable("aprobado", true);
		}
	}
