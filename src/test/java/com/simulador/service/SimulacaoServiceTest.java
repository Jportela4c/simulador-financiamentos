package com.simulador.service;

import com.simulador.domain.Simulacao;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.repository.SimulacaoRepository;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimulacaoServiceTest {

    @Test
    void shouldCalculateForThreeMonthsWithHalfEven() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 3));

        assertEquals(new BigDecimal("1045.67"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("45.67"), result.getValorTotalJuros());
    }

    @Test
    void shouldCalculateForOneMonth() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 1));

        assertEquals(new BigDecimal("1015.00"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("15.00"), result.getValorTotalJuros());
    }

    @Test
    void shouldCalculateWithZeroRateWithoutGrowth() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao result = service.criarSimulacao(request("500.00", "0", 6));

        assertEquals(new BigDecimal("500.00"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("0.00"), result.getValorTotalJuros());
    }

    @Test
    void shouldUseHalfEvenInsteadOfHalfUp() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 3));

        BigDecimal taxa = new BigDecimal("0.015");
        BigDecimal month1Final = new BigDecimal("1000.00")
                .add(new BigDecimal("1000.00").multiply(taxa).setScale(2, RoundingMode.HALF_UP));
        BigDecimal halfUpMonth2Interest = month1Final.multiply(taxa).setScale(2, RoundingMode.HALF_UP);
        BigDecimal month2Final = month1Final.add(halfUpMonth2Interest);
        BigDecimal halfUpMonth3Interest = month2Final.multiply(taxa).setScale(2, RoundingMode.HALF_UP);
        BigDecimal hypotheticalHalfUpTotal = month2Final.add(halfUpMonth3Interest);

        assertEquals(new BigDecimal("15.23"), halfUpMonth2Interest);
        assertEquals(new BigDecimal("1045.67"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("1045.68"), hypotheticalHalfUpTotal);
    }

    @Test
    void shouldCalculateForTwelveMonths() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 12));

        assertEquals(new BigDecimal("1195.62"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("195.62"), result.getValorTotalJuros());
    }

    @Test
    void shouldGenerateMonthSequenceInMemory() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 3));

        assertEquals(3, result.getMemoriaCalculo().size());
        assertEquals(1, result.getMemoriaCalculo().get(0).getMes());
        assertEquals(2, result.getMemoriaCalculo().get(1).getMes());
        assertEquals(3, result.getMemoriaCalculo().get(2).getMes());
    }

    @Test
    void shouldFindExistingSimulationById() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        Simulacao created = service.criarSimulacao(request("1000.00", "1.5", 2));

        Simulacao loaded = service.buscarPorIdOuFalhar(created.getId());

        assertEquals(created.getId(), loaded.getId());
        assertEquals(new BigDecimal("1030.22"), loaded.getValorTotalFinal());
    }

    @Test
    void shouldThrowWhenSimulationDoesNotExist() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository);

        assertThrows(NotFoundException.class, () -> service.buscarPorIdOuFalhar(99999L));
    }

    private static SimulacaoRequestDTO request(String valorInicial, String taxa, int prazo) {
        SimulacaoRequestDTO dto = new SimulacaoRequestDTO();
        dto.setValorInicial(new BigDecimal(valorInicial));
        dto.setTaxaJurosMensal(new BigDecimal(taxa));
        dto.setPrazoMeses(prazo);
        return dto;
    }

    private static class FakeRepository extends SimulacaoRepository {
        private final Map<Long, Simulacao> banco = new HashMap<>();
        private long sequence = 0L;

        @Override
        public void persistAndFlush(Simulacao entity) {
            if (entity.getId() == null) {
                sequence++;
                entity.setId(sequence);
            }
            banco.put(entity.getId(), entity);
        }

        @Override
        public Optional<Simulacao> findByIdOptional(Long id) {
            return Optional.ofNullable(banco.get(id));
        }
    }
}

