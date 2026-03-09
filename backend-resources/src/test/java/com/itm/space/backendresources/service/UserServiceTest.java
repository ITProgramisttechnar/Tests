package com.itm.space.backendresources.service;

import com.itm.space.backendresources.BaseIntegrationTest;
import com.itm.space.backendresources.api.request.UserRequest;
import com.itm.space.backendresources.api.response.UserResponse;
import com.itm.space.backendresources.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class UserServiceTest extends BaseIntegrationTest {

    @MockBean
    private Keycloak keycloak;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private RealmResource realmResource;

    @MockBean
    private UsersResource usersResource;

    @MockBean
    private UserResource userResource;

    @MockBean
    private RoleMappingResource roleMappingResource;

    @MockBean
    private MappingsRepresentation mappingsRepresentation;

    @Autowired
    private UserService userService;

    @Test
    void createUserTest_Success() throws Exception{
        UserRequest testRequest = new UserRequest(
                "testUsername",
                "test@mail.ru",
                "testPassword",
                "testName",
                "testLastName"
        );
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);

        Response response = Response.status(Response.Status.CREATED)
                .location(new URI("http://localhost/users/123"))
                .build();
        when(usersResource.create(any(UserRepresentation.class))).thenReturn(response);

        userService.createUser(testRequest);

        verify(usersResource, times(1)).create(any(UserRepresentation.class));
    }

    @Test
    void createUserTest_Failure() throws Exception {
        UserRequest testRequest = new UserRequest(
                "",
                "test@mail.ru",
                "testPassword",
                "testName",
                "testLastName"
        );
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.create(any(UserRepresentation.class)))
                .thenThrow(new RuntimeException("Username is not filled"));

        assertThrows(Exception.class, () -> {
            userService.createUser(testRequest);
        });
        verify(usersResource, times(1)).create(any(UserRepresentation.class));
    }

    @Test
    void getUserByIdTest_Success() throws Exception{
        UUID testUserId = UUID.randomUUID();

        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setId(testUserId.toString());
        userRepresentation.setFirstName("testName");
        userRepresentation.setLastName("testLastName");
        userRepresentation.setEmail("test@mail.ru");

        RoleRepresentation role = new RoleRepresentation();
        role.setName("MODERATOR");
        List<RoleRepresentation> roles = List.of(role);

        GroupRepresentation group = new GroupRepresentation();
        group.setName("testGroup");
        List<GroupRepresentation> groups = List.of(group);

        UserResponse testResponse = new UserResponse(
                "testName",
                "testLastName",
                "test@mail.ru",
                List.of("MODERATOR"),
                List.of("testGroup")
        );

        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(testUserId.toString())).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.getAll()).thenReturn(mappingsRepresentation);
        when(mappingsRepresentation.getRealmMappings()).thenReturn(roles);
        when(userResource.groups()).thenReturn(groups);
        when(userMapper.userRepresentationToUserResponse(userRepresentation, roles, groups))
                .thenReturn(testResponse);

        UserResponse userResponse = userService.getUserById(testUserId);

        assertEquals("testName", userResponse.getFirstName());
        assertEquals("testLastName", userResponse.getLastName());
        assertEquals("test@mail.ru", userResponse.getEmail());
        assertTrue(userResponse.getRoles().contains("MODERATOR"));
        assertTrue(userResponse.getGroups().contains("testGroup"));

        verify(keycloak, times(3)).realm(anyString());
        verify(realmResource, times(3)).users();
        verify(usersResource, times(3)).get(testUserId.toString());
        verify(userResource, times(1)).toRepresentation();
        verify(userResource, times(1)).roles();
        verify(roleMappingResource, times(1)).getAll();
        verify(mappingsRepresentation, times(1)).getRealmMappings();
        verify(userResource, times(1)).groups();
        verify(userMapper, times(1))
                .userRepresentationToUserResponse(userRepresentation,roles,groups);
    }

    @Test
    void getUserByIdTest_Failure() throws Exception{
        UUID testUserId = UUID.randomUUID();

        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setId(testUserId.toString());
        userRepresentation.setFirstName("testName");
        userRepresentation.setLastName("testLastName");
        userRepresentation.setEmail("test@mail.ru");
        List<RoleRepresentation> roles = List.of();
        List<GroupRepresentation> groups = List.of();

        UserResponse testResponse = new UserResponse(
                "testName",
                "testLastName",
                "test@mail.ru",
                List.of(),
                List.of()
        );

        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(testUserId.toString())).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.getAll()).thenReturn(mappingsRepresentation);
        when(mappingsRepresentation.getRealmMappings()).thenReturn(roles);
        when(userResource.groups()).thenReturn(groups);
        when(userMapper.userRepresentationToUserResponse(userRepresentation, roles, groups))
                .thenReturn(testResponse);

        UserResponse userResponse = userService.getUserById(testUserId);

        assertNotNull(userResponse);
        assertTrue(userResponse.getRoles().isEmpty());
        assertTrue(userResponse.getGroups().isEmpty());
    }
}

