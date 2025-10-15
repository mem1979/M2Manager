package sta.gestion.neucentral.auxiliares;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.jpa.*;
import org.openxava.model.*;
import org.openxava.validators.*;

import lombok.*;
import sta.gestion.neucentral.anotaciones.*;

@Entity
@Getter @Setter
@View(members=
  "codigo, enGastos;" +
  "nombre"
)
public class Rubros extends Identifiable {

  /**
   * Código visible:
   * - R01..R99   si enGastos = false
   * - RG01..RG99 si enGastos = true
   * Se genera automáticamente y se ajusta si cambia enGastos.
   */
  @SearchKey
  @ReadOnly
  @Column(length = 4, nullable = false, unique = true) // RG + 2 dígitos = 4
  private String codigo;

  @DefaultValueCalculator(FalseCalculator.class)
  @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
  private boolean enGastos;

  @Mayuscula
  @Required
  @Column(length = 60, nullable = false)
  private String nombre;

  /* ===================== Generación/Recalc del código ===================== */

  @PrePersist
  private void asignarCodigoAlCrear() {
    if (codigo != null && !codigo.isBlank()) return;
    this.codigo = generarSiguienteCodigo(prefijoActual());
  }

  @PreUpdate
  private void ajustarCodigoSiCambiaPrefijo() {
    String prefijo = prefijoActual();
    if (codigo == null || codigo.isBlank() || !codigo.startsWith(prefijo)) {
      // Si no hay código, o el prefijo ya no coincide con enGastos, recalculamos
      this.codigo = generarSiguienteCodigo(prefijo);
    }
  }

  private String prefijoActual() {
    return enGastos ? "RG" : "R";
  }

  /**
   * Busca el mayor código existente con ese prefijo y emite el siguiente (..01..99).
   */
  private String generarSiguienteCodigo(String prefijo) {
    // patrón: 'R__' o 'RG__' (dos dígitos)
    String like = prefijo + "__";

    String jpql = "select max(f.codigo) from " + getClass().getSimpleName()
                + " f where f.codigo like :like";
    String maxCodigo = (String) XPersistence.getManager()
        .createQuery(jpql)
        .setParameter("like", like)
        .getSingleResult();

    int siguiente = (maxCodigo == null) ? 1 : Integer.parseInt(maxCodigo.substring(prefijo.length())) + 1;
    if (siguiente > 99) {
      throw new ValidationException("Se alcanzó el máximo permitido (" + prefijo + "99).");
    }
    return String.format(prefijo + "%02d", siguiente);
  }
}

