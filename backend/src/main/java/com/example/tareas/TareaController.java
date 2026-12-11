package com.example.tareas;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    private final TareaRepository repo;
    private final NotificadorService notificador;

    public TareaController(TareaRepository repo, NotificadorService notificador) {
        this.repo = repo;
        this.notificador = notificador;
    }

    // RF2
    @GetMapping
    public List<Tarea> listar() {
        return repo.findAll();
    }

    // RF1 + RF5
    @PostMapping
    public ResponseEntity<Tarea> crear(@RequestBody Tarea datos) {
        if (datos.getTitulo() == null || datos.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Tarea nueva = new Tarea();
        nueva.setTitulo(datos.getTitulo().trim());
        nueva.setEstado("PENDIENTE");
        Tarea guardada = repo.save(nueva);
        notificador.notificar(guardada);
        return ResponseEntity.ok(guardada);
    }

    // RF3
    @PutMapping("/{id}/hecha")
    public ResponseEntity<Tarea> marcarHecha(@PathVariable Long id) {
        return repo.findById(id).map(t -> {
            t.setEstado("HECHA");
            return ResponseEntity.ok(repo.save(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    // RF4
    @GetMapping("/resumen")
    public Map<String, Long> resumen() {
        Map<String, Long> r = new LinkedHashMap<>();
        r.put("PENDIENTE", repo.countByEstado("PENDIENTE"));
        r.put("HECHA", repo.countByEstado("HECHA"));
        return r;
    }
}
