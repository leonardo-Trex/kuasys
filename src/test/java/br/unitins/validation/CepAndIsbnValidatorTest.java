package br.unitins.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CepAndIsbnValidatorTest {

    private final CepValidator cepValidator = new CepValidator();
    private final IsbnValidator isbnValidator = new IsbnValidator();

    @Test
    void cepValidatorDeveAceitarFormatosValidosEBlank() {
        assertTrue(cepValidator.isValid(null, null));
        assertTrue(cepValidator.isValid("", null));
        assertTrue(cepValidator.isValid("77000-000", null));
        assertTrue(cepValidator.isValid("77000000", null));
    }

    @Test
    void cepValidatorDeveRejeitarFormatosInvalidos() {
        assertFalse(cepValidator.isValid("7700-000", null));
        assertFalse(cepValidator.isValid("77000-0000", null));
        assertFalse(cepValidator.isValid("ABCDE-FGH", null));
    }

    @Test
    void isbnValidatorDeveAceitarIsbn10EIsbn13Validos() {
        assertTrue(isbnValidator.isValid(null, null));
        assertTrue(isbnValidator.isValid("", null));
        assertTrue(isbnValidator.isValid("978-0-306-40615-7", null));
        assertTrue(isbnValidator.isValid("9780306406157", null));
        assertTrue(isbnValidator.isValid("0-8044-2957-X", null));
        assertTrue(isbnValidator.isValid("080442957x", null));
    }

    @Test
    void isbnValidatorDeveRejeitarIsbnInvalido() {
        assertFalse(isbnValidator.isValid("978-0-306-40615-8", null));
        assertFalse(isbnValidator.isValid("0-8044-2957-0", null));
        assertFalse(isbnValidator.isValid("32412", null));
        assertFalse(isbnValidator.isValid("978-0-306-40615-A", null));
    }
}
