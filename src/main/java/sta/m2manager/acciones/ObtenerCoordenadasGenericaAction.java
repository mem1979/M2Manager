package sta.m2manager.acciones;
import java.lang.reflect.*;

import org.openxava.actions.*;

import sta.m2manager.embebidas.*;
import sta.m2manager.servicios.*;
import sta.m2manager.servicios.AsignarCoordenadasService.*;

public class ObtenerCoordenadasGenericaAction  extends ViewBaseAction {

	private final String apiKey = ConfiguracionesPreferencias.getInstance()
		.getProperties().getProperty("OPENCAGE_API_KEY");

	@Override
	public void execute() throws Exception {
		Object entidad = getView().getEntity();

		if (entidad == null) {
			addError("No se pudo acceder a la entidad actual.");
			return;
		}

		// Buscar un mÃ©todo llamado "getDireccion"
		Method metodoGetDireccion;
		try {
			metodoGetDireccion = entidad.getClass().getMethod("getDireccion");
		} catch (NoSuchMethodException e) {
			addError("La entidad no tiene un metodo getDireccion(). No se puede obtener dirección.");
			return;
		}

		// Invocar getDireccion()
		Object direccionObj = metodoGetDireccion.invoke(entidad);
		if (!(direccionObj instanceof Direccion)) {
			addError("El metodo getDireccion() no devuelve un objeto de tipo Dirección.");
			return;
		}

		Direccion direccion = (Direccion) direccionObj;

		String calle = direccion.getCalle();
		String numero = direccion.getNumero();
		String localidad = direccion.getLocalidad() != null ? direccion.getLocalidad().getNombre() : "";
		String provincia = direccion.getProvincia() != null ? direccion.getProvincia().getNombre() : "";
		String codigoPostal = direccion.getCodigoPostal() != null ? direccion.getCodigoPostal() : "";

		String direccionCompleta = String.format("%s %s, %s, %s, %s",
				calle != null ? calle : "",
				numero != null ? numero : "",
				localidad,
				provincia,
				codigoPostal);

		try {
			GeoData geoData = AsignarCoordenadasService.obtenerGeoData(direccionCompleta, apiKey);

			if (geoData == null || geoData.getCoordenadas() == null) {
				addWarning("No se encontraron coordenadas para la dirección.");
				return;
			}

			// Intentar llamar al mÃ©todo setUbicacion(String)
			try {
				Method setUbicacion = direccion.getClass().getMethod("setUbicacion", String.class);
				setUbicacion.invoke(direccion, geoData.getCoordenadas());

				getView().setValueNotifying("direccion.ubicacion", geoData.getCoordenadas());

				addMessage("Coordenadas asignadas: " + geoData.getCoordenadas());
				
			} catch (NoSuchMethodException e) {
				addError("No se encontró un metodo setUbicacion(String) en la clase Direccion.");
			}

		} catch (Exception e) {
			e.printStackTrace();
			addError("Error al obtener las coordenadas.");
		}
	}
}

