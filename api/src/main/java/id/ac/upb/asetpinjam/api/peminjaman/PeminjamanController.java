package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint REST untuk peminjaman.
 * POST  /api/peminjaman            -> 201 + PeminjamanResponse
 * GET   /api/peminjaman/{id}       -> 200 + PeminjamanResponse
 * PATCH /api/peminjaman/{id}/status -> 200 + PeminjamanResponse
 */
@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest permintaan) {
        PeminjamanResponse respons = service.ajukan(permintaan);
        return ResponseEntity.status(HttpStatus.CREATED).body(respons);
    }

    @GetMapping("/{id}")
    public PeminjamanResponse cari(@PathVariable String id) {
        return service.cari(id);
    }

    @PatchMapping("/{id}/status")
    public PeminjamanResponse ubahStatus(@PathVariable String id,
                                         @RequestBody Map<String, String> body) {
        String statusBaru = body.get("status");
        return service.ubahStatus(id, statusBaru);
    }
}
