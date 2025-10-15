package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;

import lombok.*;
import sta.gestion.neucentral.calculadores.*;

@Embeddable

@Getter @Setter


public class McajaEfectivoPesosDolar {
	
	
		int numero;
		
		@ReadOnly
		@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual		
		LocalDate fechaEfectivo;
		
		@ReadOnly
		@Money
		@DefaultValueCalculator(CalculadorValorDolar.class)
		BigDecimal valorDolar;
				
		@Money
		@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
		BigDecimal monto;

		@ReadOnly
		@Money
		@Depends("valorDolar, monto")
		public BigDecimal getTotalPesos() {
			if (monto == null || monto == BigDecimal.ZERO) return BigDecimal.ZERO;
			return monto.multiply(valorDolar);
			}
		
}
