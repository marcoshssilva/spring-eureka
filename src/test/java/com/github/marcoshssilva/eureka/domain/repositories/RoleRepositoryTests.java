package com.github.marcoshssilva.eureka.domain.repositories;

import com.github.marcoshssilva.eureka.domain.entities.Role;
import com.github.marcoshssilva.eureka.domain.entities.RolePK;
import com.github.marcoshssilva.eureka.domain.entities.User;
import com.github.marcoshssilva.eureka.domain.tasks.InitMetricsUserIfNotExistsTask;
import com.github.marcoshssilva.eureka.domain.tasks.InitSuperUserIfNotExistsTask;
import com.github.marcoshssilva.eureka.support.TestUsernames;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class RoleRepositoryTests {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private InitSuperUserIfNotExistsTask initSuperUserIfNotExistsTask;

    @MockitoBean
    private InitMetricsUserIfNotExistsTask initMetricsUserIfNotExistsTask;

    @Test
    void testSaveAndFindAllByUsername() {
        String username = TestUsernames.unique("tester");
        User user = new User(username, "pass", true, null);
        userRepository.save(user);

        Role role = new Role(new RolePK(user, "ROLE_ADMIN"));
        roleRepository.save(role);

        Set<Role> roles = roleRepository.findAllByUsername(username);
        assertEquals(1, roles.size());
        assertTrue(roles.stream().anyMatch(r -> r.getId().authority().equals("ROLE_ADMIN")));
    }

    @Test
    void testDeleteAllByUsername() {
        String username = TestUsernames.unique("tester");
        User user = new User(username, "pass", true, null);
        userRepository.save(user);

        roleRepository.save(new Role(new RolePK(user, "ROLE_ADMIN")));
        roleRepository.save(new Role(new RolePK(user, "ROLE_USER")));

        assertEquals(2, roleRepository.findAllByUsername(username).size());

        roleRepository.deleteAllById_User_Username(username);
        assertEquals(0, roleRepository.findAllByUsername(username).size());
    }
}
