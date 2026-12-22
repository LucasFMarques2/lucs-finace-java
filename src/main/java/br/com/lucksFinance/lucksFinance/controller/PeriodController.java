package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodResponseDTO;
import br.com.lucksFinance.lucksFinance.service.PeriodService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/periodos")
public class PeriodController {

    private final PeriodService periodService;

    public PeriodController(PeriodService periodService) {
        this.periodService = periodService;
    }

    @PostMapping
    public ResponseEntity<PeriodResponseDTO> newPeriod(@RequestBody @Valid PeriodRequestDTO data,
                                                       @AuthenticationPrincipal UserDetailsImp user) {
        PeriodResponseDTO created = periodService.newPeriod(data, user.getId());
        return ResponseEntity.created(URI.create("/periodos/" + created.id())).body(created);
    }

    @GetMapping
    public ResponseEntity<List<PeriodResponseDTO>> getPeriodsOfMonth(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes,
            @AuthenticationPrincipal UserDetailsImp user) {

        return ResponseEntity.ok(periodService.getPeriodsOfMonth(ano, mes, user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeriodResponseDTO> getPeriodById(@PathVariable Integer id,
                                                           @AuthenticationPrincipal UserDetailsImp user) {
        return ResponseEntity.ok(periodService.getPeriodById(id, user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PeriodResponseDTO> putPeriod(@PathVariable Integer id,
                                                       @RequestBody @Valid PeriodRequestDTO data,
                                                       @AuthenticationPrincipal UserDetailsImp user) {
        return ResponseEntity.ok(periodService.putPeriod(id, data, user.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePeriod(@PathVariable Integer id,
                                             @RequestParam(required = false) Integer ano,
                                             @RequestParam(required = false) Integer mes,
                                             @AuthenticationPrincipal UserDetailsImp user) {
        periodService.deletePeriod(id, ano, mes, user.getId());
        return ResponseEntity.noContent().build();
    }
}
