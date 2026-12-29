package dev.erickmurakami.openfinance.common.exception;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof ConstraintViolationException) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError(400, "Bad Request", "Request validation failed"))
                    .build();
        }
        if (exception instanceof WebApplicationException webException) {
            int status = webException.getResponse().getStatus();

            String message = status >= 500 ? "An unexpected error occurred" : webException.getMessage();

            return Response.status(status)
                    .entity(new ApiError(
                            status,
                            Response.Status.fromStatusCode(status).getReasonPhrase(),
                            message))
                    .build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ApiError(
                        500,
                        "Internal server error",
                        "An unexpected error occurred"))
                .build();
    }
}
