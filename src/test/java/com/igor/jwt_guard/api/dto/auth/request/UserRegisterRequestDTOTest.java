package com.igor.jwt_guard.api.dto.auth.request;

import com.igor.jwt_guard.api.dto.auth.request.UserRegisterRequestDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UserRegisterRequestDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @ParameterizedTest(name = "accepts email: [{0}]")
    @ValueSource(strings = {
            "igor@email.com",
            "igor.roberto@email.com",
            "igor+test@email.com",
            "igor_1%x-y@email.com",
            "igor@sub.domain.com.br",
            "IGOR@EMAIL.COM"
    })
    void shouldAcceptValidEmail(String email) {
        assertEquals(Set.of(), violationsOf("email", email));
    }

    @ParameterizedTest(name = "rejects email: [{0}]")
    @ValueSource(strings = {
            "igor",
            "igor@",
            "@email.com",
            "igor@email",          // missing TLD
            "igor@email.c",        // one-letter TLD
            "igor@email.123",      // numeric TLD
            "igor@@email.com",
            "igor @email.com",
            " igor@email.com",
            "joão@email.com",      // accented letter
            "o'brien@email.com",   // apostrophe
            ".igor@email.com",
            "igor.@email.com",
            "igor..r@email.com",
            "igor@email..com",
            "igor@-email.com"
    })
    void shouldRejectInvalidEmail(String email) {
        assertEquals(Set.of("Email"), violationsOf("email", email));
    }

    @ParameterizedTest(name = "accepts password: [{0}]")
    @ValueSource(strings = {
            "Password@123",
            "Aa1@aaaa"
    })
    void shouldAcceptValidPassword(String password) {
        assertEquals(Set.of(), violationsOf("password", password));
    }

    @ParameterizedTest(name = "accepts special character: {0}")
    @ValueSource(strings = {"@", "$", "!", "%", "*", "?", "&", ".", "#", "_", "-"})
    void shouldAcceptAllowedSpecialCharacter(String specialCharacter) {
        assertEquals(Set.of(), violationsOf("password", "Password123" + specialCharacter));
    }

    @ParameterizedTest(name = "rejects password: [{0}]")
    @ValueSource(strings = {
            "password@123",        // no uppercase
            "PASSWORD@123",        // no lowercase
            "Password@abc",        // no number
            "Password1234",        // no special character
            "Password+123",        // + does not count as special
            "Password@123+",       // + is not allowed
            "Password@ 123",       // space
            "Password@123ç"        // character outside the list
    })
    void shouldRejectInvalidPasswordPattern(String password) {
        assertEquals(Set.of("Pattern"), violationsOf("password", password));
    }

    // Returns the names of the violated annotations, e.g. ["Pattern"]
    private static Set<String> violationsOf(String field, String value) {
        return validator.validateValue(UserRegisterRequestDTO.class, field, value)
                .stream()
                .map(violation -> violation.getConstraintDescriptor()
                        .getAnnotation()
                        .annotationType()
                        .getSimpleName())
                .collect(Collectors.toSet());
    }
}
