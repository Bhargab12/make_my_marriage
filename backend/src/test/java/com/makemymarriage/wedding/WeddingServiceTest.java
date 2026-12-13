package com.makemymarriage.wedding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class WeddingServiceTest {

    private final WeddingRepository repository = mock(WeddingRepository.class);
    private final WeddingService service = new WeddingService(repository);

    @Test
    void inviteCodesAre22UrlSafeCharacters() {
        String code = WeddingService.newInviteCode();
        assertThat(code).hasSize(22).matches("[A-Za-z0-9_-]+");
        assertThat(WeddingService.newInviteCode()).isNotEqualTo(code);
    }

    @Test
    void createsTheRealAndDemoWeddingsWhenMissing() {
        when(repository.findBySlug(any())).thenReturn(Optional.empty());

        service.createWeddingsIfMissing();

        ArgumentCaptor<Wedding> saved = ArgumentCaptor.forClass(Wedding.class);
        verify(repository, times(2)).save(saved.capture());
        List<Wedding> weddings = saved.getAllValues();
        assertThat(weddings).extracting(Wedding::getSlug).containsExactly("real", "demo");
        assertThat(weddings.get(0).isReadOnly()).isFalse();
        assertThat(weddings.get(0).getBrideName()).isNull();
        assertThat(weddings.get(1).isReadOnly()).isTrue();
    }

    @Test
    void createsNothingWhenBothExist() {
        when(repository.findBySlug(any())).thenReturn(Optional.of(new Wedding()));

        service.createWeddingsIfMissing();

        verify(repository, never()).save(any());
    }
}
