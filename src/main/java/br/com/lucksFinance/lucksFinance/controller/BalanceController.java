package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalancePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.messageDTO.MessageResponseDTO;
import br.com.lucksFinance.lucksFinance.service.BalanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pagamento")
public class BalanceController {

    private final BalanceService balanceService;

    protected BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping
    public ResponseEntity<List<BalanceResponseDTO>> getAllBalance(@AuthenticationPrincipal UserDetailsImp user){
        return ResponseEntity.ok(balanceService.getAllBalance(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BalanceResponseDTO> getBalanceById(@PathVariable Integer id,
                                                             @AuthenticationPrincipal UserDetailsImp user){
        return ResponseEntity.ok(balanceService.getBalanceById(id, user.getId()));
    }

    @PostMapping
    public ResponseEntity<BalanceResponseDTO> postBalance(@RequestBody @Valid  BalanceRequestDTO data,
                                                         @AuthenticationPrincipal UserDetailsImp user){
        BalanceResponseDTO newBalance = balanceService.postBalance(data, user.getId());

        return ResponseEntity.ok(newBalance);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BalanceResponseDTO> putBalance(@PathVariable Integer id,
                                                         @RequestBody @Valid BalanceRequestDTO data,
                                                         @AuthenticationPrincipal UserDetailsImp user){

        BalanceResponseDTO updateBalance = balanceService.putBalance(id, data, user.getId());

        return ResponseEntity.ok(updateBalance);

    }

    @PatchMapping("/{id}")
    public ResponseEntity<BalanceResponseDTO> patchBalance(@PathVariable Integer id,
                                                           @RequestBody @Valid BalancePatchDTO data,
                                                           @AuthenticationPrincipal UserDetailsImp user){

        BalanceResponseDTO updateBalance = balanceService.patchBalance(id, data, user.getId());

        return ResponseEntity.ok(updateBalance);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponseDTO> deleteBalance(@PathVariable Integer id,
                                                            @AuthenticationPrincipal UserDetailsImp user){
        balanceService.deleteBalance(id, user.getId());
        return ResponseEntity.ok(new MessageResponseDTO("Saldo deletado com êxito"));
    }
}
