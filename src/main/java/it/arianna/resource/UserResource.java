package it.arianna.resource;

import java.util.List;

import io.smallrye.mutiny.Uni;
import it.arianna.dto.UserCreateDTO;
import it.arianna.dto.UserDTO;
import it.arianna.dto.UserUpdateDTO;
import it.arianna.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

@Path("/user")
public class UserResource {
    @Inject
    UserService userService;

    @GET
    @Path("/{id}")
    public Uni<UserDTO> get(@PathParam("id") Long id) {
        return userService.get(id);
    }

    @GET
    public Uni<List<UserDTO>> list() {
        return userService.list();
    }

    @GET
    @Path("/search")
    public Uni<List<UserDTO>> search(@QueryParam("name") String name, @DefaultValue("0") @QueryParam("page") int page,
            @DefaultValue("10") @QueryParam("size") int size) {
        return userService.search(name, page, size);
    }

    @PUT
    @Path("/{id}")
    public Uni<UserDTO> update(@PathParam("id") Long id, @Valid UserUpdateDTO userUpdateDTO) {
        return userService.update(userUpdateDTO, id);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> delete(@PathParam("id") Long id) {
        return userService.delete(id).map(dto -> Response.noContent().build());
    }

    @POST
    public Uni<Response> create(@Valid UserCreateDTO userCreateDTO, @Context UriInfo uriInfo) {
        return userService.create(userCreateDTO).map(dto -> {
            UriBuilder builder = uriInfo.getAbsolutePathBuilder().path(String.valueOf(dto.id));
            return Response.created(builder.build()).entity(dto).build();
        });
    }
}
