package com.Egresados.backend_p.e.Utils.Trazas;

import com.Egresados.backend_p.e.Utils.Trazas.Entity.TrazaSesion;
import org.springframework.data.jpa.domain.Specification;
import java.util.Date;

public class TrazaSpecifications {

    public static Specification<TrazaSesion> hasUsuario(String usuario) {
        return (root, query, cb) ->
                usuario != null ? cb.equal(root.get("usuario"), usuario) : null;
    }

    public static Specification<TrazaSesion> fechaDesde(Date desde) {
        return (root, query, cb) ->
                desde != null ? cb.greaterThanOrEqualTo(root.get("fechaHora"), desde) : null;
    }

    public static Specification<TrazaSesion> fechaHasta(Date hasta) {
        if (hasta == null) return null;
        Date hastaAjustado = new Date(hasta.getTime() + 24 * 60 * 60 * 1000 - 1);
        return (root, query, cb) -> cb.lessThan(root.get("fechaHora"), hastaAjustado);
    }
}
