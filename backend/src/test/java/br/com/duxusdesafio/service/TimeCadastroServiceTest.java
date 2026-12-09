package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.entity.TimeEntity;
import br.com.duxusdesafio.persistence.repository.IntegranteRepository;
import br.com.duxusdesafio.persistence.repository.TimeRepository;
import br.com.duxusdesafio.service.exception.EscalacaoConflitoException;
import br.com.duxusdesafio.service.exception.IntegrantesNaoEncontradosException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeCadastroServiceTest {
    private static final LocalDate DATA = LocalDate.of(2026, 3, 1);

    @Mock
    private TimeRepository timeRepository;

    @Mock
    private IntegranteRepository integranteRepository;

    @InjectMocks
    private TimeCadastroService service;

    @Test
    void montaEscalacaoUsandoBuscaEmLoteEOrdemDaSelecao() {
        var ana = integrante(1L, "Ana", "Ataque");
        var bia = integrante(2L, "Bia", "Suporte");
        // O repositório devolve os IDs em uma ordem diferente da seleção.
        when(integranteRepository.findAllById(List.of(2L, 1L))).thenReturn(List.of(ana, bia));
        when(timeRepository.saveAndFlush(any(TimeEntity.class))).thenAnswer(invocacao -> {
            TimeEntity time = invocacao.getArgument(0);
            ReflectionTestUtils.setField(time, "id", 10L);
            return time;
        });

        var resultado = service.cadastrar(" Azul ", DATA, List.of(2L, 1L));

        assertEquals(10L, resultado.id());
        assertEquals("Azul", resultado.clube());
        assertEquals(DATA, resultado.data());
        assertEquals(List.of(2L, 1L), resultado.integrantes().stream().map(Integrante::getId).toList());
        assertEquals(List.of("Bia", "Ana"), resultado.integrantes().stream().map(Integrante::getNome).toList());
        assertThrows(UnsupportedOperationException.class, resultado.integrantes()::clear);
        verify(integranteRepository).findAllById(List.of(2L, 1L));
        verify(timeRepository).saveAndFlush(any(TimeEntity.class));
    }

    @Test
    void rejeitaDataAusente() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Azul", null, List.of(1L)));
        verifyNoInteractions(timeRepository, integranteRepository);
    }

    @Test
    void rejeitaSelecaoAusenteOuVazia() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Azul", DATA, null));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Azul", DATA, List.of()));
        verifyNoInteractions(timeRepository, integranteRepository);
    }

    @Test
    void rejeitaIdsNulosOuNaoPositivos() {
        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar("Azul", DATA, Arrays.asList(1L, null)));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Azul", DATA, List.of(0L)));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Azul", DATA, List.of(-1L)));
        verifyNoInteractions(timeRepository, integranteRepository);
    }

    @Test
    void rejeitaIdsRepetidosAntesDaConsulta() {
        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar("Azul", DATA, List.of(1L, 1L)));
        verifyNoInteractions(timeRepository, integranteRepository);
    }

    @Test
    void informaTodosOsIdsNaoEncontradosSemPersistir() {
        when(integranteRepository.findAllById(List.of(3L, 1L, 2L)))
                .thenReturn(List.of(integrante(1L, "Ana", "Ataque")));

        var falha = assertThrows(IntegrantesNaoEncontradosException.class,
                () -> service.cadastrar("Azul", DATA, List.of(3L, 1L, 2L)));

        assertEquals(List.of(3L, 2L), falha.getIds());
        verifyNoInteractions(timeRepository);
    }

    @Test
    void rejeitaClubeInvalidoSemPersistir() {
        quandoIntegranteExiste();

        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(" ", DATA, List.of(1L)));
        verifyNoInteractions(timeRepository);
    }

    @Test
    void rejeitaDataJaOcupadaAntesDePersistir() {
        quandoIntegranteExiste();
        when(timeRepository.existsByData(DATA)).thenReturn(true);

        var falha = assertThrows(EscalacaoConflitoException.class,
                () -> service.cadastrar("Azul", DATA, List.of(1L)));

        assertEquals(DATA, falha.getData());
        verify(timeRepository, never()).saveAndFlush(any(TimeEntity.class));
    }

    @Test
    void traduzViolacaoDaUnicidadeDaDataMesmoAposConsultaPrevia() {
        quandoIntegranteExiste();
        var falhaBanco = violacao("UK_TIME_ESCALADO_DATA");
        when(timeRepository.saveAndFlush(any(TimeEntity.class))).thenThrow(falhaBanco);

        var falha = assertThrows(EscalacaoConflitoException.class,
                () -> service.cadastrar("Azul", DATA, List.of(1L)));

        assertEquals(DATA, falha.getData());
        assertSame(falhaBanco, falha.getCause());
    }

    @Test
    void naoMascaraOutrasViolacoesDeIntegridade() {
        quandoIntegranteExiste();
        var falhaBanco = violacao("fk_composicao_time_integrante");
        when(timeRepository.saveAndFlush(any(TimeEntity.class))).thenThrow(falhaBanco);

        assertSame(falhaBanco, assertThrows(DataIntegrityViolationException.class,
                () -> service.cadastrar("Azul", DATA, List.of(1L))));
    }

    @Test
    void listaEscalacoesComIdentificadorEComposicao() {
        var ana = integrante(1L, "Ana", "Ataque");
        var primeiro = new TimeEntity("Azul", DATA, List.of(ana));
        ReflectionTestUtils.setField(primeiro, "id", 10L);
        var segundo = new TimeEntity("Verde", DATA.plusWeeks(1), List.of(ana));
        ReflectionTestUtils.setField(segundo, "id", 11L);
        when(timeRepository.findAllByOrderByDataAsc()).thenReturn(List.of(primeiro, segundo));

        var resultados = service.listar();

        assertEquals(List.of(10L, 11L), resultados.stream().map(EscalacaoRegistrada::id).toList());
        assertEquals(List.of("Azul", "Verde"), resultados.stream().map(EscalacaoRegistrada::clube).toList());
        assertEquals(1L, resultados.getFirst().integrantes().getFirst().getId());
        assertThrows(UnsupportedOperationException.class, resultados::clear);
    }

    private void quandoIntegranteExiste() {
        when(integranteRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(integrante(1L, "Ana", "Ataque")));
    }

    private static IntegranteEntity integrante(long id, String nome, String funcao) {
        var integrante = new IntegranteEntity(nome, funcao);
        ReflectionTestUtils.setField(integrante, "id", id);
        return integrante;
    }

    private static DataIntegrityViolationException violacao(String nomeRestricao) {
        var causa = mock(ConstraintViolationException.class);
        when(causa.getConstraintName()).thenReturn(nomeRestricao);
        return new DataIntegrityViolationException("Falha de integridade", causa);
    }
}
