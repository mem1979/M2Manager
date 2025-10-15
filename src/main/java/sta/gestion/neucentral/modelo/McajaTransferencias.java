package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;

import lombok.*;

@Embeddable

@Getter @Setter


public class McajaTransferencias {
	
	@ReadOnly
	@DefaultValueCalculator(CurrentLocalDateCalculator.class)
	LocalDate fecha;
	
	enum BancoNombreDeposito { COMAFI, NACION, CIUDAD, CENCOSUD , CREDICOOP, GALICIA, BCOPROVINCIA, HIPOTECARIO, ITAU, MACRO, PATAGONIA, PIANO, SANTANDER_RIO, SUPERVIELLE, CITIBANK, BBVA, FRANCES, DEUTSCHEBANCK, HSBC, STANDARDBANCK,   };
	@Column(length=16, nullable=true)
	@Enumerated(EnumType.STRING)
	BancoNombreDeposito banco;
	
	@Column(length=20)
	int numeroCuenta;
	
	@Money
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal monto;
		
	@File
	@Column(length=32)
	private String comprobante;
	


}
