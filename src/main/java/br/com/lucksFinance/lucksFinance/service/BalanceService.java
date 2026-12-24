package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.mappers.BalanceMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalancePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.repo.BalanceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BalanceService {

    /** Uma conta só não pode encher o banco gratuito. */
    private static final int MAX_BALANCES = 3000;

    private final BalanceRepository balanceRepository;
    private final BalanceMapper balanceMapper;
    private final UserReposytory userReposytory;

    public BalanceService(BalanceRepository balanceRepository, BalanceMapper balanceMapper, UserReposytory userReposytory) {
        this.balanceRepository = balanceRepository;
        this.balanceMapper = balanceMapper;
        this.userReposytory = userReposytory;
    }

    public List<BalanceResponseDTO> getAllBalance(Integer userId){
        return balanceMapper.toResponseList(balanceRepository.findByUserId(userId));
    }

    public BalanceResponseDTO getBalanceById(Integer id, Integer userId){
        return balanceRepository.findByIdAndUserId(id, userId)
                .map(balanceMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Pagamento não encontrado"));
    }

    public BalanceResponseDTO postBalance(BalanceRequestDTO data, Integer userId){
        if (balanceRepository.countByUserId(userId) >= MAX_BALANCES) {
            throw new BusinessException("Você atingiu o limite de " + MAX_BALANCES + " pagamentos");
        }
        BalanceEntity balanceEntity = balanceMapper.toEntity(data);

        balanceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(()-> new EntityNotFoundException("Usuário não encontrado")));

        return balanceMapper.toResponse(balanceRepository.save(balanceEntity));
    }


    @Transactional
    public BalanceResponseDTO putBalance(Integer id, BalanceRequestDTO data, Integer userId){
        BalanceEntity balanceEntity = balanceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Saldo não encontrado"));

        balanceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado")));

        balanceMapper.updateBalance(data, balanceEntity);

        return balanceMapper.toResponse(balanceEntity);

    }

    @Transactional
    public BalanceResponseDTO patchBalance(Integer id, BalancePatchDTO data, Integer userId){
        BalanceEntity balanceEntity = balanceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Saldo não encontrado"));

        balanceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado")));

        balanceMapper.patchBalance(data, balanceEntity);

        return balanceMapper.toResponse(balanceEntity);

    }

    @Transactional
    public void deleteBalance(Integer id, Integer userId){
        BalanceEntity balanceEntity = balanceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->  new EntityNotFoundException("Saldo não encontrado"));

        balanceRepository.delete(balanceEntity);
    }


}
