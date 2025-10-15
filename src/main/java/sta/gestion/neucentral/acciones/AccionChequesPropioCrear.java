package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionChequesPropioCrear extends CreateNewElementInCollectionAction {
	
	public void execute() throws Exception {
		super.execute();
		getCollectionElementView().setValue("condicion", "PROPIO");
		addMessage("El pago con Cheque Propio, No registra Salida de CAJA");
}
	
}	
