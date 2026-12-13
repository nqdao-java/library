package libraryManager.service;

import libraryManager.entity.Book;
import libraryManager.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị (Unit Test) cho {@link BookService}.
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void searchWithCategory_normalizesBlankQueryToNull() {
        when(bookRepository.searchBooks(null, 3L)).thenReturn(List.of());

        List<Book> result = bookService.search("   ", 3L);

        assertEquals(0, result.size());
        verify(bookRepository).searchBooks(null, 3L);
    }

    @Test
    void searchWithKeyword_trimsKeyword() {
        Book book = new Book();
        book.setTitle("Effective Java");
        when(bookRepository.searchBooks("Java", null)).thenReturn(List.of(book));

        List<Book> result = bookService.search("  Java  ", null);

        assertEquals(1, result.size());
        verify(bookRepository).searchBooks("Java", null);
    }
}
