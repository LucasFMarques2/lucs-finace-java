package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.monthlyReportDTO.MonthlyReportResponseDTO;
import br.com.lucksFinance.lucksFinance.service.MonthlyReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/registro-mensal")
public class MonthlyReportController {

    private final MonthlyReportService monthlyReportService;

    public MonthlyReportController(MonthlyReportService monthlyReportService) {
        this.monthlyReportService = monthlyReportService;
    }

    @GetMapping
    public ResponseEntity<MonthlyReportResponseDTO> getMonthlyReport(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes,
            @AuthenticationPrincipal UserDetailsImp user) {

        return ResponseEntity.ok(monthlyReportService.getMonthlyReport(ano, mes, user.getId()));
    }
}
