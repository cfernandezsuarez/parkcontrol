package es.safareyes.parkcontrol.client.mock;

import es.safareyes.parkcontrol.client.ClienteIntegracionConfig;
import es.safareyes.parkcontrol.dtos.integracion.CanjeParkingRequest;
import es.safareyes.parkcontrol.dtos.integracion.CanjeParkingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "cinetown",
        url = "${safareyes.cinetown.url}",
        configuration = ClienteIntegracionConfig.class)
public interface CineTownClient {

    @PostMapping("/api/v1/integracion/compras/{codigo}/canje-parking")
    CanjeParkingResponse canjear(@PathVariable("codigo") String codigo,
                                 @RequestBody CanjeParkingRequest peticion);
}