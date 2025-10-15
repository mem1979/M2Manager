package sta.gestion.neucentral.calculadores;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

import lombok.*;
import sta.gestion.neucentral.modelo.*;

public class CalculadorDtoCliente implements ICalculator {

	private static final long serialVersionUID = 1L;
		
	@Getter @Setter
	  
	String numeroCliente;
	 

	  @Override
	  public Object calculate() throws Exception {
		  Clientes clientes = XPersistence.getManager().find(Clientes.class, numeroCliente); // Busca el cliente
	      
	      return clientes.getDescuento();    // Retorna descuento del cliente al campo calculado
	     }

	}