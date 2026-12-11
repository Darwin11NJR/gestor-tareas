package com.example.tareas;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class NotificadorService {

    @Value("${worker.url:}")
    private String workerUrl;
    @Value("${worker.token:}")
    private String workerToken;
    @Value("${notify.to:}")
    private String to;

    // Llama al Worker de Cloudflare, que envia el correo. Si falla, no rompe la app.
    public void notificar(Tarea tarea) {
        if (workerUrl.isBlank() || to.isBlank()) {
            return;
        }
        try {
            RestClient.create().post()
                .uri(workerUrl)
                .header("x-token", workerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "to", to,
                    "subject", "Nueva tarea creada",
                    "text", "Se creo la tarea: " + tarea.getTitulo()))
                .retrieve()
                .toBodilessEntity();
        } catch (Exception e) {
            System.out.println("No se pudo enviar la notificacion: " + e.getMessage());
        }
    }
}
