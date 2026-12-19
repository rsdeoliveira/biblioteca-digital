package br.com.bibliotecadigital.services;

import br.com.bibliotecadigital.entities.Livro;
import br.com.bibliotecadigital.repositories.LivroRepository;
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
class LivroServiceTests {

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private LivroService livroService;

    @Test
    void listarTodosRetornaLivrosDoRepositorio() {
        List<Livro> livros = List.of(
                new Livro("1", "Dom Casmurro", "Machado de Assis", 1899, "978-1"),
                new Livro("2", "1984", "George Orwell", 1949, "978-2")
        );
        when(livroRepository.findAll()).thenReturn(livros);

        List<Livro> resultado = livroService.listarTodos();

        assertSame(livros, resultado);
        verify(livroRepository).findAll();
    }

    @Test
    void listarTodosRetornaListaVaziaQuandoRepositorioNaoTemLivros() {
        when(livroRepository.findAll()).thenReturn(List.of());

        List<Livro> resultado = livroService.listarTodos();

        assertEquals(List.of(), resultado);
        verify(livroRepository).findAll();
    }

    @Test
    void buscarPorIdRetornaLivroExistente() {
        Livro livro = new Livro("livro-1", "Dom Casmurro", "Machado de Assis", 1899, "978-1");
        when(livroRepository.findById("livro-1")).thenReturn(Optional.of(livro));

        Livro resultado = livroService.buscarPorId("livro-1");

        assertSame(livro, resultado);
        verify(livroRepository).findById("livro-1");
    }

    @Test
    void buscarPorIdLanca404QuandoLivroNaoExiste() {
        when(livroRepository.findById("ausente")).thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> livroService.buscarPorId("ausente")
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), excecao.getStatusCode().value());
    }

    @Test
    void salvarLimpaIdAntesDePersistirEDevolveLivroSalvo() {
        Livro livro = new Livro("id-recebido", "Dom Casmurro", "Machado de Assis", 1899, "978-1");
        assertNotNull(livro.getId());
        doAnswer(invocation -> {
            Livro livroRecebido = invocation.getArgument(0);
            assertSame(livro, livroRecebido);
            assertNull(livroRecebido.getId());
            return livroRecebido;
        }).when(livroRepository).save(any(Livro.class));

        Livro resultado = livroService.salvar(livro);

        assertSame(livro, resultado);
        assertNull(livro.getId());
        assertEquals("Dom Casmurro", resultado.getTitulo());
        assertEquals("Machado de Assis", resultado.getAutor());
        verify(livroRepository).save(livro);
    }

    @Test
    void atualizarSalvaLivroExistente() {
        Livro livro = new Livro("livro-1", "Dom Casmurro - edição nova", "Machado de Assis", 1899, "978-1");
        when(livroRepository.existsById("livro-1")).thenReturn(true);
        when(livroRepository.save(livro)).thenReturn(livro);

        Livro resultado = livroService.atualizar(livro);

        assertSame(livro, resultado);
        verify(livroRepository).existsById("livro-1");
        verify(livroRepository).save(livro);
    }

    @Test
    void atualizarLanca404ENaoSalvaQuandoLivroNaoExiste() {
        Livro livro = new Livro("ausente", "Livro inexistente", "Autor", 2000, "978-0");
        when(livroRepository.existsById("ausente")).thenReturn(false);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> livroService.atualizar(livro)
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), excecao.getStatusCode().value());
        verify(livroRepository).existsById("ausente");
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deletarRemoveLivroExistente() {
        when(livroRepository.existsById("livro-1")).thenReturn(true);

        livroService.deletar("livro-1");

        verify(livroRepository).existsById("livro-1");
        verify(livroRepository).deleteById("livro-1");
    }

    @Test
    void deletarLanca404ENaoRemoveQuandoLivroNaoExiste() {
        when(livroRepository.existsById("ausente")).thenReturn(false);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> livroService.deletar("ausente")
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), excecao.getStatusCode().value());
        verify(livroRepository).existsById("ausente");
        verify(livroRepository, never()).deleteById("ausente");
    }
}
