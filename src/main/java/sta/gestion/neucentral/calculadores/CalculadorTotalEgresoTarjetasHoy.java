package sta.gestion.neucentral.calculadores;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalEgresoTarjetasHoy implements ICalculator {
	
	
	private static final long serialVersionUID = 1L;
		

@Override
public Object calculate() throws Exception { 
	Query query = XPersistence.getManager() 
	.createQuery("select sum(t.monto) from MovimientoCaja mc inner join mc.tarjetas t where"
	        		+ " t.fechaTarjeta = :fecha AND"
	        		+ " mc.tipo = :tipo"); 
			query.setParameter("fecha", LocalDate.now());
	        query.setParameter("tipo", "Registro_de_Pago");
	        
	 BigDecimal totalEgresoTarjetas = (BigDecimal) query.getSingleResult();
	 return totalEgresoTarjetas == null ? BigDecimal.ZERO : totalEgresoTarjetas;
    	}  
}