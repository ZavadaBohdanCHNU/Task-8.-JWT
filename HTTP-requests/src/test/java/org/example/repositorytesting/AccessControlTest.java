package org.example.repositorytesting;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.repositorytesting.model.User;
import org.example.repositorytesting.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Task #7: Role-Based Access Control Tests
 * <p>
 * This test class verifies that the @PreAuthorize annotations
 * are correctly enforcing role-based access control on the API endpoints.
 * <p>
 * Total: 10 tests
 *
 * @author Bogdan Zavada
 * @version 1.0
 */
@SpringBootTest
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Import(AccessControlTest.TestUserServiceConfig.class)
class AccessControlTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;
    private List<User> testUsers;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        testUser = User.builder()
                .id("691604cd6a85a731bd34135f")
                .name("John Lennon")
                .code("Beatles")
                .description("rhythm guitar, vocal")
                .createDate(LocalDateTime.now())
                .updateDates(new ArrayList<>())
                .build();

        testUsers = Arrays.asList(
                testUser,
                User.builder()
                        .id("2")
                        .name("Paul McCartney")
                        .code("Beatles")
                        .description("bass, vocal")
                        .createDate(LocalDateTime.now())
                        .updateDates(new ArrayList<>())
                        .build()
        );

        // Setup mock responses
        when(userService.getAll()).thenReturn(testUsers);
        when(userService.findByName(anyString())).thenReturn(testUsers);
        when(userService.create(any(User.class))).thenReturn(testUser);
        when(userService.update(any(User.class))).thenReturn(testUser);
    }

    // Test 1: GET All Items - USER role (SHOULD WORK)
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @DisplayName("when USER role requests all items then status OK")
    void whenUserRoleRequestsAllItemsThenStatusOk() throws Exception {
        mockMvc.perform(get("/api/items")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("John Lennon"));
    }

    // Test 2: GET All Items - MANAGER role (SHOULD WORK)
    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @DisplayName("when MANAGER role requests all items then status OK")
    void whenManagerRoleRequestsAllItemsThenStatusOk() throws Exception {
        mockMvc.perform(get("/api/items")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // Test 3: GET All Items - ADMIN role (SHOULD WORK)
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("when ADMIN role requests all items then status OK")
    void whenAdminRoleRequestsAllItemsThenStatusOk() throws Exception {
        mockMvc.perform(get("/api/items")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // Test 4: Search by Name - USER role (SHOULD WORK)
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @DisplayName("when USER role searches by name then status OK")
    void whenUserRoleSearchesByNameThenStatusOk() throws Exception {
        mockMvc.perform(get("/api/items/search")
                        .param("name", "John")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // Test 5: Create Item - USER role (SHOULD FAIL with 403 Forbidden)
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @DisplayName("when USER role tries to create item then status 403")
    void whenUserRoleTriesToCreateItemThenStatus403() throws Exception {
        User newUser = User.builder()
                .name("Ringo Starr")
                .code("Beatles")
                .description("drums, vocal")
                .build();

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isForbidden());
    }

    // Test 6: Create Item - MANAGER role (SHOULD WORK)
    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @DisplayName("when MANAGER role creates item then status OK")
    void whenManagerRoleCreatesItemThenStatusOk() throws Exception {
        User newUser = User.builder()
                .name("John Lennon")
                .code("Beatles")
                .description("rhythm guitar, vocal")
                .build();

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Lennon"));
    }

    // Test 7: Create Item - ADMIN role (SHOULD WORK)
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("when ADMIN role creates item then status OK")
    void whenAdminRoleCreatesItemThenStatusOk() throws Exception {
        User newUser = User.builder()
                .name("Paul McCartney")
                .code("Beatles")
                .description("bass, vocal")
                .build();

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Lennon"));
    }

    // Test 8: Update Item - USER role (SHOULD FAIL with 403 Forbidden)
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @DisplayName("when USER role tries to update item then status 403")
    void whenUserRoleTriesToUpdateItemThenStatus403() throws Exception {
        User updatedUser = User.builder()
                .id("691604cd6a85a731bd34135f")
                .name("Updated by User")
                .code("Beatles")
                .description("Should not work")
                .build();

        mockMvc.perform(put("/api/items/691604cd6a85a731bd34135f")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isForbidden());
    }

    // Test 9: Update Item - MANAGER role (SHOULD WORK)
    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @DisplayName("when MANAGER role updates item then status OK")
    void whenManagerRoleUpdatesItemThenStatusOk() throws Exception {
        User updatedUser = User.builder()
                .id("691604cd6a85a731bd34135f")
                .name("John Lennon - Manager Update")
                .code("Beatles")
                .description("rhythm guitar, vocal, updated by manager")
                .build();

        mockMvc.perform(put("/api/items/691604cd6a85a731bd34135f")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Lennon"));
    }

    // Test 10: Delete Item - USER role (SHOULD FAIL with 403 Forbidden)
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @DisplayName("when USER role tries to delete item then status 403")
    void whenUserRoleTriesToDeleteItemThenStatus403() throws Exception {
        mockMvc.perform(delete("/api/items/691604cd6a85a731bd34135f"))
                .andExpect(status().isForbidden());
    }

    // Bonus Test: Anonymous User (SHOULD FAIL with 401 Unauthorized)
    @Test
    @WithAnonymousUser
    @DisplayName("when anonymous user requests items then status 401")
    void whenAnonymousUserRequestsItemsThenStatus401() throws Exception {
        mockMvc.perform(get("/api/items"))
                .andExpect(status().isUnauthorized());
    }

    @TestConfiguration
    static class TestUserServiceConfig {
        @Bean
        UserService userService() {
            return Mockito.mock(UserService.class);
        }
    }
}
