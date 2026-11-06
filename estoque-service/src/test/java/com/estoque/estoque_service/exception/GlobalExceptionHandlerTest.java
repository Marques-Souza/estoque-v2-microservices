package com.estoque.estoque_service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void shouldReturnConflictWhenStockWasUpdatedConcurrently() {
        OptimisticLockingFailureException exception =
                new OptimisticLockingFailureException("Concurrent stock update");

        ProblemDetail problem = exceptionHandler.handlerOptimisticLockingFailure(exception);

        assertEquals(HttpStatus.CONFLICT.value(), problem.getStatus());
        assertEquals("Stock update conflict", problem.getTitle());
        assertEquals("Stock was updated by another request. Try again.", problem.getDetail());
    }
}
