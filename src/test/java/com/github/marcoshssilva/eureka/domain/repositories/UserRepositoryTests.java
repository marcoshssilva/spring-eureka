package com.github.marcoshssilva.eureka.domain.repositories;

import com.github.marcoshssilva.eureka.domain.entities.User;
import com.github.marcoshssilva.eureka.domain.tasks.InitMetricsUserIfNotExistsTask;
import com.github.marcoshssilva.eureka.domain.tasks.InitSuperUserIfNotExistsTask;
import com.github.marcoshssilva.eureka.support.TestUsernames;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private InitSuperUserIfNotExistsTask initSuperUserIfNotExistsTask;

    @MockitoBean
    private InitMetricsUserIfNotExistsTask initMetricsUserIfNotExistsTask;

    @Test
    void testSaveAndGetById() {
        String username = TestUsernames.unique("tester");
        User user = new User(username, "password", true, null);
        userRepository.save(user);

        Optional<User> found = userRepository.findById(username);
        assertTrue(found.isPresent());
        assertEquals(username, found.get().getUsername());
    }

    @Test
    void testFindByUsername() {
        String username = TestUsernames.unique("tester");
        User user = new User(username, "password", true, null);
        userRepository.save(user);

        Optional<User> found = userRepository.findByUsername(username);
        assertTrue(found.isPresent());
        assertEquals(username, found.get().getUsername());
    }

    @Test
    void testPagination() {
        for (int i = 0; i < 10; i++) {
            userRepository.save(new User(TestUsernames.unique("user" + i), "pass", true, null));
        }

        Page<User> page = userRepository.findAll(PageRequest.of(0, 5));
        assertEquals(5, page.getContent().size());
        assertTrue(page.getTotalElements() >= 10);
    }

    @Test
    void testDelete() {
        String username = TestUsernames.unique("deluser");
        User user = new User(username, "pass", true, null);
        userRepository.save(user);
        assertTrue(userRepository.findById(username).isPresent());

        userRepository.delete(user);
        assertFalse(userRepository.findById(username).isPresent());
    }
}
