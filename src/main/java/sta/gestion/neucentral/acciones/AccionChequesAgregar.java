package sta.gestion.neucentral.acciones;

import java.rmi.*;
import java.time.*;
import java.util.*;

import javax.ejb.*;

import org.openxava.actions.*;
import org.openxava.model.*;
import org.openxava.util.*;
import org.openxava.validators.*;

import sta.gestion.neucentral.modelo.*;

public class AccionChequesAgregar   extends AddElementsToCollectionAction { // Lógica estándar para añadir
 
	
	public void execute() throws Exception {
		super.execute(); // Usamos la lógica estándar "tal cual"
	getView().refresh(); // Para visualizar datos frescos, incluyendo los importes
	}    
                   // recalculados, que dependen de las líneas de detalle

	protected void associateEntity(@SuppressWarnings("rawtypes") Map clave) // El método llamado para asociar
	throws ValidationException, // cada entidad a la principal, en este caso para
	XavaException, ObjectNotFoundException,// asociar cada pedido a la factura
	FinderException, RemoteException
	{
	super.associateEntity(clave); // Ejecuta la lógica estándar (1)
	McajaCheques cheques = (McajaCheques) MapFacade.findEntity("McajaCheques", clave); // (2)
	cheques.setCondicion("ENTREGADO"); 
	cheques.setFechaEgresoCheque(LocalDate.now());
	getCollectionElementView().setValue("condicion", "ENTREGADO");
	}
}