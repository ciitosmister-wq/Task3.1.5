package com.itm.space.backendresources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itm.space.backendresources.api.request.UserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.MappingsRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import javax.ws.rs.core.Response;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
public class UserControllerServiceTest {
    @Autowired
    private  MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    Keycloak keycloakClient;
    @Mock
    RealmResource realmResource;
    @Mock
    UsersResource usersResource;
    @Mock
    UserResource userResource;


    @Test
    void cteateUserTest() throws Exception {
        UserRequest userRequest = new UserRequest("test", "test@gmail.com","test", "Testy", "Testovich");
        String jsonUser = objectMapper.writeValueAsString(userRequest);



        when(keycloakClient.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.create(any())).thenReturn(Response.status(201).entity("testUUID").build());


        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUser)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MODERATOR"))))
                .andDo(print())
                .andExpect(status().isOk());

        verify(usersResource, times(1)).create(any());
    }

    @Test
    void getUserByIdTest() throws Exception {
        UUID id = UUID.randomUUID();
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setId(id.toString());
        userRepresentation.setUsername("TestingUsername");
        userRepresentation.setFirstName("Test");
        userRepresentation.setEmail("testy@dog.com");
        userRepresentation.setEnabled(true);

        when(keycloakClient.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(String.valueOf(id))).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);

        RoleMappingResource roleMappingResource = mock(RoleMappingResource.class);
        MappingsRepresentation mappingsRepresentation = mock(MappingsRepresentation.class);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.getAll()).thenReturn(mappingsRepresentation);
        when(mappingsRepresentation.getRealmMappings()).thenReturn(List.of());
        when(userResource.groups()).thenReturn(List.of());


       String jsonUserResponse = mockMvc.perform(get("/api/users/"+id)
                .accept(MediaType.APPLICATION_JSON)
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MODERATOR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(userRepresentation.getFirstName()))
                .andDo(print())
                .andReturn()
                .getResponse()
                .getContentAsString();



       System.out.println(jsonUserResponse);
    }
    @Test
    void helloTesting() throws Exception {

        mockMvc.perform(get("/api/users/hello")
                        .accept(MediaType.APPLICATION_JSON)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MODERATOR"))))
                .andExpect(status().isOk())
            //    .andExpect(content().string("user"))
                .andExpect(jsonPath("$").value("user"))
                .andDo(print());
    }







}
