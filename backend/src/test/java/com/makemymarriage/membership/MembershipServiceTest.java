package com.makemymarriage.membership;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class MembershipServiceTest {

    private final MembershipRepository repository = mock(MembershipRepository.class);
    private final MembershipService service = new MembershipService(repository);
    private final ObjectId wedding = new ObjectId();

    @Test
    void createsTheAdminMembershipInLowerCase() {
        when(repository.findByWeddingIdAndEmail(wedding, "owner@example.com")).thenReturn(Optional.empty());

        service.ensureAdmin(wedding, " Owner@Example.com ");

        ArgumentCaptor<Membership> saved = ArgumentCaptor.forClass(Membership.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getEmail()).isEqualTo("owner@example.com");
        assertThat(saved.getValue().getRole()).isEqualTo(Role.ADMIN);
        assertThat(saved.getValue().getStatus()).isEqualTo(MembershipStatus.APPROVED);
        assertThat(saved.getValue().getSource()).isEqualTo(MembershipSource.ADMIN_EMAIL);
        assertThat(saved.getValue().getUserId()).isNull();
    }

    @Test
    void leavesAnExistingAdminMembershipAlone() {
        Membership existing = new Membership(wedding, "owner@example.com", Role.ADMIN, MembershipStatus.APPROVED,
                MembershipSource.ADMIN_EMAIL);
        when(repository.findByWeddingIdAndEmail(wedding, "owner@example.com")).thenReturn(Optional.of(existing));

        service.ensureAdmin(wedding, "owner@example.com");

        verify(repository, never()).save(any());
    }

    @Test
    void signInLinksTheUserToTheMembershipForTheirEmail() {
        ObjectId user = new ObjectId();
        Membership staff = new Membership(wedding, "photo@example.com", Role.PHOTOGRAPHER,
                MembershipStatus.APPROVED, MembershipSource.ADDED_BY_ADMIN);
        when(repository.findByWeddingIdAndEmail(wedding, "photo@example.com")).thenReturn(Optional.of(staff));

        service.matchAtSignIn(wedding, user, "Photo@Example.com");

        assertThat(staff.getUserId()).isEqualTo(user);
        verify(repository).save(staff);
    }

    @Test
    void signInWithAnUnknownEmailCreatesNothing() {
        when(repository.findByWeddingIdAndEmail(any(), any())).thenReturn(Optional.empty());

        service.matchAtSignIn(wedding, new ObjectId(), "stranger@example.com");

        verify(repository, never()).save(any());
    }
}
