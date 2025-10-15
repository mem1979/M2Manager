package sta.gestion.neucentral.calculadores;

import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalIngresoEfectivoHoy  implements ICalculator {

	
	private static final long serialVersionUID = 1L;
		
@Override

public Object calculate() throws Exception { 
	
	
	
	Properties properties= new Properties();
    properties.load(this.getClass().getResourceAsStream("/neucentral.properties"));
    BigDecimal valorDolar = new BigDecimal(properties.getProperty("valorDolar")); 
    
	/////////////////////////////////////////////////////////////////////////////////////
	
    Query pesos = XPersistence.getManager() 
	.createQuery("select sum(p.monto) from MovimientoCaja m inner join m.efectivo p where"
			+ " m.tipo = :tipo and"
			+ " p.fechaEfectivo = :fecha"); 
	pesos.setParameter("fecha", LocalDate.now());
	pesos.setParameter("tipo", "Registro_de_Cobro");
	
	BigDecimal totalPesos = ((BigDecimal) pesos.getSingleResult());
	
	if ( totalPesos == null) {
		totalPesos = BigDecimal.ZERO ;
		}	
  

/////////////////////////////////////////////////////////////////////////////////////
    
	Query dolar = XPersistence.getManager() 
	.createQuery("select sum(p.monto) from MovimientoCaja m inner join m.dolar p where"
			+ " m.tipo = :tipo and"
			+ " p.fechaEfectivo = :fecha"); 
	dolar.setParameter("fecha", LocalDate.now());
	dolar.setParameter("tipo", "Registro_de_Cobro");
	
	BigDecimal totalDolar = ((BigDecimal) dolar.getSingleResult());
	if (totalDolar == null)
		totalDolar = BigDecimal.ZERO;
	
	
	
    System.out.println(valorDolar);
    System.out.println(totalPesos);
    System.out.println(totalDolar);

    
    			return totalPesos.add(totalDolar.multiply(valorDolar)) ;
}    	  
	
}