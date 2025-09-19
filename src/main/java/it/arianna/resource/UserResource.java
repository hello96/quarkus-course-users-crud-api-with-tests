package it.arianna.resource;

import java.net.URI;
import java.util.List;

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
import jakarta.ws.rs.core.UriInfo;

@Path("/user")
public class UserResource {
    @Inject
    UserService userService;

    @GET
    @Path("/{id}")
    public UserDTO get(@PathParam("id") Long id) {
        return userService.get(id);
    }

    @GET
    public List<UserDTO> list() {
        return userService.list();
    }

    @GET
    @Path("/search")
    public List<UserDTO> search(@QueryParam("name") String name, @DefaultValue("0") @QueryParam("page") int page,
            @DefaultValue("10") @QueryParam("size") int size) {
        return userService.search(name, page, size);
    }

    @PUT
    @Path("/{id}")
    public UserDTO update(@PathParam("id") Long id, @Valid UserUpdateDTO userUpdateDTO) {
        return userService.update(userUpdateDTO, id);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        userService.delete(id);

        return Response.noContent().build();
    }

    @POST
    public Response create(@Valid UserCreateDTO userCreateDTO, @Context UriInfo uriInfo) {
        UserDTO created = userService.create(userCreateDTO);

        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.id)).build();

        return Response.created(location).entity(created).build();
    }
}
