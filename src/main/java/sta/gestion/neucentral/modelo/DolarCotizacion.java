package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;

import javax.validation.constraints.*;

import org.hibernate.validator.constraints.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;

import lombok.*;
import sta.gestion.neucentral.calculadores.*;


@Getter @Setter

public class DolarCotizacion {

@Required	
@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
LocalDate fecha;

@Money
@Required
@DefaultValueCalculator(CalculadorValorDolar.class)
@Digits(integer=6, fraction=2)
BigDecimal valorDolar;

@ReadOnly
@DefaultValueCalculator(value=StringCalculator.class,
						properties=@PropertyValue(name="string", value="https://bluelytics.com.ar/#!/"))
@URL
String dolarOnline;
}