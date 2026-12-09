package br.com.duxusdesafio.service;

import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.repository.IntegranteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntegranteCadastroServiceTest {
    @Mock
    private IntegranteRepository repository;

    @InjectMocks
    private IntegranteCadastroService service;

    @Test
    void cadastraNormalizaEDevolveIdGerado() {
        when(repository.save(any(IntegranteEntity.class))).thenAnswer(invocacao -> {
            IntegranteEntity entidade = invocacao.getArgument(0);
            ReflectionTestUtils.setField(entidade, "id", 42L);
            return entidade;
        });

        var integrante = service.cadastrar(" Ana ", " Ataque ");

        assertEquals(42L, integrante.getId());
        assertEquals("Ana", integrante.getNome());
        assertEquals("Ataque", integrante.getFuncao());
        verify(repository).save(any(IntegranteEntity.class));
    }

    @Test
    void rejeitaDadosInvalidosAntesDeAcessarRepositorio() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(" ", "Ataque"));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Ana", null));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("a".repeat(121), "Ataque"));
        verifyNoInteractions(repository);
    }

    @Test
    void listaHomonimosComIdentidadePreservada() {
        when(repository.findAllByOrderByNomeAscIdAsc()).thenReturn(List.of(
                integrante(1L, "Ana", "Ataque"), integrante(2L, "Ana", "Defesa")));

        var integrantes = service.listar();

        assertEquals(List.of(1L, 2L), integrantes.stream().map(i -> i.getId()).toList());
        assertEquals(List.of("Ataque", "Defesa"), integrantes.stream().map(i -> i.getFuncao()).toList());
        assertThrows(UnsupportedOperationException.class, integrantes::clear);
    }

    @Test
    void buscaPorIdentidadeEConverteParaDominio() {
        when(repository.findById(42L)).thenReturn(Optional.of(integrante(42L, "Ana", "Ataque")));

        var resultado = service.buscar(42L).orElseThrow();

        assertEquals(42L, resultado.getId());
        assertEquals("Ana", resultado.getNome());
        assertEquals("Ataque", resultado.getFuncao());
        verify(repository).findById(42L);
    }

    @Test
    void retornaOptionalVazioQuandoIntegranteNaoExiste() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertTrue(service.buscar(42L).isEmpty());
        verify(repository).findById(42L);
    }

    private static IntegranteEntity integrante(long id, String nome, String funcao) {
        var integrante = new IntegranteEntity(nome, funcao);
        ReflectionTestUtils.setField(integrante, "id", id);
        return integrante;
    }
}
