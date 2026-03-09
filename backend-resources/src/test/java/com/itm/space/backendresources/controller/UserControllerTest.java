package com.itm.space.backendresources.controller;

import com.itm.space.backendresources.BaseIntegrationTest;
import com.itm.space.backendresources.api.request.UserRequest;
import com.itm.space.backendresources.api.response.UserResponse;
import com.itm.space.backendresources.exception.BackendResourcesException;
import com.itm.space.backendresources.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(roles = "MODERATOR")
public class UserControllerTest extends BaseIntegrationTest {

    @MockBean
    private UserService userService;

    @Test
    void createUserTest_Success() throws Exception{
        UserRequest testRequest = new UserRequest(
                "TestUsername",
                "test@mail.ru",
                "testPassword",
                "TestName",
                "TestLastName"
        );
        doNothing().when(userService).createUser(any(UserRequest.class));

        mvc.perform(requestWithContent(post("/api/users"),testRequest))
                .andExpect(status().isOk());

        verify(userService, times(1)).createUser(any(UserRequest.class));
    }

    @Test
    void createUserTest_Failure() throws Exception{
        UserRequest testRequest = new UserRequest(
                "",
                "test@mail.ru",
                "testPassword",
                "TestName",
                "TestLastName"
        );
        mvc.perform(requestWithContent(post("/api/users"),testRequest))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }

    @Test
    void getUserByIdTest_Success() throws Exception{
        UUID testUserId = UUID.randomUUID();
        UserResponse testResponse = new UserResponse(
                "TestName",
                "TestLastName",
                "test@mail.ru",
                List.of("MODERATOR"),
                List.of("group1","group2")
        );
        when(userService.getUserById(testUserId))
                .thenReturn(testResponse);

        mvc.perform(get("/api/users/{id}", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("TestName"))
                .andExpect(jsonPath("$.lastName").value("TestLastName"))
                .andExpect(jsonPath("$.email").value("test@mail.ru"))
                .andExpect(jsonPath("$.roles[0]").value("MODERATOR"))
                .andExpect(jsonPath("$.groups[0]").value("group1"))
                .andExpect(jsonPath("$.groups[1]").value("group2"));

        verify(userService, times(1)).getUserById(testUserId);
    }

    @Test
    void getUserByIdTest_Failure() throws Exception{
        UUID testUserId = UUID.randomUUID();

        when(userService.getUserById(testUserId))
                .thenThrow(new BackendResourcesException("User not found", HttpStatus.NOT_FOUND));

        mvc.perform(get("/api/users/{id}", testUserId))
                .andExpect(status().isNotFound());

        verify(userService, times(1)).getUserById(testUserId);
    }

    @Test
    @WithMockUser(username = "testUsername", roles = "MODERATOR")
    void hello_Success() throws Exception{
        mvc.perform(get("/api/users/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("testUsername"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void hello_Failure() throws Exception{
        mvc.perform(get("/api/users/hello"))
                .andExpect(status().isForbidden());
    }
}
