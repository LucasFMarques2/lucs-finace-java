package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.TestData;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodRequestDTO;
import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Usa o mapper gerado de verdade pelo MapStruct.
 * Se este teste quebrar depois de mudar um DTO, rode o Rebuild do projeto.
 */
class PeriodMapperTest {

    private final PeriodMapper mapper = Mappers.getMapper(PeriodMapper.class);

    @Test
    @DisplayName("year e month do DTO viram referenceYear e referenceMonth")
    void mapsYearAndMonth() {
        PeriodEntity entity = mapper.toEntity(new PeriodRequestDTO(2026, 12, 2, 13, null));

        assertThat(entity.getId()).isNull();
        assertThat(entity.getUser()).isNull();
        assertThat(entity.getReferenceYear()).isEqualTo(2026);
        assertThat(entity.getReferenceMonth()).isEqualTo(12);
        assertThat(entity.getStartDay()).isEqualTo(2);
        assertThat(entity.getEndDay()).isEqualTo(13);
    }

    @Test
    @DisplayName("update troca os dias, mas mantém id e usuário")
    void updateKeepsIdAndUser() {
        UserEntity user = TestData.user(1);
        PeriodEntity entity = TestData.period(5, 2026, 12, 2, 13);
        entity.setUser(user);

        mapper.updatePeriod(new PeriodRequestDTO(2026, 12, 14, 20, null), entity);

        assertThat(entity.getId()).isEqualTo(5);
        assertThat(entity.getUser()).isSameAs(user);
        assertThat(entity.getStartDay()).isEqualTo(14);
        assertThat(entity.getEndDay()).isEqualTo(20);
    }
}
