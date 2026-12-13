package com.makemymarriage.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class UserServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");

    private final UserRepository repository = mock(UserRepository.class);
    private final UserService service = new UserService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void createsAUserWithALowerCaseEmail() {
        when(repository.findByGoogleSub("sub-1")).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

        User user = service.recordSignIn("sub-1", "Priya@Example.com", "Priya Sharma", null);

        assertThat(user.getGoogleSub()).isEqualTo("sub-1");
        assertThat(user.getEmail()).isEqualTo("priya@example.com");
        assertThat(user.getName()).isEqualTo("Priya Sharma");
        assertThat(user.getLastLoginAt()).isEqualTo(NOW);
    }

    @Test
    void updatesTheExistingUserForTheSameGoogleAccount() {
        User existing = new User("sub-1");
        existing.recordSignIn("old@example.com", "Old Name", null, Instant.EPOCH);
        when(repository.findByGoogleSub("sub-1")).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

        User user = service.recordSignIn("sub-1", "new@example.com", "New Name", "https://example.com/p.jpg");

        assertThat(user).isSameAs(existing);
        assertThat(user.getEmail()).isEqualTo("new@example.com");
        assertThat(user.getPictureUrl()).isEqualTo("https://example.com/p.jpg");
    }

    @Test
    void usesTheEmailWhenGoogleSendsNoName() {
        when(repository.findByGoogleSub("sub-2")).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

        assertThat(service.recordSignIn("sub-2", "a@example.com", " ", null).getName()).isEqualTo("a@example.com");
    }
}
