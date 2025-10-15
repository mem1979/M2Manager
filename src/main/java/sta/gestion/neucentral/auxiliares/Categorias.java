package sta.gestion.neucentral.auxiliares;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.jpa.*;
import org.openxava.model.*;
import org.openxava.validators.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;
import sta.gestion.neucentral.anotaciones.*;

@Entity
@Getter @Setter

@View(members =
  "codigo, enGastos;" +
  "rubro;" +
  "nombre"
)
public class Categorias extends Identifiable {

  @OnChange(OnChangeEnGastosCategoriaAction.class)
  @DefaultValueCalculator(FalseCalculator.class)
  @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
  private boolean enGastos;

  /**
   * Rubro dependiente de enGastos:
   *  - enGastos=true  → muestra solo RG**
   *  - enGastos=false → muestra solo R**
   *
   * NOTA: usamos 2 veces 'enGastos' en depends para alimentar los 2 '?'
   * de la condición booleana.
   */
 
  @ManyToOne(optional = false)
  @DescriptionsList(
    descriptionProperties = "nombre",
    order = "${codigo} asc",
    depends = "enGastos, enGastos",
    condition =
      "( ? = true  and ${codigo} like 'RG__') " +
      "or ( ? = false and ${codigo} like 'R__')"
  )
  private Rubros rubro;

  /** Código visible:
   *  - C01..C99  si enGastos=false
   *  - CG01..CG99 si enGastos=true
   *  Único por rubro.
   */
  @SearchKey
  @ReadOnly
  @Column(length = 4, nullable = false) // CG + 2 dígitos = 4
  private String codigo;

  @Required
  @Mayuscula
  @Column(length = 60, nullable = false)
  private String nombre;

  /* ===================== Generación / Ajuste de código ===================== */

  @PrePersist
  private void asignarCodigoAlCrear() {
    if (codigo != null && !codigo.isBlank()) return;
    if (rubro == null) {
      throw new ValidationException("Debe seleccionar un Rubro antes de generar el código.");
    }
    this.codigo = generarSiguienteCodigoPorRubro(prefijoActual());
  }

  @PreUpdate
  private void ajustarCodigoSiCambiaPrefijo() {
    if (rubro == null) return;
    String prefijo = prefijoActual();
    if (codigo == null || codigo.isBlank() || !codigo.startsWith(prefijo)) {
      this.codigo = generarSiguienteCodigoPorRubro(prefijo);
    }
  }

  private String prefijoActual() {
    return enGastos ? "CG" : "C";
  }

  /** Busca el mayor código para el rubro con el prefijo dado y devuelve el siguiente (..01..99). */
  private String generarSiguienteCodigoPorRubro(String prefijo) {
    String like = prefijo + "__"; // dos dígitos

    String jpql = "select max(c.codigo) from " + getClass().getSimpleName()
                + " c where c.rubro = :rubro and c.codigo like :like";
    String maxCodigo = (String) XPersistence.getManager()
        .createQuery(jpql)
        .setParameter("rubro", rubro)
        .setParameter("like", like)
        .getSingleResult();

    int siguiente = (maxCodigo == null) ? 1 : Integer.parseInt(maxCodigo.substring(prefijo.length())) + 1;
    if (siguiente > 99) {
      String rubroDesc = (rubro.getCodigo() != null ? rubro.getCodigo() : "") + " " +
                         (rubro.getNombre() != null ? rubro.getNombre() : "");
      throw new ValidationException("Se alcanzó el máximo (" + prefijo + "99) para el rubro " + rubroDesc + ".");
    }
    return String.format(prefijo + "%02d", siguiente);
  }
}
