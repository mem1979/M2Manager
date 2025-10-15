package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class OnChangeEnGastosCategoriaAction extends OnChangePropertyBaseAction {
  @Override
  public void execute() throws Exception {
   getView().setValue("codigo", null);
   getView().setValue("rubro.id", null);
   getView().setValue("nombre", null);
  }
}