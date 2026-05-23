package com.simulador.service;

import com.simulador.domain.Simulacao;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.repository.SimulacaoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulacaoServiceTest {

    private static final Clock CLOCK_FIXO = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void shouldCalculateForThreeMonthsWithHalfEven() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 3));

        assertEquals(new BigDecimal("1045.67"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("45.67"), result.getValorTotalJuros());
    }

    @Test
    void shouldCalculateForOneMonth() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 1));

        assertEquals(new BigDecimal("1015.00"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("15.00"), result.getValorTotalJuros());
    }

    @Test
    void shouldCalculateWithZeroRateWithoutGrowth() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("500.00", "0", 6));

        assertEquals(new BigDecimal("500.00"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("0.00"), result.getValorTotalJuros());
    }

    @Test
    void shouldCalculateMonthInterestWithHalfEven() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 3));

        assertEquals(new BigDecimal("15.00"), result.getMemoriaCalculo().get(0).getValorJuros());
        assertEquals(new BigDecimal("15.22"), result.getMemoriaCalculo().get(1).getValorJuros());
        assertEquals(new BigDecimal("1030.22"), result.getMemoriaCalculo().get(1).getSaldoFinal());
    }

    @Test
    void shouldCalculateForTwelveMonths() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 12));

        assertEquals(new BigDecimal("1195.62"), result.getValorTotalFinal());
        assertEquals(new BigDecimal("195.62"), result.getValorTotalJuros());
    }

    @Test
    void shouldGenerateMonthSequenceInMemory() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("1000.00", "1.5", 3));

        assertEquals(3, result.getMemoriaCalculo().size());
        assertEquals(1, result.getMemoriaCalculo().get(0).getMes());
        assertEquals(2, result.getMemoriaCalculo().get(1).getMes());
        assertEquals(3, result.getMemoriaCalculo().get(2).getMes());
    }

    @Test
    void shouldFindExistingSimulationById() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao created = service.criarSimulacao(request("1000.00", "1.5", 2));

        Optional<Simulacao> loaded = service.findById(created.getId());

        assertTrue(loaded.isPresent());
        assertEquals(created.getId(), loaded.get().getId());
        assertEquals(new BigDecimal("1030.22"), loaded.get().getValorTotalFinal());
    }

    @Test
    void shouldReturnEmptyWhenSimulationDoesNotExist() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        assertFalse(service.findById(99999L).isPresent());
    }

    @Test
    void shouldCalculateTotalInterestUsingNormalizedPrincipal() {
        FakeRepository repository = new FakeRepository();
        SimulacaoService service = new SimulacaoService(repository, CLOCK_FIXO);

        Simulacao result = service.criarSimulacao(request("1000.005", "1.5", 1));

        assertEquals(new BigDecimal("1000.00"), result.getValorInicial());
        assertEquals(new BigDecimal("15.00"), result.getValorTotalJuros());
        assertEquals(CLOCK_FIXO.instant(), result.getCriadoEm());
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

