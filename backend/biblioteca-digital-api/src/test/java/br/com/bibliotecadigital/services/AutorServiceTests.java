package br.com.bibliotecadigital.services;

import br.com.bibliotecadigital.entities.Autor;
import br.com.bibliotecadigital.repositories.AutorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutorServiceTests {

    @Mock
    private AutorRepository autorRepository;

    @InjectMocks
    private AutorService autorService;

    @Test
    void listarTodosRetornaAutoresDoRepositorio() {
        List<Autor> autores = List.of(
                new Autor("1", "Machado de Assis", "Brasileira", 1839),
                new Autor("2", "Clarice Lispector", "Ucraniana-brasileira", 1920)
        );
        when(autorRepository.findAll()).thenReturn(autores);

        List<Autor> resultado = autorService.listarTodos();

        assertSame(autores, resultado);
        verify(autorRepository).findAll();
    }

    @Test
    void listarTodosRetornaListaVaziaQuandoRepositorioNaoTemAutores() {
        when(autorRepository.findAll()).thenReturn(List.of());

        List<Autor> resultado = autorService.listarTodos();

        assertEquals(List.of(), resultado);
        verify(autorRepository).findAll();
    }

    @Test
    void buscarPorIdRetornaAutorExistente() {
        Autor autor = new Autor("autor-1", "Machado de Assis", "Brasileira", 1839);
        when(autorRepository.findById("autor-1")).thenReturn(Optional.of(autor));

        Autor resultado = autorService.buscarPorId("autor-1");

        assertSame(autor, resultado);
        verify(autorRepository).findById("autor-1");
    }

    @Test
    void buscarPorIdLanca404QuandoAutorNaoExiste() {
        when(autorRepository.findById("ausente")).thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> autorService.buscarPorId("ausente")
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), excecao.getStatusCode().value());
    }

    @Test
    void salvarLimpaIdAntesDePersistirEDevolveAutorSalvo() {
        Autor autor = new Autor("id-recebido", "Machado de Assis", "Brasileira", 1839);
        assertNotNull(autor.getId());
        doAnswer(invocation -> {
            Autor autorRecebido = invocation.getArgument(0);
            assertSame(autor, autorRecebido);
            assertNull(autorRecebido.getId());
            return autorRecebido;
        }).when(autorRepository).save(any(Autor.class));

        Autor resultado = autorService.salvar(autor);

        assertSame(autor, resultado);
        assertNull(autor.getId());
        assertEquals("Machado de Assis", resultado.getNome());
        assertEquals("Brasileira", resultado.getNacionalidade());
        assertEquals(1839, resultado.getAnoNascimento());
        verify(autorRepository).save(autor);
    }

    @Test
    void atualizarSalvaAutorExistente() {
        Autor autor = new Autor("autor-1", "Machado de Assis atualizado", "Brasileira", 1839);
        when(autorRepository.existsById("autor-1")).thenReturn(true);
        when(autorRepository.save(autor)).thenReturn(autor);

        Autor resultado = autorService.atualizar(autor);

        assertSame(autor, resultado);
        verify(autorRepository).existsById("autor-1");
        verify(autorRepository).save(autor);
    }

    @Test
    void atualizarLanca404ENaoSalvaQuandoAutorNaoExiste() {
        Autor autor = new Autor("ausente", "Autor inexistente", "Desconhecida", 1900);
        when(autorRepository.existsById("ausente")).thenReturn(false);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> autorService.atualizar(autor)
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), excecao.getStatusCode().value());
        verify(autorRepository).existsById("ausente");
        verify(autorRepository, never()).save(any(Autor.class));
    }

    @Test
    void deletarRemoveAutorExistente() {
        when(autorRepository.existsById("autor-1")).thenReturn(true);

        autorService.deletar("autor-1");

        verify(autorRepository).existsById("autor-1");
        verify(autorRepository).deleteById("autor-1");
    }

    @Test
    void deletarLanca404ENaoRemoveQuandoAutorNaoExiste() {
        when(autorRepository.existsById("ausente")).thenReturn(false);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> autorService.deletar("ausente")
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), excecao.getStatusCode().value());
        verify(autorRepository).existsById("ausente");
        verify(autorRepository, never()).deleteById("ausente");
    }
}
