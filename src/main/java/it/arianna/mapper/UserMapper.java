package it.arianna.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import it.arianna.dto.UserCreateDTO;
import it.arianna.dto.UserDTO;
import it.arianna.dto.UserUpdateDTO;
import it.arianna.entity.User;

@Mapper(componentModel = "cdi")
public interface UserMapper {
    UserDTO toDTO(User user);

    List<UserDTO> toDTOs(List<User> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    User fromCreateDTO(UserCreateDTO userCreateDTO);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void merge(@MappingTarget User targetUser, UserUpdateDTO userUpdateDTO);
}

// import java.util.List;

// import it.arianna.dto.UserCreateDTO;
// import it.arianna.dto.UserDTO;
// import it.arianna.dto.UserUpdateDTO;
// import it.arianna.entity.User;

// public final class UserMapper {
// private UserMapper() {
// }

// public static UserDTO toDTO(User user) {
// if (user == null)
// return null;

// UserDTO userDTO = new UserDTO();

// userDTO.id = user.id;
// userDTO.name = user.name;
// userDTO.email = user.email;
// userDTO.active = user.active;

// return userDTO;
// }

// public static List<UserDTO> toDTOs(List<User> users) {
// return users.stream().map(UserMapper::toDTO).toList();
// }

// public static User fromCreate(UserCreateDTO userToCreate) {
// if (userToCreate == null)
// return null;

// User userCreated = new User();
// userCreated.email = userToCreate.email;
// userCreated.name = userToCreate.name;

// userCreated.active = true;

// return userCreated;
// }

// public static void merge(User userToUpdate, UserUpdateDTO userUpdateDTO) {
// if (userUpdateDTO == null || userToUpdate == null)
// return;

// if (userUpdateDTO.email != null && !userUpdateDTO.email.isBlank())
// userToUpdate.email = userUpdateDTO.email;
// if (userUpdateDTO.name != null && !userUpdateDTO.name.isBlank())
// userToUpdate.name = userUpdateDTO.name;
// if (userUpdateDTO.active != null)
// userToUpdate.active = userUpdateDTO.active;
// }
// }
