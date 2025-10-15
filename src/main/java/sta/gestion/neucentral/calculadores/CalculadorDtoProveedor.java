package sta.gestion.neucentral.calculadores;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

import lombok.*;
import sta.gestion.neucentral.modelo.*;

public class CalculadorDtoProveedor implements ICalculator {

	private static final long serialVersionUID = 1L;
		
	@Getter @Setter
	  
	int numeroProveedor;
	 

	  @Override
	  public Object calculate() throws Exception {
		  Proveedores proveedores = XPersistence.getManager().find(Proveedores.class, numeroProveedor); // Busca el Proveedor
	      
	      return proveedores.getDescuento();    // Retorna Descuento del Cliente
	     }

	}
