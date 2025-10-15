package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.model.*;

import lombok.*;
import sta.gestion.neucentral.auxiliares.*;

@Entity
@Getter @Setter
@Tab(editors="List, Calendar", properties="fecha, categoria, descripcion, importe")
public class Gastos extends Identifiable {

  @Required
  @DefaultValueCalculator(CurrentLocalDateCalculator.class)
  private LocalDate fecha;

  // Solo RUBROS de GASTOS (enGastos = true) → RG**
  @NoCreate
  @NoModify
  @ManyToOne(optional = false)
  @DescriptionsList(
    descriptionProperties = "nombre",
    order = "${codigo} asc",
    condition = "${enGastos} = true"     // filtra Rubros RG
    // alternativa por prefijo: condition = "${codigo} like 'RG__'"
  )
  private Rubros rubro;

  // Solo CATEGORÍAS de GASTOS (enGastos = true) del rubro elegido
  @ManyToOne(optional = false)
  @DescriptionsList(
    descriptionProperties = "nombre",
    depends = "rubro",
    order = "${codigo} asc",
    condition = "${enGastos} = true and ${rubro.id} = ?" // Categorías CG del rubro seleccionado
    // alternativa por prefijo: "... and ${codigo} like 'CG__'"
  )
  private Categorias categoria;

  @Required
  @Column(length = 50)
  private String descripcion;

  @Money
  @DefaultValueCalculator(ZeroBigDecimalCalculator.class)
  private BigDecimal importe;

  @TextArea
  private String notas;
}

