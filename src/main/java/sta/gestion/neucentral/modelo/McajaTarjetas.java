package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.hibernate.validator.constraints.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;

import lombok.*;

@Embeddable

@Getter @Setter


	
public class McajaTarjetas {
	
		
		
		enum TargetaNombre { VISA, MASTERCARD, MAESTRO, CENCOSUD , NARANJA, WILO, AMERICAN_EXPRESS, CABAL };
		@Column(length=16, nullable=false)
		@Enumerated(EnumType.STRING)
		TargetaNombre tarjetaNombre;
		
		
		@ReadOnly
		@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual		
		LocalDate fechaTarjeta;
		
		@Column(length=19)
		@CreditCardNumber(ignoreNonDigitCharacters=true)
		@Mask("0000-0000-0000-0000")
		String	numeroTarjeta;
			
		
		@Money
		@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
		BigDecimal monto;
		
	

}
