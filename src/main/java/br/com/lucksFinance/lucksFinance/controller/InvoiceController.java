package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoicePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.messageDTO.MessageResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
import br.com.lucksFinance.lucksFinance.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.function.EntityResponse;

import java.util.List;

@RestController
@RequestMapping("/fatura")
public class InvoiceController {

    private final InvoiceService invoiceService;

    protected InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public ResponseEntity<List<InvoiceResponseDTO>> getAllInvoce(@AuthenticationPrincipal UserDetailsImp user){
        return ResponseEntity.ok(invoiceService.getAllInvoice(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> getInvoiceById(@PathVariable Integer id,
                                                             @AuthenticationPrincipal UserDetailsImp user){
        return ResponseEntity.ok(invoiceService.getInvoiceById(id, user.getId()));
    }

    @PostMapping
    public ResponseEntity<InvoiceResponseDTO> newInovice(@RequestBody @Valid InvoiceRequestDTO dto, @AuthenticationPrincipal UserDetailsImp user){
        InvoiceResponseDTO newInvoice = invoiceService.newInvoice(dto, user.getId());
        return ResponseEntity.ok(newInvoice);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> updateInvoice(@RequestBody @Valid InvoiceRequestDTO dto,
                                                            @PathVariable Integer id,
                                                            @AuthenticationPrincipal UserDetailsImp user ){
        InvoiceResponseDTO updateInvoice = invoiceService.updateInvoice(id, dto, user.getId())        ;

        return  ResponseEntity.ok(updateInvoice);
    }


    @PatchMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> patchInvoice(@RequestBody @Valid InvoicePatchDTO dto,
                                                            @PathVariable Integer id,
                                                            @AuthenticationPrincipal UserDetailsImp user ){

        InvoiceResponseDTO updateInvoice = invoiceService.patchInvoice(id, dto, user.getId());
        return  ResponseEntity.ok(updateInvoice);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponseDTO> deleteInvoice(@PathVariable Integer id,
                                                            @AuthenticationPrincipal UserDetailsImp user){
        invoiceService.deleteInvoice(id, user.getId());
        return ResponseEntity.status(HttpStatus.OK).body(new MessageResponseDTO("Fatura deletada com êxito"));
    }
}
