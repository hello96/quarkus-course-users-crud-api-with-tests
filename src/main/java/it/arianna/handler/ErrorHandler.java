package it.arianna.handler;

import java.util.Map;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ErrorHandler implements ExceptionMapper<Throwable> {
    public Response toResponse(Throwable exception) {
        int status = (exception instanceof WebApplicationException webApplicationException)
                ? webApplicationException.getResponse().getStatus()
                : 500;

        var body = Map.of(
                "error", exception.getClass().getSimpleName(),
                "message", exception.getMessage(),
                "status", status);

        return Response.status(status).entity(body).type(MediaType.APPLICATION_JSON).build();
    }
}
